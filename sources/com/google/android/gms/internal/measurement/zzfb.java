package com.google.android.gms.internal.measurement;

import android.util.Log;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzfb extends zzfg<Boolean> {
    zzfb(zzfe zzfeVar, String str, Boolean bool, boolean z) {
        super(zzfeVar, str, bool, true, null);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // com.google.android.gms.internal.measurement.zzfg
    final /* bridge */ /* synthetic */ Boolean zza(Object obj) {
        boolean z;
        if (zzei.zzc.matcher(obj).matches()) {
            z = true;
        } else {
            if (!zzei.zzd.matcher(obj).matches()) {
                String strZzd = super.zzd();
                String str = (String) obj;
                StringBuilder sb = new StringBuilder(String.valueOf(strZzd).length() + 28 + str.length());
                sb.append("Invalid boolean value for ");
                sb.append(strZzd);
                sb.append(": ");
                sb.append(str);
                Log.e("PhenotypeFlag", sb.toString());
                return null;
            }
            z = false;
        }
        return Boolean.valueOf(z);
    }
}
