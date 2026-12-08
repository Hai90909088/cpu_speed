package com.google.android.gms.internal.measurement;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.StrictMode;
import androidx.collection.ArrayMap;
import java.util.Iterator;
import java.util.Map;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
public final class zzfh implements zzer {
    private static final Map<String, zzfh> zza = new ArrayMap();
    private final SharedPreferences zzb;
    private final SharedPreferences.OnSharedPreferenceChangeListener zzc;

    static zzfh zza(Context context, String str) {
        zzfh zzfhVar;
        if (zzej.zza()) {
            throw null;
        }
        synchronized (zzfh.class) {
            zzfhVar = zza.get(null);
            if (zzfhVar == null) {
                StrictMode.ThreadPolicy threadPolicyAllowThreadDiskReads = StrictMode.allowThreadDiskReads();
                try {
                    throw null;
                } catch (Throwable th) {
                    StrictMode.setThreadPolicy(threadPolicyAllowThreadDiskReads);
                    throw th;
                }
            }
        }
        return zzfhVar;
    }

    static synchronized void zzb() {
        Iterator<zzfh> it = zza.values().iterator();
        if (it.hasNext()) {
            zzfh next = it.next();
            SharedPreferences sharedPreferences = next.zzb;
            SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener = next.zzc;
            throw null;
        }
        zza.clear();
    }

    @Override // com.google.android.gms.internal.measurement.zzer
    public final Object zze(String str) {
        throw null;
    }
}
