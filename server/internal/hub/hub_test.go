package hub

import (
	"testing"
	"time"
)

func newRunningHub(t *testing.T) *Hub {
	t.Helper()
	h := New()
	go h.Run()
	return h
}

func TestBroadcastToSingleClient(t *testing.T) {
	h := newRunningHub(t)

	c := &Client{Send: make(chan Message, 4)}
	h.Register(c)
	time.Sleep(10 * time.Millisecond) // wait for register to be processed

	msg := Message{Code: "123456", Source: "招商银行", Raw: "您的验证码是123456"}
	h.Broadcast(msg)

	select {
	case got := <-c.Send:
		if got.Code != msg.Code {
			t.Errorf("got code %q, want %q", got.Code, msg.Code)
		}
		if got.Source != msg.Source {
			t.Errorf("got source %q, want %q", got.Source, msg.Source)
		}
	case <-time.After(500 * time.Millisecond):
		t.Fatal("timeout: message not received")
	}
}

func TestBroadcastToMultipleClients(t *testing.T) {
	h := newRunningHub(t)

	clients := make([]*Client, 3)
	for i := range clients {
		clients[i] = &Client{Send: make(chan Message, 4)}
		h.Register(clients[i])
	}
	time.Sleep(20 * time.Millisecond)

	h.Broadcast(Message{Code: "999888"})

	for i, c := range clients {
		select {
		case got := <-c.Send:
			if got.Code != "999888" {
				t.Errorf("client %d: got code %q, want 999888", i, got.Code)
			}
		case <-time.After(500 * time.Millisecond):
			t.Fatalf("client %d: timeout", i)
		}
	}
}

func TestUnregisterClosesChannel(t *testing.T) {
	h := newRunningHub(t)

	c := &Client{Send: make(chan Message, 4)}
	h.Register(c)
	time.Sleep(10 * time.Millisecond)

	h.Unregister(c)
	time.Sleep(10 * time.Millisecond)

	// channel should be closed after unregister
	select {
	case _, ok := <-c.Send:
		if ok {
			t.Error("expected channel to be closed")
		}
	case <-time.After(500 * time.Millisecond):
		t.Fatal("timeout waiting for channel close")
	}
}

func TestUnregisteredClientDoesNotReceive(t *testing.T) {
	h := newRunningHub(t)

	c := &Client{Send: make(chan Message, 4)}
	h.Register(c)
	time.Sleep(10 * time.Millisecond)
	h.Unregister(c)
	time.Sleep(10 * time.Millisecond)

	// drain the closed channel
	for range c.Send {
	}

	// register a second client to confirm broadcast still works
	c2 := &Client{Send: make(chan Message, 4)}
	h.Register(c2)
	time.Sleep(10 * time.Millisecond)

	h.Broadcast(Message{Code: "111222"})

	select {
	case got := <-c2.Send:
		if got.Code != "111222" {
			t.Errorf("got %q, want 111222", got.Code)
		}
	case <-time.After(500 * time.Millisecond):
		t.Fatal("timeout")
	}
}

func TestSlowClientDoesNotBlockBroadcast(t *testing.T) {
	h := newRunningHub(t)

	// slow client: buffer size 0, will always block
	slow := &Client{Send: make(chan Message, 0)}
	fast := &Client{Send: make(chan Message, 4)}

	h.Register(slow)
	h.Register(fast)
	time.Sleep(10 * time.Millisecond)

	h.Broadcast(Message{Code: "777666"})

	// fast client should still receive even though slow client blocks
	select {
	case got := <-fast.Send:
		if got.Code != "777666" {
			t.Errorf("got %q, want 777666", got.Code)
		}
	case <-time.After(500 * time.Millisecond):
		t.Fatal("fast client timed out — slow client may have blocked broadcast")
	}
}
