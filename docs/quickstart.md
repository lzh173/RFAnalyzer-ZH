# 快速入门

以下 YouTube 视频介绍了如何使用 RF Analyzer 设置您的 SDR：

<div style="text-align: center;">
  <a target="_blank" href="https://www.youtube.com/watch?v=sui54fqbImw">
    <img src="./assets/RF Analyzer Quick Start Tutorial Thumbnail.png" style="max-width: 100%; height: auto; width: 400px; border: 2px solid #888; border-radius: 28px;" alt="YouTube教程">
  </a>
</div>

或者，按照以下步骤快速开始：

1. **从 Google Play 安装应用**：
   [RF Analyzer for Android](https://play.google.com/store/apps/details?id=com.mantz_it.rfanalyzer)
2. **连接您的 SDR 设备**：
    - 对于 **USB SDR（HackRF、RTL-SDR）** → 使用 **USB-OTG 适配器**。
    - 如果您没有 SDR 设备，可以先通过回放 **IQ 文件**开始
      （在下一步中选择**文件源**）
    - 关于连接 SDR 设备的更多信息，请参阅[安装与设置](./setup.md)
3. 在应用中导航到信号源选项卡（参见[SDR 信号源](./sdr-source.md)），
   从下拉菜单中选择您的信号源类型。
4. 设置调谐频率和初始采样率，以及增益值和其他信号源设置（可选；
   更多解释请参见[SDR 信号源](./sdr-source.md)）。
5. 按播放按钮开始采样。
    - 首次使用：**授予 USB 权限**（当提示时）。
    - 您现在应该可以看到 FFT 和瀑布图了。
    - 水平滚动以自动重新调谐信号源并发现频谱中的信号。
    - 使用捏合手势放大信号。
6. 转到解调选项卡（[解调](./demodulation.md)），从下拉菜单中选择**解调模式**。
    - 将信道选择器与信号对齐。
    - 调整静噪（以及信号源的增益）。
    - 您应该可以听到解调后的音频信号。

请查看以下各节以了解更多关于[界面元素](./ui-overview.md)、[SDR 信号源选项卡](./sdr-source.md)、[显示选项卡（FFT 设置）](./fft.md)和[解调](./demodulation.md)设置、[信号录制](./recording.md)、[书签](./bookmarks.md)等信息。如果在使用应用时遇到问题，请查看[故障排除](./troubleshooting.md)章节！

祝您分析 RF 频谱愉快！:)