package com.yihengquan.cpuspeed.flutter;

import android.content.Context;
import com.google.android.gms.measurement.api.AppMeasurementSdk;
import io.flutter.embedding.engine.dart.DartExecutor;
import io.flutter.plugin.common.MethodChannel;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: BaseMethodChannel.kt */
/* JADX INFO: loaded from: classes.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\b&\u0018\u0000 \u000b2\u00020\u0001:\u0001\u000bB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\t\u001a\u00020\nR\u0012\u0010\u0005\u001a\u00020\u0006X¦\u0004¢\u0006\u0006\u001a\u0004\b\u0007\u0010\b¨\u0006\f"}, d2 = {"Lcom/yihengquan/cpuspeed/flutter/BaseMethodChannel;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", AppMeasurementSdk.ConditionalUserProperty.NAME, "", "getName", "()Ljava/lang/String;", "setupChannel", "Lio/flutter/plugin/common/MethodChannel;", "Companion", "app_productionRelease"}, k = 1, mv = {1, 4, 2})
public abstract class BaseMethodChannel {
    private static final String channel = "cpuspeed.flutter/";

    public abstract String getName();

    public BaseMethodChannel(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public final MethodChannel setupChannel() {
        DartExecutor dartExecutor = FlutterManager.INSTANCE.getEngine().getDartExecutor();
        Intrinsics.checkNotNullExpressionValue(dartExecutor, "FlutterManager.engine.dartExecutor");
        return new MethodChannel(dartExecutor.getBinaryMessenger(), channel + getName());
    }
}
