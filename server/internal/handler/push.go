package handler

import (
	"encoding/json"
	"net/http"
	"sms-sync-server/internal/hub"
)

type pushRequest struct {
	Code   string `json:"code"`
	Source string `json:"source"`
	App    string `json:"app"`
	Raw    string `json:"raw"`
	Secret string `json:"secret"`
}

// NewPushHandler handles HTTP POST /push from the HarmonyOS app.
func NewPushHandler(h *hub.Hub, secret string) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		if r.Method != http.MethodPost {
			http.Error(w, "method not allowed", http.StatusMethodNotAllowed)
			return
		}

		var req pushRequest
		if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
			http.Error(w, "invalid json", http.StatusBadRequest)
			return
		}

		if req.Secret != secret {
			http.Error(w, "unauthorized", http.StatusUnauthorized)
			return
		}

		if req.Code == "" {
			http.Error(w, "code is required", http.StatusBadRequest)
			return
		}

		h.Broadcast(hub.Message{
			Code:   req.Code,
			Source: req.Source,
			App:    req.App,
			Raw:    req.Raw,
		})

		w.WriteHeader(http.StatusNoContent)
	})
}
