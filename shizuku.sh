#!/data/data/com.termux/files/usr/bin/bash
# Conecta adb por depuración inalámbrica y arranca Shizuku
P=$1
[ -z "$P" ] && read -p "Puerto de depuración inalámbrica: " P
D=127.0.0.1:$P
adb connect $D
adb -s $D get-state 2>/dev/null | grep -q device || { echo "ERROR: adb no conectó"; exit 1; }
adb -s $D shell 'L=$(ls $(dirname $(pm path moe.shizuku.privileged.api | head -1 | cut -d: -f2))/lib/*/libshizuku.so) && $L' && echo OK
