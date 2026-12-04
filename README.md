# Hz Toggle

Магиск-модуль для быстрого переключения частоты обновления экрана: кнопка
Action в Magisk, команда `hz` и (опционально) плитка в шторке.

Модуль работает и без APK: кнопка Action и команда `hz` доступны всегда.
Плитка «Герцовка» появляется, только если в zip модуля лежит APK-заглушка
(без иконки в лаунчере). APK собирается автоматически в GitHub Actions.

## Установка

1. Magisk / KernelSU / APatch → Модули → «Установить из хранилища».
2. Выберите **внутренний `hz_tile_module.zip`**. GitHub Actions упаковывает
   artifact в ещё один zip: скачанный `hz_tile_module.zip` содержит
   `hz_tile_module.zip`. Ставить нужно тот, у которого в корне лежит
   `module.prop`.
3. Перезагрузите устройство.
4. Шторка → карандаш → добавьте плитку «Герцовка».

Готовый zip без вложенного архива лежит в Releases. Он создаётся
автоматически при пуше тега:

```
git tag v1.1
git push origin v1.1
```

## Использование

```
su -c hz              # переключить: low <-> max
su -c hz 60           # 60 Гц
su -c hz 120          # конкретная частота
su -c hz max          # максимальная частота
su -c hz low          # минимальная частота (по умолчанию 60)
su -c hz status       # максимум, минимум и текущее состояние
```

Максимальная частота определяется из `dumpsys display`. Если определилась
неверно, задайте её вручную:

```
echo 120 > /data/adb/hz_max
```

Минимальную частоту можно изменить так:

```
echo 60 > /data/adb/hz_low
```

Опциональный хоткей Volume+ и Volume- одновременно:

```
touch /data/adb/hz_hotkey
```

## Сборка

GitHub: залить репозиторий → Actions → artifact `hz_tile_module`.

Локально:

```
./gradlew assembleDebug
cp app/build/outputs/apk/debug/app-debug.apk module/system/app/HzTile/HzTile.apk
rm -f module/system/app/HzTile/.placeholder
(cd module && zip -r ../hz_tile_module.zip .)
```

## Если модуль не ставится

- Проверьте, что в zip в корне есть `module.prop`:
  `unzip -l hz_tile_module.zip | grep module.prop`.
- Ошибка `This zip is not a Magisk module!` значит, что установлен внешний
  архив artifact, а не модуль внутри него.
