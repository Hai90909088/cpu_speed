package com.google.android.gms.measurement.internal;

import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzhl implements Runnable {
    final /* synthetic */ boolean zza;
    final /* synthetic */ Uri zzb;
    final /* synthetic */ String zzc;
    final /* synthetic */ String zzd;
    final /* synthetic */ zzhm zze;

    zzhl(zzhm zzhmVar, boolean z, Uri uri, String str, String str2) {
        this.zze = zzhmVar;
        this.zza = z;
        this.zzb = uri;
        this.zzc = str;
        this.zzd = str2;
    }

    /* JADX WARN: Code duplicated, block: B:12:0x005c  */
    @Override // java.lang.Runnable
    public final void run() {
        Bundle bundleZzi;
        Bundle bundleZzi2;
        zzhm zzhmVar = this.zze;
        boolean z = this.zza;
        Uri uri = this.zzb;
        String str = this.zzc;
        String str2 = this.zzd;
        zzhmVar.zza.zzg();
        try {
            if (zzhmVar.zza.zzx.zzc().zzn(null, zzdw.zzac) || zzhmVar.zza.zzx.zzc().zzn(null, zzdw.zzae) || zzhmVar.zza.zzx.zzc().zzn(null, zzdw.zzad)) {
                zzkk zzkkVarZzl = zzhmVar.zza.zzx.zzl();
                if (TextUtils.isEmpty(str2)) {
                    bundleZzi = null;
                } else if (str2.contains("gclid") || str2.contains("utm_campaign") || str2.contains("utm_source") || str2.contains("utm_medium")) {
                    String strValueOf = String.valueOf(str2);
                    bundleZzi = zzkkVarZzl.zzi(Uri.parse(strValueOf.length() != 0 ? "https://google.com/search?".concat(strValueOf) : new String("https://google.com/search?")));
                    if (bundleZzi != null) {
                        bundleZzi.putString("_cis", "referrer");
                    }
                } else {
                    zzkkVarZzl.zzx.zzat().zzj().zza("Activity created with data 'referrer' without required params");
                    bundleZzi = null;
                }
            } else {
                bundleZzi = null;
            }
            if (z) {
                bundleZzi2 = zzhmVar.zza.zzx.zzl().zzi(uri);
                if (bundleZzi2 != null) {
                    bundleZzi2.putString("_cis", "intent");
                    if (zzhmVar.zza.zzx.zzc().zzn(null, zzdw.zzac) && !bundleZzi2.containsKey("gclid") && bundleZzi != null && bundleZzi.containsKey("gclid")) {
                        bundleZzi2.putString("_cer", String.format("gclid=%s", bundleZzi.getString("gclid")));
                    }
                    zzhmVar.zza.zzs(str, "_cmp", bundleZzi2);
                    zzhmVar.zza.zzb.zzb(str, bundleZzi2);
                }
            } else {
                bundleZzi2 = null;
            }
            if (zzhmVar.zza.zzx.zzc().zzn(null, zzdw.zzae) && !zzhmVar.zza.zzx.zzc().zzn(null, zzdw.zzad) && bundleZzi != null && bundleZzi.containsKey("gclid") && (bundleZzi2 == null || !bundleZzi2.containsKey("gclid"))) {
                zzhmVar.zza.zzy("auto", "_lgclid", bundleZzi.getString("gclid"), true);
            }
            if (TextUtils.isEmpty(str2)) {
                return;
            }
            zzhmVar.zza.zzx.zzat().zzj().zzb("Activity created with referrer", str2);
            if (zzhmVar.zza.zzx.zzc().zzn(null, zzdw.zzad)) {
                if (bundleZzi != null) {
                    zzhmVar.zza.zzs(str, "_cmp", bundleZzi);
                    zzhmVar.zza.zzb.zzb(str, bundleZzi);
                } else {
                    zzhmVar.zza.zzx.zzat().zzj().zzb("Referrer does not contain valid parameters", str2);
                }
                zzhmVar.zza.zzy("auto", "_ldl", null, true);
                return;
            }
            if (!str2.contains("gclid") || (!str2.contains("utm_campaign") && !str2.contains("utm_source") && !str2.contains("utm_medium") && !str2.contains("utm_term") && !str2.contains("utm_content"))) {
                zzhmVar.zza.zzx.zzat().zzj().zza("Activity created with data 'referrer' without required params");
            } else {
                if (TextUtils.isEmpty(str2)) {
                    return;
                }
                zzhmVar.zza.zzy("auto", "_ldl", str2, true);
            }
        } catch (Exception e) {
            zzhmVar.zza.zzx.zzat().zzb().zzb("Throwable caught in handleReferrerForOnActivityCreated", e);
        }
    }
}
