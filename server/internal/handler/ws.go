package handler

import (
	"encoding/json"
	"log"
	"net/http"
	"sms-sync-server/internal/hub"
)

// NewWSHandler handles WebSocket /ws connections from browser extensions.
// Auth via ?secret=xxx query param.
func NewWSHandler(h *hub.Hub, secret string) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		if r.URL.Query().Get("secret") != secret {
			http.Error(w, "unauthorized", http.StatusUnauthorized)
			return
		}

		log.Printf("[ws] upgrading connection from %s", r.RemoteAddr)
		conn, err := upgradeWS(w, r)
		if err != nil {
			log.Printf("[ws] upgrade failed: %v", err)
			return
		}
		log.Printf("[ws] upgrade ok, registering client")
		defer conn.Close()

		client := &hub.Client{Send: make(chan hub.Message, 8)}
		h.Register(client)
		log.Printf("[ws] client registered, waiting for messages")
		defer h.Unregister(client)

		for msg := range client.Send {
			data, _ := json.Marshal(msg)
			if err := writeWSFrame(conn, data); err != nil {
				log.Printf("[ws] write frame error: %v", err)
				return
			}
		}
	})
}
