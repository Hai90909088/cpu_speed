package com.yihengquan.cpuspeed.flutter;

import android.content.Context;
import io.flutter.embedding.engine.FlutterEngine;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: FlutterManager.kt */
/* JADX INFO: loaded from: classes.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0016\u0010\r\u001a\u00020\u000e2\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u000f\u001a\u00020\u0010R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.¢\u0006\u0002\n\u0000R\u001a\u0010\u0005\u001a\u00020\u0006X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\u0007\u0010\b\"\u0004\b\t\u0010\nR\u000e\u0010\u000b\u001a\u00020\fX\u0082.¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/yihengquan/cpuspeed/flutter/FlutterManager;", "", "()V", "cpuChannel", "Lcom/yihengquan/cpuspeed/flutter/CPUMethodChannel;", "engine", "Lio/flutter/embedding/engine/FlutterEngine;", "getEngine", "()Lio/flutter/embedding/engine/FlutterEngine;", "setEngine", "(Lio/flutter/embedding/engine/FlutterEngine;)V", "simpleChannel", "Lcom/yihengquan/cpuspeed/flutter/SimpleMethodChannel;", "setup", "", "context", "Landroid/content/Context;", "app_productionRelease"}, k = 1, mv = {1, 4, 2})
public final class FlutterManager {
    public static final FlutterManager INSTANCE = new FlutterManager();
    private static CPUMethodChannel cpuChannel;
    public static FlutterEngine engine;
    private static SimpleMethodChannel simpleChannel;

    private FlutterManager() {
    }

    public final FlutterEngine getEngine() {
        FlutterEngine flutterEngine = engine;
        if (flutterEngine == null) {
            Intrinsics.throwUninitializedPropertyAccessException("engine");
        }
        return flutterEngine;
    }

    public final void setEngine(FlutterEngine flutterEngine) {
        Intrinsics.checkNotNullParameter(flutterEngine, "<set-?>");
        engine = flutterEngine;
    }

    public final void setup(FlutterEngine engine2, Context context) {
        Intrinsics.checkNotNullParameter(engine2, "engine");
        Intrinsics.checkNotNullParameter(context, "context");
        engine = engine2;
        simpleChannel = new SimpleMethodChannel(context);
        cpuChannel = new CPUMethodChannel(context);
    }
}
