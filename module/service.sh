#!/system/bin/sh
until [ "$(getprop sys.boot_completed)" = "1" ]; do sleep 2; done
sleep 5

# выдать заглушке право писать системные настройки (плитка работает без root-запроса)
for i in 1 2 3 4 5 6; do
  pm grant com.hz.tile android.permission.WRITE_SECURE_SETTINGS 2>/dev/null && break
  sleep 5
done

# опциональный хоткей Vol+ & Vol-:  touch /data/adb/hz_hotkey
[ -f /data/adb/hz_hotkey ] || exit 0
up=0; dn=0; fired=0
getevent -ql 2>/dev/null | while read -r _ type code val; do
  [ "$type" = "EV_KEY" ] || continue
  case "$code $val" in
    "KEY_VOLUMEUP DOWN")   up=1 ;;
    "KEY_VOLUMEUP UP")     up=0 ;;
    "KEY_VOLUMEDOWN DOWN") dn=1 ;;
    "KEY_VOLUMEDOWN UP")   dn=0 ;;
    *) continue ;;
  esac
  if [ $up = 1 ] && [ $dn = 1 ] && [ $fired = 0 ]; then
    fired=1
    /system/bin/hz >/dev/null 2>&1
  fi
  [ $up = 0 ] && [ $dn = 0 ] && fired=0
done
