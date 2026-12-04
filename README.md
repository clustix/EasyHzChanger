# Hz Toggle
Модуль работает и без APK (кнопка Action, команда `hz`).
Плитка в шторке появляется, если в модуль положен APK-заглушка (без иконки в лаунчере, ~30 КБ):

* GitHub: залить репозиторий -> Actions -> artifact hz_tile_module (готовый zip)
* Локально: `gradle assembleDebug`, app/build/outputs/apk/debug/app-debug.apk ->
  module/system/app/HzTile/HzTile.apk, затем zip содержимого папки module/
После установки: перезагрузка -> шторка -> карандаш -> плитка "Герцовка".
