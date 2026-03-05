const DEFAULT_CONFIG = { serverHost: '127.0.0.1', serverPort: '8765', secret: '' };

let ws = null;
let config = { ...DEFAULT_CONFIG };

// Alarm keeps Service Worker alive and checks connection every 25s
chrome.alarms.create('keepalive', { periodInMinutes: 0.4 });
chrome.alarms.onAlarm.addListener(() => ensureConnected());

// Load config and connect on startup
chrome.storage.local.get(DEFAULT_CONFIG, (stored) => {
  config = stored;
  connect();
});

// Reconnect when user saves new config
chrome.storage.onChanged.addListener((changes) => {
  let changed = false;
  for (const key of Object.keys(DEFAULT_CONFIG)) {
    if (changes[key]) { config[key] = changes[key].newValue; changed = true; }
  }
  if (changed) reconnect();
});

function wsURL() {
  return `ws://${config.serverHost}:${config.serverPort}/ws?secret=${encodeURIComponent(config.secret)}`;
}

function ensureConnected() {
  if (!ws || ws.readyState === WebSocket.CLOSED || ws.readyState === WebSocket.CLOSING) {
    ws = null;
    connect();
  }
}

function connect() {
  if (ws) return;
  if (!config.secret) return;

  try { ws = new WebSocket(wsURL()); } catch (e) { return; }

  ws.onopen = () => console.log('[sms-sync] connected');

  ws.onmessage = (event) => {
    try { handleOTP(JSON.parse(event.data)); } catch (e) { console.error('[sms-sync] bad message', e); }
  };

  ws.onclose = () => { ws = null; };
  ws.onerror = () => { ws?.close(); };
}

function reconnect() {
  if (ws) { ws.onclose = null; ws.close(); ws = null; }
  connect();
}

function handleOTP({ code, source, app }) {
  if (!code) return;
  copyToClipboard(code);
  
  let title;
  if (app) {
    title = `验证码 · ${app}`;
  } else if (source) {
    title = `验证码 · ${source}`;
  } else {
    title = '验证码';
  }
  
  chrome.notifications.create({
    type: 'basic', iconUrl: 'icon.png',
    title: title,
    message: code, priority: 2,
  });
}

async function copyToClipboard(text) {
  try {
    await chrome.offscreen.createDocument({
      url: 'offscreen.html', reasons: ['CLIPBOARD'],
      justification: 'Write OTP code to clipboard',
    });
  } catch (e) { /* already exists */ }
  chrome.runtime.sendMessage({ type: 'copy', text });
}
