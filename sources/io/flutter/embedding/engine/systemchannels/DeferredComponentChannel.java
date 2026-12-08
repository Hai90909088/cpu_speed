package io.flutter.embedding.engine.systemchannels;

import io.flutter.FlutterInjector;
import io.flutter.Log;
import io.flutter.embedding.engine.dart.DartExecutor;
import io.flutter.embedding.engine.deferredcomponents.DeferredComponentManager;
import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;
import io.flutter.plugin.common.StandardMethodCodec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class DeferredComponentChannel {
    private static final String TAG = "DeferredComponentChannel";
    private final MethodChannel channel;
    private DeferredComponentManager deferredComponentManager;
    private Map<String, List<MethodChannel.Result>> moduleNameToResults;
    final MethodChannel.MethodCallHandler parsingMethodHandler = new MethodChannel.MethodCallHandler() { // from class: io.flutter.embedding.engine.systemchannels.DeferredComponentChannel.1
        @Override // io.flutter.plugin.common.MethodChannel.MethodCallHandler
        public void onMethodCall(MethodCall methodCall, MethodChannel.Result result) {
            if (DeferredComponentChannel.this.deferredComponentManager == null) {
                return;
            }
            String str = methodCall.method;
            Map map = (Map) methodCall.arguments();
            Log.v(DeferredComponentChannel.TAG, "Received '" + str + "' message.");
            int iIntValue = ((Integer) map.get("loadingUnitId")).intValue();
            String str2 = (String) map.get("moduleName");
            byte b = -1;
            int iHashCode = str.hashCode();
            if (iHashCode != -1004447972) {
                if (iHashCode != 399701758) {
                    if (iHashCode == 520962947 && str.equals("installDeferredComponent")) {
                        b = 0;
                    }
                } else if (str.equals("getDeferredComponentInstallState")) {
                    b = 1;
                }
            } else if (str.equals("uninstallDeferredComponent")) {
                b = 2;
            }
            if (b == 0) {
                DeferredComponentChannel.this.deferredComponentManager.installDeferredComponent(iIntValue, str2);
                if (!DeferredComponentChannel.this.moduleNameToResults.containsKey(str2)) {
                    DeferredComponentChannel.this.moduleNameToResults.put(str2, new ArrayList());
                }
                ((List) DeferredComponentChannel.this.moduleNameToResults.get(str2)).add(result);
                return;
            }
            if (b == 1) {
                result.success(DeferredComponentChannel.this.deferredComponentManager.getDeferredComponentInstallState(iIntValue, str2));
            } else if (b == 2) {
                DeferredComponentChannel.this.deferredComponentManager.uninstallDeferredComponent(iIntValue, str2);
                result.success(null);
            } else {
                result.notImplemented();
            }
        }
    };

    public DeferredComponentChannel(DartExecutor dartExecutor) {
        MethodChannel methodChannel = new MethodChannel(dartExecutor, "flutter/deferredcomponent", StandardMethodCodec.INSTANCE);
        this.channel = methodChannel;
        methodChannel.setMethodCallHandler(this.parsingMethodHandler);
        this.deferredComponentManager = FlutterInjector.instance().deferredComponentManager();
        this.moduleNameToResults = new HashMap();
    }

    public void setDeferredComponentManager(DeferredComponentManager deferredComponentManager) {
        this.deferredComponentManager = deferredComponentManager;
    }

    public void completeInstallSuccess(String str) {
        if (this.moduleNameToResults.containsKey(str)) {
            Iterator<MethodChannel.Result> it = this.moduleNameToResults.get(str).iterator();
            while (it.hasNext()) {
                it.next().success(null);
            }
            this.moduleNameToResults.get(str).clear();
        }
    }

    public void completeInstallError(String str, String str2) {
        if (this.moduleNameToResults.containsKey(str)) {
            Iterator<MethodChannel.Result> it = this.moduleNameToResults.get(str).iterator();
            while (it.hasNext()) {
                it.next().error("DeferredComponent Install failure", str2, null);
            }
            this.moduleNameToResults.get(str).clear();
        }
    }
}
