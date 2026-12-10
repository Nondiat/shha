# Camera → Gallery Redirect (KernelSU Next + Vector)

Миниатюра Pixel Camera шлёт интент на Google Photos (`HostPhotoPagerActivity`).
Хук (Vector/LSPosed) подменяет его на `ACTION_VIEW -> com.miui.gallery`,
при ненайденной галерее откат в Photos.

## Сборка (без ПК)
1. Залить содержимое в репозиторий на GitHub.
2. Actions -> последний запуск -> артефакт CameraGalleryRedirect-KSU-module (zip с APK внутри).

## Установка
1. KernelSU Next -> Модули -> Установить из хранилища -> выбрать CameraGalleryRedirect-KSU.zip, перезагрузить.
2. Vector -> Модули -> включить Camera Gallery Redirect, scope: Google Camera.
3. Остановить камеру принудительно, нажать миниатюру.

Лог: Vector -> Журналы, строки "CamGallery".
Другая галерея: TARGET_PKG в Hook.java.
