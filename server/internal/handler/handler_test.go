package handler

import (
	"bytes"
	"encoding/json"
	"net"
	"net/http"
	"net/http/httptest"
	"strings"
	"testing"
	"time"

	"sms-sync-server/internal/hub"
)

// ---- helpers ----

func newHub(t *testing.T) *hub.Hub {
	t.Helper()
	h := hub.New()
	go h.Run()
	return h
}

func postJSON(t *testing.T, handler http.Handler, body any) *httptest.ResponseRecorder {
	t.Helper()
	b, _ := json.Marshal(body)
	req := httptest.NewRequest(http.MethodPost, "/push", bytes.NewReader(b))
	req.Header.Set("Content-Type", "application/json")
	rr := httptest.NewRecorder()
	handler.ServeHTTP(rr, req)
	return rr
}

// ---- push handler tests ----

func TestPushHandler_Success(t *testing.T) {
	h := newHub(t)
	c := &hub.Client{Send: make(chan hub.Message, 4)}
	h.Register(c)
	time.Sleep(10 * time.Millisecond)

	rr := postJSON(t, NewPushHandler(h, "secret123"), map[string]string{
		"code":   "456789",
		"source": "工商银行",
		"raw":    "您的验证码是456789",
		"secret": "secret123",
	})

	if rr.Code != http.StatusNoContent {
		t.Errorf("status = %d, want 204", rr.Code)
	}

	select {
	case msg := <-c.Send:
		if msg.Code != "456789" {
			t.Errorf("code = %q, want 456789", msg.Code)
		}
		if msg.Source != "工商银行" {
			t.Errorf("source = %q, want 工商银行", msg.Source)
		}
	case <-time.After(500 * time.Millisecond):
		t.Fatal("timeout: hub did not receive broadcast")
	}
}

func TestPushHandler_WrongSecret(t *testing.T) {
	h := newHub(t)
	rr := postJSON(t, NewPushHandler(h, "correct"), map[string]string{
		"code":   "123456",
		"secret": "wrong",
	})
	if rr.Code != http.StatusUnauthorized {
		t.Errorf("status = %d, want 401", rr.Code)
	}
}

func TestPushHandler_MissingCode(t *testing.T) {
	h := newHub(t)
	rr := postJSON(t, NewPushHandler(h, "s"), map[string]string{
		"secret": "s",
	})
	if rr.Code != http.StatusBadRequest {
		t.Errorf("status = %d, want 400", rr.Code)
	}
}

func TestPushHandler_InvalidJSON(t *testing.T) {
	h := newHub(t)
	req := httptest.NewRequest(http.MethodPost, "/push", strings.NewReader("not-json"))
	req.Header.Set("Content-Type", "application/json")
	rr := httptest.NewRecorder()
	NewPushHandler(h, "s").ServeHTTP(rr, req)
	if rr.Code != http.StatusBadRequest {
		t.Errorf("status = %d, want 400", rr.Code)
	}
}

func TestPushHandler_MethodNotAllowed(t *testing.T) {
	h := newHub(t)
	req := httptest.NewRequest(http.MethodGet, "/push", nil)
	rr := httptest.NewRecorder()
	NewPushHandler(h, "s").ServeHTTP(rr, req)
	if rr.Code != http.StatusMethodNotAllowed {
		t.Errorf("status = %d, want 405", rr.Code)
	}
}

// ---- health handler tests ----

func TestHealthHandler(t *testing.T) {
	req := httptest.NewRequest(http.MethodGet, "/health", nil)
	rr := httptest.NewRecorder()
	NewHealthHandler().ServeHTTP(rr, req)

	if rr.Code != http.StatusOK {
		t.Errorf("status = %d, want 200", rr.Code)
	}
	var body map[string]string
	if err := json.NewDecoder(rr.Body).Decode(&body); err != nil {
		t.Fatalf("decode body: %v", err)
	}
	if body["status"] != "ok" {
		t.Errorf("body status = %q, want ok", body["status"])
	}
}

// ---- ws_util tests ----

func TestComputeAccept(t *testing.T) {
	// RFC 6455 example: key "dGhlIHNhbXBsZSBub25jZQ==" → "s3pPLMBiTxaQ9kYGzzhZRbK+xOo="
	got := computeAccept("dGhlIHNhbXBsZSBub25jZQ==")
	want := "s3pPLMBiTxaQ9kYGzzhZRbK+xOo="
	if got != want {
		t.Errorf("computeAccept = %q, want %q", got, want)
	}
}

func TestWriteWSFrame(t *testing.T) {
	cases := []struct {
		name    string
		payload []byte
	}{
		{"small (<126)", []byte(`{"code":"123456"}`)},
		{"medium (126-65535)", bytes.Repeat([]byte("x"), 200)},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			var buf bytes.Buffer
			conn := &fakeConn{buf: &buf}
			if err := writeWSFrame(conn, tc.payload); err != nil {
				t.Fatalf("writeWSFrame: %v", err)
			}

			raw := buf.Bytes()
			if len(raw) == 0 {
				t.Fatal("no bytes written")
			}
			// first byte: FIN=1, opcode=1 (text) → 0x81
			if raw[0] != 0x81 {
				t.Errorf("first byte = 0x%02x, want 0x81", raw[0])
			}

			// verify declared length matches payload
			var declaredLen int
			switch {
			case raw[1] <= 125:
				declaredLen = int(raw[1])
			case raw[1] == 126:
				declaredLen = int(raw[2])<<8 | int(raw[3])
			}
			if declaredLen != len(tc.payload) {
				t.Errorf("declared len = %d, want %d", declaredLen, len(tc.payload))
			}
		})
	}
}

// fakeConn implements net.Conn minimally for writeWSFrame tests.
type fakeConn struct {
	buf *bytes.Buffer
}

func (f *fakeConn) Write(b []byte) (int, error)        { return f.buf.Write(b) }
func (f *fakeConn) Read(b []byte) (int, error)         { return f.buf.Read(b) }
func (f *fakeConn) Close() error                       { return nil }
func (f *fakeConn) LocalAddr() net.Addr                { return nil }
func (f *fakeConn) RemoteAddr() net.Addr               { return nil }
func (f *fakeConn) SetDeadline(_ time.Time) error      { return nil }
func (f *fakeConn) SetReadDeadline(_ time.Time) error  { return nil }
func (f *fakeConn) SetWriteDeadline(_ time.Time) error { return nil }
