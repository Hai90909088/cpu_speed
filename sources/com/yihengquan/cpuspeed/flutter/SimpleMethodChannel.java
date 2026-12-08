package com.yihengquan.cpuspeed.flutter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import com.google.android.gms.common.internal.ImagesContract;
import com.google.android.gms.measurement.api.AppMeasurementSdk;
import com.google.firebase.analytics.FirebaseAnalytics;
import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SimpleMethodChannel.kt */
/* JADX INFO: loaded from: classes.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0006\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0018\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0013\u001a\u00020\fH\u0002J\u0010\u0010\u0014\u001a\u00020\u00122\u0006\u0010\u0002\u001a\u00020\u0003H\u0002J\u0010\u0010\u0015\u001a\u00020\u00122\u0006\u0010\u0002\u001a\u00020\u0003H\u0002J\u0018\u0010\u0016\u001a\u00020\u00122\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0017\u001a\u00020\fH\u0002R\u001b\u0010\u0005\u001a\u00020\u00068BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\t\u0010\n\u001a\u0004\b\u0007\u0010\bR\u000e\u0010\u000b\u001a\u00020\fX\u0082D¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\u00020\fX\u0096D¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u000e\u0010\u0010\u001a\u00020\fX\u0082D¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/yihengquan/cpuspeed/flutter/SimpleMethodChannel;", "Lcom/yihengquan/cpuspeed/flutter/BaseMethodChannel;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "channel", "Lio/flutter/plugin/common/MethodChannel;", "getChannel", "()Lio/flutter/plugin/common/MethodChannel;", "channel$delegate", "Lkotlin/Lazy;", "githubIssueLink", "", AppMeasurementSdk.ConditionalUserProperty.NAME, "getName", "()Ljava/lang/String;", "playStoreLink", "openLink", "", ImagesContract.URL, "sendFeedback", "shareApp", "toast", NotificationCompat.CATEGORY_MESSAGE, "app_productionRelease"}, k = 1, mv = {1, 4, 2})
public final class SimpleMethodChannel extends BaseMethodChannel {

    /* JADX INFO: renamed from: channel$delegate, reason: from kotlin metadata */
    private final Lazy channel;
    private final String githubIssueLink;
    private final String name;
    private final String playStoreLink;

    private final MethodChannel getChannel() {
        return (MethodChannel) this.channel.getValue();
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SimpleMethodChannel(final Context context) {
        super(context);
        Intrinsics.checkNotNullParameter(context, "context");
        this.name = "ui";
        this.channel = LazyKt.lazy(new SimpleMethodChannel$channel$2(this));
        this.playStoreLink = "https://play.google.com/store/apps/details?id=com.yihengquan.cpuspeed";
        this.githubIssueLink = "https://github.com/HenryQuan/CPUSpeed/issues";
        getChannel().setMethodCallHandler(new MethodChannel.MethodCallHandler() { // from class: com.yihengquan.cpuspeed.flutter.SimpleMethodChannel.1
            /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
            @Override // io.flutter.plugin.common.MethodChannel.MethodCallHandler
            public final void onMethodCall(MethodCall call, MethodChannel.Result result) {
                Intrinsics.checkNotNullParameter(call, "call");
                Intrinsics.checkNotNullParameter(result, "<anonymous parameter 1>");
                String str = call.method;
                if (str != null) {
                    switch (str.hashCode()) {
                        case -1263203643:
                            if (str.equals("openUrl")) {
                                SimpleMethodChannel simpleMethodChannel = SimpleMethodChannel.this;
                                Context context2 = context;
                                Object objArgument = call.argument(ImagesContract.URL);
                                Intrinsics.checkNotNull(objArgument);
                                Intrinsics.checkNotNullExpressionValue(objArgument, "call.argument<String>(\"url\")!!");
                                simpleMethodChannel.openLink(context2, (String) objArgument);
                                return;
                            }
                            break;
                        case -191501435:
                            if (str.equals("feedback")) {
                                SimpleMethodChannel.this.sendFeedback(context);
                                return;
                            }
                            break;
                        case 109400031:
                            if (str.equals(FirebaseAnalytics.Event.SHARE)) {
                                SimpleMethodChannel.this.shareApp(context);
                                return;
                            }
                            break;
                        case 110532135:
                            if (str.equals("toast")) {
                                SimpleMethodChannel simpleMethodChannel2 = SimpleMethodChannel.this;
                                Context context3 = context;
                                Object objArgument2 = call.argument("message");
                                Intrinsics.checkNotNull(objArgument2);
                                Intrinsics.checkNotNullExpressionValue(objArgument2, "call.argument<String>(\"message\")!!");
                                simpleMethodChannel2.toast(context3, (String) objArgument2);
                                return;
                            }
                            break;
                    }
                }
                throw new Error("Method not found, " + call.method);
            }
        });
    }

    @Override // com.yihengquan.cpuspeed.flutter.BaseMethodChannel
    public String getName() {
        return this.name;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void toast(Context context, String msg) {
        Toast.makeText(context, msg, 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void shareApp(Context context) {
        Intent intent = new Intent("android.intent.action.SEND");
        intent.setType("text/plain");
        intent.putExtra("android.intent.extra.TEXT", this.playStoreLink);
        ContextCompat.startActivity(context, Intent.createChooser(intent, "Share CPUSpeed"), null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void sendFeedback(Context context) {
        openLink(context, this.githubIssueLink);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void openLink(Context context, String url) {
        CustomTabsIntent customTabsIntentBuild = new CustomTabsIntent.Builder().build();
        Intrinsics.checkNotNullExpressionValue(customTabsIntentBuild, "builder.build()");
        customTabsIntentBuild.launchUrl(context, Uri.parse(url));
    }
}
