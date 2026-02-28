chrome.runtime.onMessage.addListener((msg) => {
  if (msg.type === 'copy' && msg.text) {
    const el = document.createElement('textarea');
    el.value = msg.text;
    document.body.appendChild(el);
    el.select();
    document.execCommand('copy');
    document.body.removeChild(el);
  }
});
