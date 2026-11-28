#!/bin/sh
# Bakes the Basically Aluminium shell into Bliss OS's system image as a built-in system app and rebuilds the ISO.
# Input: base/Bliss-*.iso. Output: out/BasicallyAluminium.iso. Needs: 7z, fsck.erofs, mkfs.erofs, debugfs, xorriso.
set -e
R=$(cd "$(dirname "$0")/.." && pwd); W=/workspace/work/ba-work; ISO=$(ls $R/base/Bliss-*.iso)
APK=$R/shell/out/BasicallyAluminiumShell.apk
mkdir -p $W/iso $R/out
[ -f $W/efs_out/system.img ] || fsck.erofs --extract=$W/efs_out $W/system.efs
cp --sparse=always $W/efs_out/system.img $W/system.new.img
D="/sbin/debugfs -w $W/system.new.img"
# 1. Add the shell as a built-in system_ext priv-app.
$D -R "mkdir /system/system_ext/priv-app/BasicallyAluminiumShell"
$D -R "write $APK /system/system_ext/priv-app/BasicallyAluminiumShell/BasicallyAluminiumShell.apk"
$D -R "set_inode_field /system/system_ext/priv-app/BasicallyAluminiumShell mode 040755"
$D -R "set_inode_field /system/system_ext/priv-app/BasicallyAluminiumShell/BasicallyAluminiumShell.apk mode 0100644"
# SELinux labels: debugfs writes no xattrs, so set them as the build would.
for f in /system/system_ext/priv-app/BasicallyAluminiumShell /system/system_ext/priv-app/BasicallyAluminiumShell/BasicallyAluminiumShell.apk; do
  $D -R "ea_set $f security.selinux u:object_r:system_file:s0"
done
# 2. Remove the third-party Taskbar; our shelf replaces it. Launcher3QuickStep stays for now as the Recents provider.
for p in com.farmerbb.taskbar com.farmerbb.taskbar.support; do
  for f in $($D -R "ls /system/system_ext/priv-app/$p" 2>/dev/null | tr -s ' ' '\n' | grep -vE '^\(|^[0-9]+$|^\.\.?$' ); do
    $D -R "rm /system/system_ext/priv-app/$p/$f" 2>/dev/null || true; done
  $D -R "rmdir /system/system_ext/priv-app/$p" 2>/dev/null || true
done
/sbin/e2fsck -fy $W/system.new.img >/dev/null 2>&1 || true
# 3. Repack the EROFS wrapper the way Bliss ships it, then the ISO.
rm -rf $W/efs_new && mkdir -p $W/efs_new && mv $W/system.new.img $W/efs_new/system.img
cp $W/efs_out/system_image_info.txt $W/efs_new/
mkfs.erofs -zlz4hc $W/system.new.efs $W/efs_new >/dev/null
cd $W/iso && 7z x -y $ISO >/dev/null && cp $W/system.new.efs system.efs
sed -i 's/Bliss OS/Basically Aluminium/g' boot/grub/grub.cfg efi/boot/android.cfg isolinux/isolinux.cfg 2>/dev/null || true
sed -i 's/BlissOS-16.9.7 2024-10-11/Basically Aluminium/; s/Run BlissOS-16.9.7/Run Basically Aluminium/; s/Install BlissOS-16.9.7/Install Basically Aluminium/' efi/boot/android.cfg isolinux/isolinux.cfg
# Install with root: the installer copies extra boot flags from /proc/cmdline into the installed GRUB config, so root persists.
grep -q 'Installation + Root' efi/boot/android.cfg || sed -i '/^\s*add_entry "Installation" INSTALL=1$/a \	add_entry "Installation + Root (KernelSU)" INSTALL=1 syscall_hardening=off' efi/boot/android.cfg
# Root boot option: KernelSU is in the Bliss kernel; syscall_hardening=off makes its grants actually reach apps.
grep -q 'Root (KernelSU)' efi/boot/android.cfg || sed -i '/add_entry "\$live PC-Mode (Default)" quiet PC_MODE=1$/a add_entry "$live PC-Mode + Root (KernelSU)" quiet PC_MODE=1 syscall_hardening=off' efi/boot/android.cfg
# Google's setup wizard crashes at 'Copy apps & data' on this base; skip it on every entry (sign in later in Settings).
grep -q 'SETUPWIZARD=0 #ba' efi/boot/android.cfg || { sed -i 's/^\(\s*add_entry "[^"]*"\)\(.*\)$/\1\2 SETUPWIZARD=0/' efi/boot/android.cfg; echo '# SETUPWIZARD=0 #ba' >> efi/boot/android.cfg; }
sed -i '/^\s*append /{/SETUPWIZARD/!s/$/ SETUPWIZARD=0/}' isolinux/isolinux.cfg
# 7z extracts El Torito images as a fake [BOOT] folder; drop it. Reuse Bliss's isohybrid MBR so Rufus can DD-write it.
rm -rf "$W/iso/[BOOT]"; head -c 432 $ISO > $W/isohdpfx.bin
xorriso -as mkisofs -o $R/out/BasicallyAluminium.iso -V BASICALLY_ALUMINIUM -J -R -isohybrid-mbr $W/isohdpfx.bin \
  -b isolinux/isolinux.bin -c isolinux/boot.cat -no-emul-boot -boot-load-size 4 -boot-info-table \
  -eltorito-alt-boot -e boot/grub/efi.img -no-emul-boot -isohybrid-gpt-basdat . 2>&1 | tail -2
ls -la $R/out/BasicallyAluminium.iso
