#!/system/bin/sh
SKIPUNZIP=0
ui_print "- Camera Gallery Redirect"

if [ ! -f "$MODPATH/camgallery.apk" ]; then
  abort "! camgallery.apk не найден в архиве"
fi

set_perm_recursive "$MODPATH" 0 0 0755 0644
set_perm "$MODPATH/service.sh" 0 0 0755
set_perm "$MODPATH/uninstall.sh" 0 0 0755

# Пробуем поставить APK сразу, если не выйдет - поставится при загрузке (service.sh)
cp "$MODPATH/camgallery.apk" /data/local/tmp/camgallery.apk 2>/dev/null
if pm install -r /data/local/tmp/camgallery.apk >/dev/null 2>&1; then
  ui_print "- APK установлен"
  echo "v1.1" > /data/adb/camgallery.installed
else
  ui_print "- APK будет установлен при загрузке"
fi
rm -f /data/local/tmp/camgallery.apk

ui_print "- Дальше: Vector -> Модули -> включить Camera Gallery Redirect"
ui_print "  scope: Google Camera, затем перезапустить камеру"
ui_print "- Google Photos должен быть включён"
