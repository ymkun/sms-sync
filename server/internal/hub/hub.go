package hub

import (
	"log"
	"sync"
)

// Message is the OTP payload broadcast to all WebSocket clients.
type Message struct {
	Code   string `json:"code"`
	Source string `json:"source"` // e.g. "招商银行"
	App    string `json:"app"`    // e.g. "华为", "抖音"
	Raw    string `json:"raw"`    // original SMS text
}

// Client represents a connected WebSocket browser extension.
type Client struct {
	Send chan Message
}

// Hub maintains the set of active clients and broadcasts messages.
type Hub struct {
	mu      sync.RWMutex
	clients map[*Client]struct{}
	broadcast chan Message
	register  chan *Client
	unregister chan *Client
}

func New() *Hub {
	return &Hub{
		clients:    make(map[*Client]struct{}),
		broadcast:  make(chan Message, 16),
		register:   make(chan *Client),
		unregister: make(chan *Client),
	}
}

func (h *Hub) Register(c *Client) {
	h.register <- c
}

func (h *Hub) Unregister(c *Client) {
	h.unregister <- c
}

func (h *Hub) Broadcast(m Message) {
	h.broadcast <- m
}

func (h *Hub) Run() {
	for {
		select {
		case c := <-h.register:
			h.mu.Lock()
			h.clients[c] = struct{}{}
			log.Printf("[hub] client registered, total=%d", len(h.clients))
			h.mu.Unlock()

		case c := <-h.unregister:
			h.mu.Lock()
			if _, ok := h.clients[c]; ok {
				delete(h.clients, c)
				close(c.Send)
				log.Printf("[hub] client unregistered, total=%d", len(h.clients))
			}
			h.mu.Unlock()

		case msg := <-h.broadcast:
			h.mu.RLock()
			log.Printf("[hub] broadcast code=%s to %d clients", msg.Code, len(h.clients))
			for c := range h.clients {
				select {
				case c.Send <- msg:
				default:
					log.Printf("[hub] slow client, skipped")
				}
			}
			h.mu.RUnlock()
		}
	}
}
