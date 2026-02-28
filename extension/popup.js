// popup.js - settings UI
const $ = (id) => document.getElementById(id);

chrome.storage.local.get({ serverHost: '', serverPort: '8765', secret: '' }, (cfg) => {
  $('host').value = cfg.serverHost;
  $('port').value = cfg.serverPort;
  $('secret').value = cfg.secret;
});

$('save').addEventListener('click', () => {
  const cfg = {
    serverHost: $('host').value.trim(),
    serverPort: $('port').value.trim() || '8765',
    secret: $('secret').value.trim(),
  };

  if (!cfg.serverHost) {
    showStatus('请填写服务器地址', 'err');
    return;
  }
  if (!cfg.secret) {
    showStatus('请填写密钥', 'err');
    return;
  }

  chrome.storage.local.set(cfg, () => {
    showStatus('已保存，正在连接...', 'ok');
    // Ping health endpoint to verify connectivity
    fetch(`http://${cfg.serverHost}:${cfg.serverPort}/health`)
      .then((r) => r.ok ? showStatus('连接成功 ✓', 'ok') : showStatus('服务器返回错误', 'err'))
      .catch(() => showStatus('无法连接服务器', 'err'));
  });
});

function showStatus(msg, cls) {
  const el = $('status');
  el.textContent = msg;
  el.className = cls;
}
