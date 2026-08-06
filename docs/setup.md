# 安装与设置

本节介绍如何安装 RF Analyzer 应用以及如何连接射频信号源。关于 SDR 配置的详细信息，请参见 [SDR 信号源](./sdr-source.md)章节。

## 安装

### 安装应用

本应用可通过 Google Play Store 下载。请使用以下链接：

[https://play.google.com/store/apps/details?id=com.mantz_it.rfanalyzer](https://play.google.com/store/apps/details?id=com.mantz_it.rfanalyzer)

<a href="https://play.google.com/store/apps/details?id=com.mantz_it.rfanalyzer"><p align="center"><img src="./assets/google_play_badge.png" alt="RF Analyzer on Google Play" width="200px"></p></a>

您可以免费试用所有功能，享有 7 天试用期和最多 60 分钟的分析器使用时间。

如果您喜欢它，一次性应用内购买即可解锁完整版——无需订阅、无需账户、无广告。

本应用是一个业余项目，倾注了热情和无数小时的开发时间。支持本应用有助于我继续开发和改进它。谢谢您！🙏

### 安装 SDR 驱动（应用）

!!! note "仅 RTL-SDR 需要此步骤"
    RF Analyzer 使用免费的 [RTL-SDR 驱动应用](https://play.google.com/store/apps/details?id=marto.rtl_tcp_andro)（适用于 Android）来与 RTL-SDR 设备进行通信。

该驱动可以通过 Google Play 像其他应用一样安装。安装完成后无需进一步操作。无需手动启动驱动应用。RF Analyzer 在开始采样时会自动在后台运行该驱动。

HackRF 不需要此驱动，因为 RF Analyzer 使用内置驱动。

## 连接 SDR 硬件

### 通过 USB 连接 HackRF 和 RTL-SDR

HackRF 和 RTL-SDR 设备通过 [USB OTG 适配器](https://en.wikipedia.org/wiki/USB_On-The-Go) 连接到您的 Android 设备。您可能在购买手机时已经随附了这样的适配器，它通常用于将数据从旧手机传输到新手机。

![](./assets/tutorial_connect_sdr.png)

连接 SDR 时，RTL-SDR 驱动应用会立即显示一个请求设备权限的对话框。

!!! note "RTL-SDR 驱动的权限请求也会在连接 HackRF 时出现。可以接受或拒绝。RF Analyzer 在启动 SDR 时会显示自己的权限对话框。"

RF Analyzer 在检测到相应设备插入且应用当前处于打开状态时，会自动选择 RTL-SDR 或 HackRF 作为信号源类型。

### 通过 TCP 连接 RTL-SDR

RTL-SDR 可以设置在计算机上并通过网络访问/操作。在您的主机计算机上，执行 `rtl_tcp` 来启动一个 SDR 服务器。以下命令行在 TCP 端口 4242 上启动服务器，假设您主机的 IP 地址为 192.168.0.42：

```shell
rtl_tcp -a 192.168.0.42 -p 4242
```

在 RF Analyzer 应用的信号源选项卡下拉菜单中选择 **RTL-SDR**。在启动分析器之前，向下滚动并启用**外部服务器**。输入 IP 地址和端口：

之后，按**播放**按钮启动分析器。

!!! warning "防火墙可能阻止对服务器的访问"
    如果您的主机计算机位于防火墙之后或安装了本地防火墙，RF Analyzer 可能无法连接到端口。在这种情况下，请向防火墙添加例外规则，允许对 `rtl_tcp` 中指定的端口进行入站访问。

### 文件源（回放录音和 IQ 文件）

RF Analyzer 可以回放以 RTL-SDR（`rtl_sdr`）或 HackRF（`hackrf_transfer -r`）格式保存的射频采样文件：

- RTL-SDR：交错、8位、**无符号** IQ 采样
- HackRF：交错、8位、**有符号** IQ 采样

在这两种情况下，同相分量 (**I**) 在前，正交分量 (**Q**) 在后。

在 RF Analyzer 的信号源选项卡中选择**文件源**。选择**打开文件**从存储器中打开文件，或选择**录音**来回放之前录制的采集数据。

从存储器中选择文件时，正确指定频率、采样率和文件格式（HackRF 与 RTL-SDR）非常重要。如果这些值不正确，文件将无法正确回放。RF Analyzer 会尝试从导入的文件名中自动检测这些设置，但不能保证一定成功。如果数据无法正确回放，请仔细检查这些值。

---

## 启动分析器

[快速入门](./quickstart.md)章节简要说明了使用本应用接收信号的所有必要步骤。关于所有 UI 元素的详细信息，请参见[用户界面](./ui-overview.md)章节以及后续章节（[SDR 信号源](./sdr-source.md)、[FFT 与瀑布图显示](./fft.md)、[解调](./demodulation.md)、[录音](./recording.md)和[设置](./settings.md)）。