package io.flutter.plugins.firebase.core;

import android.content.Context;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import io.flutter.embedding.engine.plugins.FlutterPlugin;
import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;
import io.flutter.plugin.common.PluginRegistry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

/* JADX INFO: loaded from: classes.dex */
public class FlutterFirebaseCorePlugin implements FlutterPlugin, MethodChannel.MethodCallHandler {
    private static final String CHANNEL_NAME = "plugins.flutter.io/firebase_core";
    private static final String KEY_API_KEY = "apiKey";
    private static final String KEY_APP_ID = "appId";
    private static final String KEY_APP_NAME = "appName";
    private static final String KEY_DATABASE_URL = "databaseURL";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_IS_AUTOMATIC_DATA_COLLECTION_ENABLED = "isAutomaticDataCollectionEnabled";
    private static final String KEY_MESSAGING_SENDER_ID = "messagingSenderId";
    private static final String KEY_NAME = "name";
    private static final String KEY_OPTIONS = "options";
    private static final String KEY_PLUGIN_CONSTANTS = "pluginConstants";
    private static final String KEY_PROJECT_ID = "projectId";
    private static final String KEY_STORAGE_BUCKET = "storageBucket";
    private static final String KEY_TRACKING_ID = "trackingId";
    private Context applicationContext;
    private MethodChannel channel;
    private boolean coreInitialized = false;

    public FlutterFirebaseCorePlugin() {
    }

    private FlutterFirebaseCorePlugin(Context context) {
        this.applicationContext = context;
    }

    public static void registerWith(PluginRegistry.Registrar registrar) {
        new MethodChannel(registrar.messenger(), CHANNEL_NAME).setMethodCallHandler(new FlutterFirebaseCorePlugin(registrar.context()));
    }

    @Override // io.flutter.embedding.engine.plugins.FlutterPlugin
    public void onAttachedToEngine(FlutterPlugin.FlutterPluginBinding flutterPluginBinding) {
        this.applicationContext = flutterPluginBinding.getApplicationContext();
        MethodChannel methodChannel = new MethodChannel(flutterPluginBinding.getBinaryMessenger(), CHANNEL_NAME);
        this.channel = methodChannel;
        methodChannel.setMethodCallHandler(this);
    }

    @Override // io.flutter.embedding.engine.plugins.FlutterPlugin
    public void onDetachedFromEngine(FlutterPlugin.FlutterPluginBinding flutterPluginBinding) {
        this.channel.setMethodCallHandler(null);
        this.applicationContext = null;
    }

