# RF Analyzer 2.0 用户手册

<div style="display: flex; align-items: center; flex-wrap: wrap;">
  <div style="flex: 1; min-width: 250px;">
    <p>
      欢迎阅读 <b>RF Analyzer 2.0</b> 用户手册。本指南将帮助您
      安装、配置并有效使用本应用进行频谱分析和信号解调。
    </p>
  </div>
  <div style="flex-shrink: 0; margin-left: 20px; margin-top: 10px;">
    <a href="https://play.google.com/store/apps/details?id=com.mantz_it.rfanalyzer">
      <img src="./assets/google_play_badge.png" style="max-width: 100%; height: auto; width: 200px;" alt="在Google Play获取">
    </a>
  </div>
</div>

## 快速入门教程 (YouTube)

<div style="text-align: center;">
  <a target="_blank" href="https://www.youtube.com/watch?v=sui54fqbImw">
    <img src="./assets/RF Analyzer Quick Start Tutorial Thumbnail.png" style="max-width: 100%; height: auto; width: 400px; border: 2px solid #888; border-radius: 28px;" alt="YouTube教程">
  </a>
</div>

## 功能特性
- 实时 FFT 和瀑布图频谱可视化
- 支持 **HackRF、RTL-SDR、Airspy、HydraSDR 和 IQ 文件回放**
- 模拟信号解调 (CW、AM、nFM、wFM、LSB、USB)
- 可调节 SDR 设置（频率、增益、采样率等）
- 可调节 FFT 设置（FFT大小、平均、峰值保持、帧率等）
- 原始 IQ 录制与回放
- 电台和波段书签
  - 从 SDR# 或 SDR++ 导入
  - 自动与在线列表同步（EiBi 数据库、POTA 和 SOTA 站点）

<p float="left">
  <img src="./assets/rtlsdr_source_tab.png" width="45%" />
  <img src="./assets/rtlsdr_demodulation_tab_fm.png" width="45%" />
</p>

### RF Analyzer 2.0 新特性
- 使用现代语言（Kotlin）和现代 Material Design 界面完全重写
- 解调可作为**后台服务**运行，无需前台应用
- 显著的性能提升
- 内置上下文相关帮助和完整的离线应用内手册
- 兼容 RTL-SDR Blog v4

---

您的第一步请参考[快速入门](./quickstart.md)章节。

关于如何安装应用和连接 SDR 设备，请参阅[安装与设置](./setup.md)章节。