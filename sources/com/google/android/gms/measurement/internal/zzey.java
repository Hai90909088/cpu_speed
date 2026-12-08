package com.google.android.gms.measurement.internal;

import android.content.ServiceConnection;
import android.net.Uri;
import android.os.Bundle;
import com.google.android.gms.common.stats.ConnectionTracker;
import com.google.android.gms.internal.measurement.zzlr;
import com.google.firebase.analytics.FirebaseAnalytics;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzey implements Runnable {
    final /* synthetic */ com.google.android.gms.internal.measurement.zzf zza;
    final /* synthetic */ ServiceConnection zzb;
    final /* synthetic */ zzez zzc;

    zzey(zzez zzezVar, com.google.android.gms.internal.measurement.zzf zzfVar, ServiceConnection serviceConnection) {
        this.zzc = zzezVar;
        this.zza = zzfVar;
        this.zzb = serviceConnection;
    }

    /* JADX WARN: Code duplicated, block: B:40:0x0115  */
    /* JADX WARN: Code duplicated, block: B:41:0x0125  */
    /* JADX WARN: Code duplicated, block: B:45:0x013e  */
    @Override // java.lang.Runnable
    public final void run() {
        Bundle bundleZzd;
        zzez zzezVar = this.zzc;
        zzfa zzfaVar = zzezVar.zza;
        String str = zzezVar.zzb;
        com.google.android.gms.internal.measurement.zzf zzfVar = this.zza;
        ServiceConnection serviceConnection = this.zzb;
        zzfaVar.zza.zzau().zzg();
        Bundle bundle = new Bundle();
        bundle.putString("package_name", str);
        try {
            bundleZzd = zzfVar.zzd(bundle);
            if (bundleZzd == null) {
                zzfaVar.zza.zzat().zzb().zza("Install Referrer Service returned a null response");
                bundleZzd = null;
            }
        } catch (Exception e) {
            zzfaVar.zza.zzat().zzb().zzb("Exception occurred while retrieving the Install Referrer", e.getMessage());
        }
        zzfaVar.zza.zzau().zzg();
        if (bundleZzd != null) {
            long j = bundleZzd.getLong("install_begin_timestamp_seconds", 0L) * 1000;
            if (j == 0) {
                zzfaVar.zza.zzat().zze().zza("Service response is missing Install Referrer install timestamp");
            } else {
                String string = bundleZzd.getString("install_referrer");
                if (string == null || string.isEmpty()) {
                    zzfaVar.zza.zzat().zzb().zza("No referrer defined in Install Referrer response");
                } else {
                    zzfaVar.zza.zzat().zzk().zzb("InstallReferrer API result", string);
                    Bundle bundleZzi = zzfaVar.zza.zzl().zzi(Uri.parse(string.length() != 0 ? "?".concat(string) : new String("?")));
                    if (bundleZzi == null) {
                        zzfaVar.zza.zzat().zzb().zza("No campaign params defined in Install Referrer result");
                    } else {
                        String string2 = bundleZzi.getString(FirebaseAnalytics.Param.MEDIUM);
                        if (string2 != null && !"(not set)".equalsIgnoreCase(string2) && !"organic".equalsIgnoreCase(string2)) {
                            long j2 = bundleZzd.getLong("referrer_click_timestamp_seconds", 0L) * 1000;
                            if (j2 == 0) {
                                zzfaVar.zza.zzat().zzb().zza("Install Referrer is missing click timestamp for ad campaign");
                            } else {
                                bundleZzi.putLong("click_timestamp", j2);
                                if (j == zzfaVar.zza.zzd().zzi.zza()) {
                                    zzfaVar.zza.zzat().zzk().zza("Install Referrer campaign has already been logged");
                                } else {
                                    zzlr.zzb();
                                    if (zzfaVar.zza.zzc().zzn(null, zzdw.zzar)) {
                                        zzfaVar.zza.zzd().zzi.zzb(j);
                                        zzfaVar.zza.zzat().zzk().zzb("Logging Install Referrer campaign from sdk with ", "referrer API");
                                        bundleZzi.putString("_cis", "referrer API");
                                        zzfaVar.zza.zzk().zzs("auto", "_cmp", bundleZzi);
                                    } else {
                                        zzfaVar.zza.zzd().zzi.zzb(j);
                                        zzfaVar.zza.zzat().zzk().zzb("Logging Install Referrer campaign from sdk with ", "referrer API");
                                        bundleZzi.putString("_cis", "referrer API");
                                        zzfaVar.zza.zzk().zzs("auto", "_cmp", bundleZzi);
                                    }
                                }
                            }
                        } else if (j == zzfaVar.zza.zzd().zzi.zza()) {
                            zzfaVar.zza.zzat().zzk().zza("Install Referrer campaign has already been logged");
                        } else {
                            zzlr.zzb();
                            if (zzfaVar.zza.zzc().zzn(null, zzdw.zzar) || zzfaVar.zza.zzF()) {
                                zzfaVar.zza.zzd().zzi.zzb(j);
                                zzfaVar.zza.zzat().zzk().zzb("Logging Install Referrer campaign from sdk with ", "referrer API");
                                bundleZzi.putString("_cis", "referrer API");
                                zzfaVar.zza.zzk().zzs("auto", "_cmp", bundleZzi);
                            }
                        }
                    }
                }
            }
        }
        ConnectionTracker.getInstance().unbindService(zzfaVar.zza.zzaw(), serviceConnection);
    }
}
