SKIPUNZIP=0
set_perm $MODPATH/system/bin/hz 0 0 0755
set_perm $MODPATH/action.sh 0 0 0755
if [ -f "$MODPATH/system/app/HzTile/HzTile.apk" ]; then
  ui_print "- Плитка: после перезагрузки добавьте 'Герцовка' в шторку (карандаш)"
else
  ui_print "- APK не найден: работают только кнопка Action и команда hz"
fi
ui_print "- Команда: su -c hz  (toggle | 60 | max | status)"