    private Task<Map<String, Object>> firebaseAppToMap(final FirebaseApp firebaseApp) {
        return Tasks.call(FlutterFirebasePlugin.cachedThreadPool, new Callable() { // from class: io.flutter.plugins.firebase.core.-$$Lambda$FlutterFirebaseCorePlugin$5poRebhJMWOESqwL-6V7pWkSmoI
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return FlutterFirebaseCorePlugin.lambda$firebaseAppToMap$0(firebaseApp);
            }
        });
    }

    static /* synthetic */ Map lambda$firebaseAppToMap$0(FirebaseApp firebaseApp) throws Exception {
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        FirebaseOptions options = firebaseApp.getOptions();
        map2.put(KEY_API_KEY, options.getApiKey());
        map2.put(KEY_APP_ID, options.getApplicationId());
        if (options.getGcmSenderId() != null) {
            map2.put(KEY_MESSAGING_SENDER_ID, options.getGcmSenderId());
        }
        if (options.getProjectId() != null) {
            map2.put(KEY_PROJECT_ID, options.getProjectId());
        }
        if (options.getDatabaseUrl() != null) {
            map2.put(KEY_DATABASE_URL, options.getDatabaseUrl());
        }
        if (options.getStorageBucket() != null) {
            map2.put(KEY_STORAGE_BUCKET, options.getStorageBucket());
        }
        if (options.getGaTrackingId() != null) {
            map2.put(KEY_TRACKING_ID, options.getGaTrackingId());
        }
        map.put("name", firebaseApp.getName());
        map.put(KEY_OPTIONS, map2);
        map.put(KEY_IS_AUTOMATIC_DATA_COLLECTION_ENABLED, Boolean.valueOf(firebaseApp.isDataCollectionDefaultEnabled()));
        map.put(KEY_PLUGIN_CONSTANTS, Tasks.await(FlutterFirebasePluginRegistry.getPluginConstantsForFirebaseApp(firebaseApp)));
        return map;
    }

    private Task<Map<String, Object>> initializeApp(final Map<String, Object> map) {
        return Tasks.call(FlutterFirebasePlugin.cachedThreadPool, new Callable() { // from class: io.flutter.plugins.firebase.core.-$$Lambda$FlutterFirebaseCorePlugin$qb2shJLzVGwFgjnUYjYjq_o3-W0
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.lambda$initializeApp$1$FlutterFirebaseCorePlugin(map);
            }
        });
    }

    public /* synthetic */ Map lambda$initializeApp$1$FlutterFirebaseCorePlugin(Map map) throws Exception {
        Object obj = map.get(KEY_APP_NAME);
        obj.getClass();
        Object obj2 = map.get(KEY_OPTIONS);
        obj2.getClass();
        Map map2 = (Map) obj2;
        FirebaseOptions.Builder builder = new FirebaseOptions.Builder();
        Object obj3 = map2.get(KEY_API_KEY);
        obj3.getClass();
        FirebaseOptions.Builder apiKey = builder.setApiKey((String) obj3);
        Object obj4 = map2.get(KEY_APP_ID);
        obj4.getClass();
        FirebaseOptions firebaseOptionsBuild = apiKey.setApplicationId((String) obj4).setDatabaseUrl((String) map2.get(KEY_DATABASE_URL)).setGcmSenderId((String) map2.get(KEY_MESSAGING_SENDER_ID)).setProjectId((String) map2.get(KEY_PROJECT_ID)).setStorageBucket((String) map2.get(KEY_STORAGE_BUCKET)).setGaTrackingId((String) map2.get(KEY_TRACKING_ID)).build();
        return (Map) Tasks.await(firebaseAppToMap(FirebaseApp.initializeApp(this.applicationContext, firebaseOptionsBuild, (String) obj)));
    }

    private Task<List<Map<String, Object>>> initializeCore() {
        return Tasks.call(FlutterFirebasePlugin.cachedThreadPool, new Callable() { // from class: io.flutter.plugins.firebase.core.-$$Lambda$FlutterFirebaseCorePlugin$UXJZHKnELOzJNekp91xf7BhTHiU
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.lambda$initializeCore$2$FlutterFirebaseCorePlugin();
            }
        });
    }

    public /* synthetic */ List lambda$initializeCore$2$FlutterFirebaseCorePlugin() throws Exception {
        if (!this.coreInitialized) {
            this.coreInitialized = true;
        } else {
            Tasks.await(FlutterFirebasePluginRegistry.didReinitializeFirebaseCore());
        }
        List<FirebaseApp> apps = FirebaseApp.getApps(this.applicationContext);
        ArrayList arrayList = new ArrayList(apps.size());
        Iterator<FirebaseApp> it = apps.iterator();
        while (it.hasNext()) {
            arrayList.add(Tasks.await(firebaseAppToMap(it.next())));
        }
        return arrayList;
    }

    private Task<Void> setAutomaticDataCollectionEnabled(final Map<String, Object> map) {
        return Tasks.call(FlutterFirebasePlugin.cachedThreadPool, new Callable() { // from class: io.flutter.plugins.firebase.core.-$$Lambda$FlutterFirebaseCorePlugin$gYVnzTfgrI8f1GfXHpcPbM5sOfM
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return FlutterFirebaseCorePlugin.lambda$setAutomaticDataCollectionEnabled$3(map);
            }
        });
    }

    static /* synthetic */ Void lambda$setAutomaticDataCollectionEnabled$3(Map map) throws Exception {
        Object obj = map.get(KEY_APP_NAME);
        obj.getClass();
        Object obj2 = map.get(KEY_ENABLED);
        obj2.getClass();
        FirebaseApp.getInstance((String) obj).setDataCollectionDefaultEnabled(((Boolean) obj2).booleanValue());
        return null;
    }

    private Task<Void> setAutomaticResourceManagementEnabled(final Map<String, Object> map) {
        return Tasks.call(FlutterFirebasePlugin.cachedThreadPool, new Callable() { // from class: io.flutter.plugins.firebase.core.-$$Lambda$FlutterFirebaseCorePlugin$qEMNGkrG5-k-qFaCoeUbtkAMV5w
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return FlutterFirebaseCorePlugin.lambda$setAutomaticResourceManagementEnabled$4(map);
            }
        });
    }

    static /* synthetic */ Void lambda$setAutomaticResourceManagementEnabled$4(Map map) throws Exception {
        Object obj = map.get(KEY_APP_NAME);
        obj.getClass();
        Object obj2 = map.get(KEY_ENABLED);
        obj2.getClass();
        FirebaseApp.getInstance((String) obj).setAutomaticResourceManagementEnabled(((Boolean) obj2).booleanValue());
        return null;
    }

    private Task<Void> deleteApp(final Map<String, Object> map) {
        return Tasks.call(FlutterFirebasePlugin.cachedThreadPool, new Callable() { // from class: io.flutter.plugins.firebase.core.-$$Lambda$FlutterFirebaseCorePlugin$bnBgkHnmRbq97TuDdS8vJ2hZZMU
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return FlutterFirebaseCorePlugin.lambda$deleteApp$5(map);
            }
        });
    }

    static /* synthetic */ Void lambda$deleteApp$5(Map map) throws Exception {
        Object obj = map.get(KEY_APP_NAME);
        obj.getClass();
        try {
            FirebaseApp.getInstance((String) obj).delete();
            return null;
        } catch (IllegalStateException unused) {
            return null;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:20:0x0040  */
    @Override // io.flutter.plugin.common.MethodChannel.MethodCallHandler
    public void onMethodCall(MethodCall methodCall, final MethodChannel.Result result) {
        byte b;
        Task taskInitializeApp;
        switch (methodCall.method) {
            case "Firebase#initializeCore":
                b = 1;
                break;
            case "FirebaseApp#setAutomaticDataCollectionEnabled":
                b = 2;
                break;
            case "Firebase#initializeApp":
                b = 0;
                break;
            case "FirebaseApp#delete":
                b = 4;
                break;
            case "FirebaseApp#setAutomaticResourceManagementEnabled":
                b = 3;
                break;
            default:
                b = -1;
                break;
        }
        if (b == 0) {
            taskInitializeApp = initializeApp((Map) methodCall.arguments());
        } else if (b == 1) {
            taskInitializeApp = initializeCore();
        } else if (b == 2) {
            taskInitializeApp = setAutomaticDataCollectionEnabled((Map) methodCall.arguments());
        } else if (b == 3) {
            taskInitializeApp = setAutomaticResourceManagementEnabled((Map) methodCall.arguments());
        } else if (b == 4) {
            taskInitializeApp = deleteApp((Map) methodCall.arguments());
        } else {
            result.notImplemented();
            return;
        }
        taskInitializeApp.addOnCompleteListener(new OnCompleteListener() { // from class: io.flutter.plugins.firebase.core.-$$Lambda$FlutterFirebaseCorePlugin$vvJMCwJxURJlRP2LYeIAYYFXLq0
            @Override // com.google.android.gms.tasks.OnCompleteListener
            public final void onComplete(Task task) {
                FlutterFirebaseCorePlugin.lambda$onMethodCall$6(result, task);
            }
        });
    }

    static /* synthetic */ void lambda$onMethodCall$6(MethodChannel.Result result, Task task) {
        if (task.isSuccessful()) {
            result.success(task.getResult());
        } else {
            Exception exception = task.getException();
            result.error("firebase_core", exception != null ? exception.getMessage() : null, null);
        }
    }
}
