#!/system/bin/sh
MODDIR=${0%/*}
PKG=com.nondiat.camgallery
MARK=/data/adb/camgallery.installed
VER=$(grep '^version=' "$MODDIR/module.prop" | cut -d= -f2)

until [ "$(getprop sys.boot_completed)" = "1" ]; do sleep 5; done
sleep 10

# Камера проверяет, что Photos включён, иначе миниатюра показывает диалог
pm enable com.google.android.apps.photos >/dev/null 2>&1

# Ставим/обновляем APK, если его нет или версия модуля поменялась
if ! pm path "$PKG" >/dev/null 2>&1 || [ "$(cat $MARK 2>/dev/null)" != "$VER" ]; then
  cp "$MODDIR/camgallery.apk" /data/local/tmp/camgallery.apk
  if pm install -r /data/local/tmp/camgallery.apk >/dev/null 2>&1; then
    echo "$VER" > "$MARK"
  fi
  rm -f /data/local/tmp/camgallery.apk
fi
