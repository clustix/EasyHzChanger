#!/system/bin/sh

MODDIR=${0%/*}

# Ждём завершения загрузки (не более ~120 с).
i=0
while [ "$(getprop sys.boot_completed)" != "1" ] && [ $i -lt 120 ]; do
  sleep 1
  i=$((i + 1))
done
sleep 5

# Разрешаем плитке писать системные настройки без root-запроса.
i=0
while [ $i -lt 12 ]; do
  pm grant com.hz.tile android.permission.WRITE_SECURE_SETTINGS 2>/dev/null && break
  sleep 5
  i=$((i + 1))
done

# Опциональный хоткей Vol+ & Vol-: touch /data/adb/hz_hotkey
[ -f /data/adb/hz_hotkey ] || exit 0

getevent -ql 2>/dev/null | while read -r line; do
  set -- $line
  case "$1" in
    /dev/input/*) shift ;;
  esac
  [ $# -ge 3 ] || continue

  type=$1
  code=$2
  val=$3
  [ "$type" = "EV_KEY" ] || continue

  case "$code $val" in
    "KEY_VOLUMEUP DOWN")   up=1 ;;
    "KEY_VOLUMEUP UP")     up=0 ;;
    "KEY_VOLUMEDOWN DOWN") dn=1 ;;
    "KEY_VOLUMEDOWN UP")   dn=0 ;;
    *) continue ;;
  esac

  if [ "$up" = 1 ] && [ "$dn" = 1 ] && [ "$fired" = 0 ]; then
    fired=1
    sh "$MODDIR/system/bin/hz" toggle >/dev/null 2>&1
  fi
  if [ "$up" = 0 ] && [ "$dn" = 0 ]; then
    fired=0
  fi
done
