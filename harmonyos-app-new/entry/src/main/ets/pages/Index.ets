import preferences from '@ohos.data.preferences';
import http from '@ohos.net.http';
import common from '@ohos.app.ability.common';

@Entry
@Component
struct Index {
  @State serverHost: string = '';
  @State serverPort: string = '8765';
  @State secret: string = '';
  @State otpCode: string = '';
  @State statusMsg: string = '';
  @State statusColor: string = '#888888';
  @State configured: boolean = false;
  private context = getContext(this) as common.UIAbilityContext;

  async aboutToAppear() {
    const prefs = await preferences.getPreferences(this.context, 'sms_sync_config');
    this.serverHost = await prefs.get('serverHost', '') as string;
    this.serverPort = await prefs.get('serverPort', '8765') as string;
    this.secret = await prefs.get('secret', '') as string;
    this.configured = !!(this.serverHost && this.secret);
  }

  async saveConfig() {
    if (!this.serverHost) { this.show('请填写服务器地址', '#c62828'); return; }
    if (!this.secret) { this.show('请填写密钥', '#c62828'); return; }
    const prefs = await preferences.getPreferences(this.context, 'sms_sync_config');
    await prefs.put('serverHost', this.serverHost);
    await prefs.put('serverPort', this.serverPort || '8765');
    await prefs.put('secret', this.secret);
    await prefs.flush();
    this.configured = true;
    this.show('配置已保存', '#2e7d32');
  }

  async sendCode() {
    if (!this.otpCode) { this.show('请输入验证码', '#c62828'); return; }
    const client = http.createHttp();
    try {
      const resp = await client.request(
        `http://${this.serverHost}:${this.serverPort}/push`,
        {
          method: http.RequestMethod.POST,
          header: { 'Content-Type': 'application/json' },
          extraData: JSON.stringify({ code: this.otpCode, secret: this.secret }),
          connectTimeout: 5000,
          readTimeout: 5000,
        }
      );
      if (resp.responseCode === 204) {
        this.show('发送成功 ✓', '#2e7d32');
        this.otpCode = '';
      } else {
        this.show(`发送失败: ${resp.responseCode}`, '#c62828');
      }
    } catch (e) {
      this.show('网络错误，请检查连接', '#c62828');
    } finally {
      client.destroy();
    }
  }

  show(msg: string, color: string) {
    this.statusMsg = msg;
    this.statusColor = color;
  }

  build() {
    Column({ space: 16 }) {
      Text('SMS Sync').fontSize(22).fontWeight(FontWeight.Bold).margin({ top: 40 })

      // 验证码发送区域（配置完成后显示）
      if (this.configured) {
        Column({ space: 12 }) {
          Text('输入验证码').fontSize(15).fontWeight(FontWeight.Medium).alignSelf(ItemAlign.Start)
          TextInput({ placeholder: '请输入验证码', text: this.otpCode })
            .onChange(v => this.otpCode = v)
            .type(InputType.Number)
            .width('100%')
            .fontSize(24)
            .textAlign(TextAlign.Center)
          Button('发送到电脑')
            .width('100%')
            .fontSize(16)
            .onClick(() => this.sendCode())
        }
        .width('100%').padding(16).backgroundColor('#f0f7ff').borderRadius(8)
      }

      // 配置区域
      Column({ space: 10 }) {
        Text(this.configured ? '服务器配置' : '首次配置').fontSize(13).fontColor('#555').alignSelf(ItemAlign.Start)
        TextInput({ placeholder: '服务器地址 192.168.x.x', text: this.serverHost })
          .onChange(v => this.serverHost = v).width('100%')
        TextInput({ placeholder: '端口 8765', text: this.serverPort })
          .onChange(v => this.serverPort = v).width('100%').type(InputType.Number)
        TextInput({ placeholder: '密钥', text: this.secret })
          .onChange(v => this.secret = v).width('100%').type(InputType.Password)
        Button('保存配置').width('100%').onClick(() => this.saveConfig())
      }
      .width('100%').padding(16).backgroundColor('#f5f5f5').borderRadius(8)

      if (this.statusMsg) {
        Text(this.statusMsg).fontSize(13).fontColor(this.statusColor)
      }
    }
    .width('100%').padding(24)
  }
}
