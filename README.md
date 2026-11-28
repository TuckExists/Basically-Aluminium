# Basically Aluminium

A vibe coded attempt to remake AluminumOS for x86, but lighter. It gives Android x86_64 a desktop in the style of Googlebook OS (Aluminium OS), built on Bliss OS 16 (Android 13) and aimed at older PCs such as a Ryzen 5 2500U with 8 GB of RAM.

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
| CPU | 64-bit x86 with SSE4.2 (Android x86_64 ABI) | 4 cores or more |
| RAM | 4 GB | 8 GB |
| Storage | 32 GB | 64 GB SSD |
| Firmware | UEFI | UEFI |
| GPU | Mesa GLES 3.x: Intel HD 500+, AMD GCN or newer | Vulkan-capable, for blur, animations and the Glowbar |
| AI | Gemini runs in the cloud on your own API key. No NPU needed. | |

Reference machine: Ryzen 5 2500U, 8 GB RAM, Vega 8 (recommended tier).
