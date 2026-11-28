# Basically Aluminium — roadmap
Target: Ryzen 2500U (Zen 1, Vega 8), 8 GB RAM. An Android x86_64 lookalike of Googlebook OS.

1. Base: Bliss OS 16.9.7 (Android 13) official x86_64 ISO from the SourceForge archive. Verify the checksum.
2. Unpack the ISO (kernel, initrd.img, system.efs/sfs) and keep the tree in git.
3. Root as a setup choice: KernelSU is built in. Expose it as a toggle in the setup wizard or boot menu. Magisk initrd patching is the fallback.
4. Desktop: a Googlebook-style launcher/taskbar (based on Smart Dock/Boringdroid), a theme and wallpaper, and a Glowbar-style accent.
5. Gemini side panel: the Gemini website (gemini.google.com) docked on the right, built into the shell.
6. Repack the ISO and boot-test it in QEMU (no KVM, so it will be slow), then test on real hardware.

## Variants (decided 2026-11-28)
- gapps: Bliss 16.9.7 gapps base, full Google services (Play Games save sync).
- foss: Bliss 16.9.7 FOSS base with microG; lighter. Build after Beta 2 testing.
