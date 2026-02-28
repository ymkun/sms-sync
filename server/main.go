package main

import (
	"flag"
	"log"
	"net/http"
	"os"
	"sms-sync-server/internal/hub"
	"sms-sync-server/internal/handler"
)

func main() {
	addr := flag.String("addr", ":8765", "server listen address")
	secret := flag.String("secret", "", "shared secret key (required)")
	flag.Parse()

	if *secret == "" {
		*secret = os.Getenv("SMS_SYNC_SECRET")
	}
	if *secret == "" {
		log.Fatal("secret is required: use -secret flag or SMS_SYNC_SECRET env")
	}

	h := hub.New()
	go h.Run()

	mux := http.NewServeMux()
	mux.Handle("/push", handler.NewPushHandler(h, *secret))
	mux.Handle("/ws", handler.NewWSHandler(h, *secret))
	mux.Handle("/health", handler.NewHealthHandler())

	logged := http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		log.Printf("[http] %s %s from %s", r.Method, r.URL.Path, r.RemoteAddr)
		mux.ServeHTTP(w, r)
	})

	log.Printf("sms-sync server listening on %s", *addr)
	if err := http.ListenAndServe(*addr, logged); err != nil {
		log.Fatal(err)
	}
}
