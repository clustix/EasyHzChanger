#!/system/bin/sh
# Кнопка Action в Magisk / KernelSU / APatch
MODDIR=${0%/*}
exec sh "$MODDIR/system/bin/hz" toggle
