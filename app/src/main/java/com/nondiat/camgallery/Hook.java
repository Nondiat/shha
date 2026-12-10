package com.nondiat.camgallery;

import android.app.Instrumentation;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * Pixel Camera -> миниатюра/предпросмотр открывает com.miui.gallery вместо Google Photos.
 * Работает в Vector / LSPosed через legacy API (Vector поддерживает его наравне с modern).
 */
public class Hook implements IXposedHookLoadPackage {

    private static final String TAG = "CamGallery: ";
    private static final String CAMERA_PKG = "com.google.android.GoogleCamera";
    private static final String PHOTOS_PKG = "com.google.android.apps.photos";
    private static final String TARGET_PKG = "com.miui.gallery";

    /** Копия исходного интента и индекс аргумента, чтобы откатиться, если галерея не найдена. */
    private static final class Saved {
        final int index;
        final Intent original;
        Saved(int index, Intent original) { this.index = index; this.original = original; }
    }

    private static final ThreadLocal<Saved> SAVED = new ThreadLocal<>();

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) {
        if (!CAMERA_PKG.equals(lp.packageName)) return;

        XC_MethodHook hook = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                SAVED.remove();
                try {
                    for (int k = 0; k < param.args.length; k++) {
                        Object a = param.args[k];
                        if (!(a instanceof Intent)) continue;
                        Intent i = (Intent) a;
                        if (!isPhotosViewer(i)) continue;
                        Saved s = new Saved(k, new Intent(i));
                        redirect(i);
                        SAVED.set(s);
                        break;
                    }
                } catch (Throwable t) {
                    XposedBridge.log(TAG + t);
                }
            }

            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                Saved s = SAVED.get();
                SAVED.remove();
                if (s == null) return;
                Throwable t = param.getThrowable();
                if (!(t instanceof ActivityNotFoundException)) return;
                // Галерея не нашлась/не принимает интент: открываем как раньше, в Photos.
                try {
                    XposedBridge.log(TAG + "gallery not found, fallback to Photos");
                    Object[] args = param.args.clone();
                    args[s.index] = s.original;
                    Object r = XposedBridge.invokeOriginalMethod(param.method, param.thisObject, args);
                    param.setResult(r);
                } catch (Throwable e) {
                    XposedBridge.log(TAG + "fallback failed: " + e);
                }
            }
        };

        // Покрывает Activity/Context.startActivity* из процесса камеры.
        XposedBridge.hookAllMethods(Instrumentation.class, "execStartActivity", hook);
        XposedBridge.log(TAG + "hooked " + lp.packageName);
    }

    private static boolean isPhotosViewer(Intent i) {
        String pkg = i.getComponent() != null
                ? i.getComponent().getPackageName()
                : i.getPackage();
        // Только открытие конкретного снимка/видео (есть data), остальное из Photos не трогаем.
        return PHOTOS_PKG.equals(pkg) && i.getData() != null;
    }

    private static void redirect(Intent i) {
        Uri data = i.getData();
        String type = i.getType();
        XposedBridge.log(TAG + "redirect " + i);

        i.setComponent(null);
        i.setPackage(TARGET_PKG);
        i.setAction(Intent.ACTION_VIEW);
        i.setDataAndType(data, type != null ? type : "image/*");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    }
}
