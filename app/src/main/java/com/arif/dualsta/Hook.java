package com.arif.dualsta;

import android.content.res.Resources;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class Hook implements IXposedHookLoadPackage {
    private static final String KEY = "config_wifiMultiStaMultiInternetConcurrencyEnabled";

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) {
        if (!"android".equals(lpparam.packageName)) return;

        XposedHelpers.findAndHookMethod(Resources.class, "getBoolean", int.class, new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                try {
                    if (param.hasThrowable() || Boolean.TRUE.equals(param.getResult())) return;
                    Resources res = (Resources) param.thisObject;
                    String n = res.getResourceEntryName((Integer) param.args[0]);
                    if (KEY.equals(n) || "config_wifiMultiStaLocalOnlyConcurrencyEnabled".equals(n)) {
                        param.setResult(true);
                        XposedBridge.log("DualSTA: " + n + " -> true");
                    }
                } catch (Throwable ignored) {
                }
            }
        });
        XposedBridge.log("DualSTA: hook installed");
    }
}
