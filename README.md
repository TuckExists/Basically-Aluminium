# Basically Aluminium

A vibe coded attempt to remake AluminumOS for x86, but lighter. It gives Android x86_64 a desktop in the style of Googlebook OS (Aluminium OS), built on Bliss OS 16 (Android 13) and aimed at older PCs such as an HP All-in-One with a Ryzen 3 and 8 GB of RAM.

Not affiliated with Google. No Google or Googlebook OS binaries are included in this repo.

## Goals
- A desktop shell and launcher in the style of Googlebook OS
- Root (KernelSU) offered as a choice during setup
- A Gemini sidebar that uses your own API key
- Boots on AMD and older Intel hardware

See ROADMAP.md for progress.

## System requirements

| | Minimum | Recommended |
|---|---|---|
| CPU | 64-bit x86 with SSE4.2 (Android x86_64 ABI) | 4 threads or more |
| RAM | 4 GB | 8 GB |
| Storage | 32 GB | 64 GB SSD |
| Firmware | UEFI | UEFI |
| GPU | Mesa GLES 3.x: Intel HD 500+, AMD GCN or newer | Vulkan-capable, for blur, animations and the Glowbar |
| AI | Gemini runs in the cloud on your own API key. No NPU needed. | |

Reference machine: HP All-in-One 24-df0xxx, AMD Ryzen 3 with Radeon Vega 3 (most likely a 3250U), 8 GB RAM, Realtek RTL8821CE Wi-Fi. The Bliss 16 kernel (6.1.112) ships amdgpu, rtw_8821ce and hid-multitouch drivers for it.

### ARM (arm64)

| | Minimum | Recommended |
|---|---|---|
| CPU | arm64 (ARMv8-A), 4 cores | big.LITTLE with Cortex-A72 cores or newer |
| RAM | 4 GB | 8 GB |
| Storage | 32 GB | 64 GB |
| GPU | Any. With no mainline driver, it falls back to software rendering and a lighter effects mode. | Mainline Mesa GLES 3.x or Vulkan (e.g. Mali via Panfrost) |
| Base | Waydroid (arm64 Android) on a mainline Linux, such as postmarketOS | |

ARM test machine: Lenovo IdeaPad S330 Chromebook (MediaTek MT8173C, PowerVR GX6250, 4 GB) on postmarketOS. Its GPU's open driver is still experimental, so expect software rendering.
