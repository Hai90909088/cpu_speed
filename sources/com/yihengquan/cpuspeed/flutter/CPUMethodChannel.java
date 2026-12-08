package com.yihengquan.cpuspeed.flutter;

import android.content.Context;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import com.google.android.gms.measurement.api.AppMeasurementSdk;
import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.Regex;

/* JADX INFO: compiled from: CPUMethodChannel.kt */
/* JADX INFO: loaded from: classes.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\u0018\u0002\n\u0002\b\u000f\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u0000 62\u00020\u0001:\u00016B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u0002\u001a\u00020\u0003H\u0002J\u0010\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u0007H\u0002JD\u0010\u001d\u001a\u00020\u00192\u0006\u0010\u0002\u001a\u00020\u000322\u0010\u001e\u001a.\u0012$\u0012\"\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020!\u0018\u00010 j\u0010\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020!\u0018\u0001`\"\u0012\u0004\u0012\u00020\u00190\u001fH\u0002J\u0012\u0010#\u001a\u0004\u0018\u00010\u00072\u0006\u0010$\u001a\u00020\u0007H\u0002J\u0018\u0010%\u001a\u00020\u00072\u0006\u0010&\u001a\u00020\u00132\u0006\u0010'\u001a\u00020\u001bH\u0002J \u0010(\u001a\u00020\u00072\u0006\u0010)\u001a\u00020\u00132\u0006\u0010&\u001a\u00020\u00132\u0006\u0010'\u001a\u00020\u001bH\u0002J9\u0010*\u001a\u00020\u00192\u0006\u0010\u0002\u001a\u00020\u00032\f\u0010+\u001a\b\u0012\u0004\u0012\u00020\u00070\u00062\b\b\u0002\u0010,\u001a\u00020\u001b2\n\b\u0002\u0010-\u001a\u0004\u0018\u00010\u0007H\u0002¢\u0006\u0002\u0010.J\u0010\u0010/\u001a\u00020\u00192\u0006\u0010\u0002\u001a\u00020\u0003H\u0002J\u0018\u00100\u001a\u00020\u00192\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u00101\u001a\u000202H\u0002J \u00100\u001a\u00020\u00192\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u00103\u001a\u00020\u00132\u0006\u00104\u001a\u00020\u0013H\u0002J\u0010\u00105\u001a\u00020\u00192\u0006\u0010\u0002\u001a\u00020\u0003H\u0002R\u0016\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\bR\u001b\u0010\t\u001a\u00020\n8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\r\u0010\u000e\u001a\u0004\b\u000b\u0010\fR\u0014\u0010\u000f\u001a\u00020\u0007X\u0096D¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\bR\u0016\u0010\u0015\u001a\n \u0017*\u0004\u0018\u00010\u00160\u0016X\u0082\u0004¢\u0006\u0002\n\u0000¨\u00067"}, d2 = {"Lcom/yihengquan/cpuspeed/flutter/CPUMethodChannel;", "Lcom/yihengquan/cpuspeed/flutter/BaseMethodChannel;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "binaries", "", "", "[Ljava/lang/String;", "channel", "Lio/flutter/plugin/common/MethodChannel;", "getChannel", "()Lio/flutter/plugin/common/MethodChannel;", "channel$delegate", "Lkotlin/Lazy;", AppMeasurementSdk.ConditionalUserProperty.NAME, "getName", "()Ljava/lang/String;", "numberOfCores", "", "places", "runtime", "Ljava/lang/Runtime;", "kotlin.jvm.PlatformType", "checkIfRooted", "", "findBinary", "", "binaryName", "getCPUInfo", "callback", "Lkotlin/Function1;", "Ljava/util/HashMap;", "", "Lkotlin/collections/HashMap;", "getOutputFromShell", "command", "getPerformanceParameterCommand", "speed", "max", "getScalingCommand", "core", "runWithSU", "commands", "showSuccessMessage", "errorMessage", "(Landroid/content/Context;[Ljava/lang/String;ZLjava/lang/String;)V", "setCPUFolderPermission", "setCPUSpeed", NotificationCompat.CATEGORY_CALL, "Lio/flutter/plugin/common/MethodCall;", "maxSpeed", "minSpeed", "setup", "Companion", "app_productionRelease"}, k = 1, mv = {1, 4, 2})
public final class CPUMethodChannel extends BaseMethodChannel {
    private static final String maxPath = "/sys/module/msm_performance/parameters/cpu_max_freq";
    private static final String minPath = "/sys/module/msm_performance/parameters/cpu_min_freq";
    private final String[] binaries;

    /* JADX INFO: renamed from: channel$delegate, reason: from kotlin metadata */
    private final Lazy channel;
    private final String name;
    private final int numberOfCores;
    private final String[] places;
    private final Runtime runtime;

    private final MethodChannel getChannel() {
        return (MethodChannel) this.channel.getValue();
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public CPUMethodChannel(final Context context) {
        super(context);
        Intrinsics.checkNotNullParameter(context, "context");
        this.name = "cpu";
        this.channel = LazyKt.lazy(new CPUMethodChannel$channel$2(this));
        this.places = new String[]{"/sbin/", "/system/bin/", "/system/xbin/", "/data/local/xbin/", "/data/local/bin/", "/system/sd/xbin/", "/system/bin/failsafe/", "/data/local/"};
        this.binaries = new String[]{"su", "busybox"};
        Runtime runtime = Runtime.getRuntime();
        this.runtime = runtime;
        this.numberOfCores = runtime.availableProcessors();
        getChannel().setMethodCallHandler(new MethodChannel.MethodCallHandler() { // from class: com.yihengquan.cpuspeed.flutter.CPUMethodChannel.1
            @Override // io.flutter.plugin.common.MethodChannel.MethodCallHandler
            public final void onMethodCall(MethodCall call, final MethodChannel.Result result) {
                Intrinsics.checkNotNullParameter(call, "call");
                Intrinsics.checkNotNullParameter(result, "result");
                String str = call.method;
                if (str != null) {
                    int iHashCode = str.hashCode();
                    if (iHashCode != 3237038) {
                        if (iHashCode == 109329021) {
                            if (str.equals("setup")) {
                                CPUMethodChannel.this.setup(context);
                                return;
                            }
                        } else if (iHashCode == 1404354821 && str.equals("setSpeed")) {
                            CPUMethodChannel.this.setCPUSpeed(context, call);
                            return;
                        }
                    } else if (str.equals("info")) {
                        CPUMethodChannel.this.getCPUInfo(context, new Function1<HashMap<String, Object>, Unit>() { // from class: com.yihengquan.cpuspeed.flutter.CPUMethodChannel.1.1
                            {
                                super(1);
                            }

                            @Override // kotlin.jvm.functions.Function1
                            public /* bridge */ /* synthetic */ Unit invoke(HashMap<String, Object> map) {
                                invoke2(map);
                                return Unit.INSTANCE;
                            }

                            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                            public final void invoke2(HashMap<String, Object> map) {
                                result.success(map);
                            }
                        });
                        return;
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
    public final void setup(Context context) {
        checkIfRooted(context);
        setCPUFolderPermission(context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void getCPUInfo(Context context, Function1<? super HashMap<String, Object>, Unit> callback) {
        String outputFromShell = getOutputFromShell("su -c cat /sys/devices/system/cpu/cpu*/cpufreq/*m*_freq");
        if (outputFromShell != null) {
            String str = outputFromShell;
            if (!(str.length() > 0)) {
                Toast.makeText(context, "Please contact the developer for more info", 1).show();
                return;
            }
            Object[] array = new Regex("\n").split(str, 0).toArray(new String[0]);
            if (array != null) {
                String[] strArr = (String[]) array;
                HashMap map = new HashMap();
                HashMap map2 = new HashMap();
                int i = this.numberOfCores;
                int i2 = 0;
                int i3 = 0;
                int i4 = 0;
                for (int i5 = 0; i5 < i; i5++) {
                    int i6 = i5 * 4;
                    String str2 = strArr[i6];
                    int i7 = Integer.parseInt(str2);
                    int i8 = Integer.parseInt(strArr[i6 + 2]);
                    int i9 = Integer.parseInt(strArr[i6 + 3]);
                    if (i7 > i2) {
                        i2 = i7;
                    }
                    if (i8 > i3) {
                        i3 = i8;
                    }
                    if (i9 > i4) {
                        i4 = i9;
                    }
                    Integer num = (Integer) map2.get(str2);
                    if (num == null) {
                        num = 0;
                    }
                    map2.put(str2, Integer.valueOf(num.intValue() + 1));
                }
                int i10 = Integer.parseInt(strArr[1]);
                StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
                String str3 = String.format("%d MHz - %d MHz", Arrays.copyOf(new Object[]{Integer.valueOf(i10), Integer.valueOf(i2)}, 2));
                Intrinsics.checkNotNullExpressionValue(str3, "java.lang.String.format(format, *args)");
                Toast.makeText(context, str3, 0).show();
                String string = "";
                for (String key : map2.keySet()) {
                    Integer num2 = (Integer) map2.get(key);
                    Intrinsics.checkNotNullExpressionValue(key, "key");
                    float f = Float.parseFloat(key) / 1000000;
                    StringBuilder sb = new StringBuilder();
                    sb.append(string);
                    StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
                    String str4 = String.format("%d x %.2f GHz\n", Arrays.copyOf(new Object[]{num2, Float.valueOf(f)}, 2));
                    Intrinsics.checkNotNullExpressionValue(str4, "java.lang.String.format(format, *args)");
                    sb.append(str4);
                    string = sb.toString();
                }
                System.out.println((Object) string);
                HashMap map3 = map;
                map3.put("info", string);
                map3.put("cpu", map2);
                map3.put("max", Integer.valueOf(i2));
                map3.put("min", Integer.valueOf(i10));
                map3.put("max_curr", Integer.valueOf(i3));
                map3.put("min_curr", Integer.valueOf(i4));
                callback.invoke(map);
                return;
            }
            throw new NullPointerException("null cannot be cast to non-null type kotlin.Array<T>");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void setCPUSpeed(Context context, MethodCall call) {
        Object objArgument = call.argument("max");
        Intrinsics.checkNotNull(objArgument);
        Intrinsics.checkNotNullExpressionValue(objArgument, "call.argument<Int>(\"max\")!!");
        int iIntValue = ((Number) objArgument).intValue();
        Object objArgument2 = call.argument("min");
        Intrinsics.checkNotNull(objArgument2);
        Intrinsics.checkNotNullExpressionValue(objArgument2, "call.argument<Int>(\"min\")!!");
        setCPUSpeed(context, iIntValue, ((Number) objArgument2).intValue());
    }

    private final void setCPUSpeed(Context context, int maxSpeed, int minSpeed) {
        ArrayList arrayList = new ArrayList();
        int i = this.numberOfCores;
        for (int i2 = 0; i2 < i; i2++) {
            arrayList.add(getScalingCommand(i2, maxSpeed, true));
            arrayList.add(getScalingCommand(i2, minSpeed, false));
        }
        arrayList.add(getPerformanceParameterCommand(maxSpeed, true));
        arrayList.add(getPerformanceParameterCommand(minSpeed, false));
        Object[] array = arrayList.toArray(new String[0]);
        if (array != null) {
            runWithSU$default(this, context, (String[]) array, true, null, 8, null);
            return;
        }
        throw new NullPointerException("null cannot be cast to non-null type kotlin.Array<T>");
    }

    private final String getScalingCommand(int core, int speed, boolean max) {
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        Object[] objArr = new Object[2];
        objArr[0] = Integer.valueOf(core);
        objArr[1] = max ? "max" : "min";
        String str = String.format("/sys/devices/system/cpu/cpu%d/cpufreq/scaling_%s_freq", Arrays.copyOf(objArr, 2));
        Intrinsics.checkNotNullExpressionValue(str, "java.lang.String.format(format, *args)");
        return ArraysKt.joinToString$default(new String[]{"chmod 644 " + str, "echo \"" + speed + "\" > " + str, "chmod 444 " + str, ""}, "\n", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) null, 62, (Object) null);
    }

    private final String getPerformanceParameterCommand(int speed, boolean max) {
        String str = max ? maxPath : minPath;
        int i = this.numberOfCores;
        String string = "";
        for (int i2 = 0; i2 < i; i2++) {
            StringBuilder sb = new StringBuilder();
            sb.append(string);
            sb.append(ArraysKt.joinToString$default(new String[]{"chmod 644 " + str, "echo '" + i2 + ':' + speed + "' > " + str, "chmod 444 " + str, ""}, "\n", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) null, 62, (Object) null));
            string = sb.toString();
        }
        return string;
    }

    private final void checkIfRooted(Context context) {
        for (String str : this.binaries) {
            if (findBinary(str)) {
                return;
            }
        }
        Toast.makeText(context, "Device might not be rooted", 1).show();
    }

    private final void setCPUFolderPermission(Context context) {
        runWithSU(context, new String[]{"\"chmod 755 /sys/devices/system/cpu/cpu*\""}, false, "Failed to update folders' permission");
    }

    static /* synthetic */ void runWithSU$default(CPUMethodChannel cPUMethodChannel, Context context, String[] strArr, boolean z, String str, int i, Object obj) {
        if ((i & 4) != 0) {
            z = false;
        }
        if ((i & 8) != 0) {
            str = (String) null;
        }
        cPUMethodChannel.runWithSU(context, strArr, z, str);
    }

    private final void runWithSU(Context context, String[] commands, boolean showSuccessMessage, String errorMessage) {
        try {
            Process su = this.runtime.exec("su");
            Intrinsics.checkNotNullExpressionValue(su, "su");
            DataOutputStream dataOutputStream = new DataOutputStream(su.getOutputStream());
            for (String str : commands) {
                dataOutputStream.writeBytes(str);
                dataOutputStream.flush();
            }
            dataOutputStream.close();
            if (showSuccessMessage) {
                Toast.makeText(context, "Success", 0).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (errorMessage == null) {
                errorMessage = e.getLocalizedMessage();
            }
            Toast.makeText(context, errorMessage, 0).show();
        }
    }

    private final String getOutputFromShell(String command) {
        try {
            Process p = this.runtime.exec(command);
            Intrinsics.checkNotNullExpressionValue(p, "p");
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            char[] cArr = new char[4096];
            StringBuffer stringBuffer = new StringBuffer();
            while (true) {
                int i = bufferedReader.read(cArr);
                if (i > 0) {
                    stringBuffer.append(cArr, 0, i);
                } else {
                    bufferedReader.close();
                    p.waitFor();
                    return stringBuffer.toString();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private final boolean findBinary(String binaryName) {
        for (String str : this.places) {
            if (new File(str + binaryName).exists()) {
                return true;
            }
        }
        return false;
    }
}
