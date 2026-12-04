#!/system/bin/sh
SKIPUNZIP=0

ui_print "- Easy Hz Changer"

set_perm "$MODPATH/system/bin/hz" 0 0 0755
set_perm "$MODPATH/service.sh" 0 0 0755
set_perm "$MODPATH/action.sh" 0 0 0755
set_perm "$MODPATH/module.prop" 0 0 0644

apk="$MODPATH/system/app/HzTile/HzTile.apk"
if [ -f "$apk" ]; then
  rm -f "$MODPATH/system/app/HzTile/.placeholder"
  set_perm "$apk" 0 0 0644
  ui_print "- Плитка: после перезагрузки добавьте 'Герцовка' в шторку"
else
  rm -f "$MODPATH/system/app/HzTile/.placeholder"
  rmdir "$MODPATH/system/app/HzTile" 2>/dev/null
  ui_print "- APK не найден: работают только кнопка Action и команда hz"
fi

ui_print "- Команда: su -c hz  (toggle | status | max | low | 60 | 120)"
