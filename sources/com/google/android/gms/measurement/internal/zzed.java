package com.google.android.gms.measurement.internal;

import android.os.Bundle;
import android.util.Log;
import com.google.android.gms.common.internal.Preconditions;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicReference;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
public final class zzed extends zzgf {
    protected static final AtomicReference<String[]> zza = new AtomicReference<>();
    protected static final AtomicReference<String[]> zzb = new AtomicReference<>();
    protected static final AtomicReference<String[]> zzc = new AtomicReference<>();

    zzed(zzfl zzflVar) {
        super(zzflVar);
    }

    private static final String zzi(String str, String[] strArr, String[] strArr2, AtomicReference<String[]> atomicReference) {
        String str2;
        Preconditions.checkNotNull(strArr);
        Preconditions.checkNotNull(strArr2);
        Preconditions.checkNotNull(atomicReference);
        Preconditions.checkArgument(strArr.length == strArr2.length);
        for (int i = 0; i < strArr.length; i++) {
            if (zzkk.zzS(str, strArr[i])) {
                synchronized (atomicReference) {
                    String[] strArr3 = atomicReference.get();
                    if (strArr3 == null) {
                        strArr3 = new String[strArr2.length];
                        atomicReference.set(strArr3);
                    }
                    str2 = strArr3[i];
                    if (str2 == null) {
                        str2 = strArr2[i] + "(" + strArr[i] + ")";
                        strArr3[i] = str2;
                    }
                }
                return str2;
            }
        }
        return str;
    }

    @Override // com.google.android.gms.measurement.internal.zzgf
    protected final boolean zza() {
        return false;
    }

    protected final boolean zzb() {
        this.zzx.zzas();
        return this.zzx.zzq() && Log.isLoggable(this.zzx.zzat().zzn(), 3);
    }

    protected final String zzc(String str) {
        if (str == null) {
            return null;
        }
        return !zzb() ? str : zzi(str, zzgi.zzc, zzgi.zza, zza);
    }

    protected final String zzd(String str) {
        if (str == null) {
            return null;
        }
        return !zzb() ? str : zzi(str, zzgj.zzb, zzgj.zza, zzb);
    }

    protected final String zze(String str) {
        if (str == null) {
            return null;
        }
        if (!zzb()) {
            return str;
        }
        if (!str.startsWith("_exp_")) {
            return zzi(str, zzgk.zzb, zzgk.zza, zzc);
        }
        return "experiment_id(" + str + ")";
    }

    protected final String zzf(Bundle bundle) {
        String strZzh;
        if (bundle == null) {
            return null;
        }
        if (!zzb()) {
            return bundle.toString();
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Bundle[{");
        for (String str : bundle.keySet()) {
            if (sb.length() != 8) {
                sb.append(", ");
            }
            sb.append(zzd(str));
            sb.append("=");
            Object obj = bundle.get(str);
            if (obj instanceof Bundle) {
                strZzh = zzh(new Object[]{obj});
            } else if (obj instanceof Object[]) {
                strZzh = zzh((Object[]) obj);
            } else {
                strZzh = obj instanceof ArrayList ? zzh(((ArrayList) obj).toArray()) : String.valueOf(obj);
            }
            sb.append(strZzh);
        }
        sb.append("}]");
        return sb.toString();
    }

    protected final String zzh(Object[] objArr) {
        if (objArr == null) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (Object obj : objArr) {
            String strZzf = obj instanceof Bundle ? zzf((Bundle) obj) : String.valueOf(obj);
            if (strZzf != null) {
                if (sb.length() != 1) {
                    sb.append(", ");
                }
                sb.append(strZzf);
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
