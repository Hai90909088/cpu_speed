package io.flutter.plugins.firebaseanalytics;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import com.google.android.gms.measurement.api.AppMeasurementSdk;
import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import io.flutter.embedding.engine.plugins.FlutterPlugin;
import io.flutter.embedding.engine.plugins.activity.ActivityAware;
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding;
import io.flutter.plugin.common.BinaryMessenger;
import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;
import io.flutter.plugin.common.PluginRegistry;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class FirebaseAnalyticsPlugin implements MethodChannel.MethodCallHandler, FlutterPlugin, ActivityAware {
    private Activity activity;
    private FirebaseAnalytics firebaseAnalytics;
    private MethodChannel methodChannel;
    private PluginRegistry.Registrar registrar;

    @Override // io.flutter.embedding.engine.plugins.activity.ActivityAware
    public void onDetachedFromActivity() {
    }

    public static void registerWith(PluginRegistry.Registrar registrar) {
        FirebaseAnalyticsPlugin firebaseAnalyticsPlugin = new FirebaseAnalyticsPlugin();
        firebaseAnalyticsPlugin.registrar = registrar;
        firebaseAnalyticsPlugin.onAttachedToEngine(registrar.context(), registrar.messenger());
    }

    private Activity getActivity() {
        PluginRegistry.Registrar registrar = this.registrar;
        return registrar != null ? registrar.activity() : this.activity;
    }

    @Override // io.flutter.embedding.engine.plugins.FlutterPlugin
    public void onAttachedToEngine(FlutterPlugin.FlutterPluginBinding flutterPluginBinding) {
        onAttachedToEngine(flutterPluginBinding.getApplicationContext(), flutterPluginBinding.getBinaryMessenger());
    }

    private void onAttachedToEngine(Context context, BinaryMessenger binaryMessenger) {
        FirebaseApp.initializeApp(context);
        this.firebaseAnalytics = FirebaseAnalytics.getInstance(context);
        MethodChannel methodChannel = new MethodChannel(binaryMessenger, "plugins.flutter.io/firebase_analytics");
        this.methodChannel = methodChannel;
        methodChannel.setMethodCallHandler(this);
    }

    @Override // io.flutter.embedding.engine.plugins.FlutterPlugin
    public void onDetachedFromEngine(FlutterPlugin.FlutterPluginBinding flutterPluginBinding) {
        this.firebaseAnalytics = null;
        this.methodChannel = null;
    }

    @Override // io.flutter.embedding.engine.plugins.activity.ActivityAware
    public void onAttachedToActivity(ActivityPluginBinding activityPluginBinding) {
        setActivity(activityPluginBinding.getActivity());
    }

    @Override // io.flutter.embedding.engine.plugins.activity.ActivityAware
    public void onDetachedFromActivityForConfigChanges() {
        setActivity(null);
    }

    @Override // io.flutter.embedding.engine.plugins.activity.ActivityAware
    public void onReattachedToActivityForConfigChanges(ActivityPluginBinding activityPluginBinding) {
        setActivity(activityPluginBinding.getActivity());
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:26:0x0050  */
    @Override // io.flutter.plugin.common.MethodChannel.MethodCallHandler
    public void onMethodCall(MethodCall methodCall, MethodChannel.Result result) {
        switch (methodCall.method) {
            case "logEvent":
                handleLogEvent(methodCall, result);
                break;
            case "setUserId":
                handleSetUserId(methodCall, result);
                break;
            case "setCurrentScreen":
                handleSetCurrentScreen(methodCall, result);
                break;
            case "setAnalyticsCollectionEnabled":
                handleSetAnalyticsCollectionEnabled(methodCall, result);
                break;
            case "setSessionTimeoutDuration":
                handleSetSessionTimeoutDuration(methodCall, result);
                break;
            case "setUserProperty":
                handleSetUserProperty(methodCall, result);
                break;
            case "resetAnalyticsData":
                handleResetAnalyticsData(result);
                break;
            default:
                result.notImplemented();
                break;
        }
    }

    private void setActivity(Activity activity) {
        this.activity = activity;
    }

    private void handleLogEvent(MethodCall methodCall, MethodChannel.Result result) {
        this.firebaseAnalytics.logEvent((String) methodCall.argument(AppMeasurementSdk.ConditionalUserProperty.NAME), createBundleFromMap((Map) methodCall.argument("parameters")));
        result.success(null);
    }

    private void handleSetUserId(MethodCall methodCall, MethodChannel.Result result) {
        this.firebaseAnalytics.setUserId((String) methodCall.arguments);
        result.success(null);
    }

    private void handleSetCurrentScreen(MethodCall methodCall, MethodChannel.Result result) {
        if (getActivity() == null) {
            result.error("no_activity", "handleSetCurrentScreen requires a foreground activity", null);
            return;
        }
        this.firebaseAnalytics.setCurrentScreen(getActivity(), (String) methodCall.argument("screenName"), (String) methodCall.argument("screenClassOverride"));
        result.success(null);
    }

    private void handleSetAnalyticsCollectionEnabled(MethodCall methodCall, MethodChannel.Result result) {
        this.firebaseAnalytics.setAnalyticsCollectionEnabled(((Boolean) methodCall.arguments()).booleanValue());
        result.success(null);
    }

    private void handleSetSessionTimeoutDuration(MethodCall methodCall, MethodChannel.Result result) {
        this.firebaseAnalytics.setSessionTimeoutDuration(((Integer) methodCall.arguments()).intValue());
        result.success(null);
    }

    private void handleSetUserProperty(MethodCall methodCall, MethodChannel.Result result) {
        this.firebaseAnalytics.setUserProperty((String) methodCall.argument(AppMeasurementSdk.ConditionalUserProperty.NAME), (String) methodCall.argument("value"));
        result.success(null);
    }

    private void handleResetAnalyticsData(MethodChannel.Result result) {
        this.firebaseAnalytics.resetAnalyticsData();
        result.success(null);
    }

    private static Bundle createBundleFromMap(Map<String, Object> map) {
        if (map == null) {
            return null;
        }
        Bundle bundle = new Bundle();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            Object value = entry.getValue();
            String key = entry.getKey();
            if (value instanceof String) {
                bundle.putString(key, (String) value);
            } else if (value instanceof Integer) {
                bundle.putInt(key, ((Integer) value).intValue());
            } else if (value instanceof Long) {
                bundle.putLong(key, ((Long) value).longValue());
            } else if (value instanceof Double) {
                bundle.putDouble(key, ((Double) value).doubleValue());
            } else if (value instanceof Boolean) {
                bundle.putBoolean(key, ((Boolean) value).booleanValue());
            } else {
                throw new IllegalArgumentException("Unsupported value type: " + value.getClass().getCanonicalName());
            }
        }
        return bundle;
    }
}
