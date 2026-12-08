package com.google.android.gms.measurement.internal;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.TextUtils;
import com.google.android.gms.common.internal.Preconditions;
import com.google.android.gms.common.util.ProcessUtils;
import com.google.android.gms.common.wrappers.Wrappers;
import com.google.android.gms.internal.measurement.zzmp;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;
import org.checkerframework.checker.nullness.qual.EnsuresNonNull;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
public final class zzae extends zzge {
    private Boolean zza;
    private zzad zzb;
    private Boolean zzc;

    zzae(zzfl zzflVar) {
        super(zzflVar);
        this.zzb = zzac.zza;
    }

    public static final long zzA() {
        return zzdw.zzC.zzb(null).longValue();
    }

    private final String zzB(String str, String str2) {
        try {
            String str3 = (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class).invoke(null, str, "");
            Preconditions.checkNotNull(str3);
            return str3;
        } catch (ClassNotFoundException e) {
            this.zzx.zzat().zzb().zzb("Could not find SystemProperties class", e);
            return "";
        } catch (IllegalAccessException e2) {
            this.zzx.zzat().zzb().zzb("Could not access SystemProperties.get()", e2);
            return "";
        } catch (NoSuchMethodException e3) {
            this.zzx.zzat().zzb().zzb("Could not find SystemProperties.get() method", e3);
            return "";
        } catch (InvocationTargetException e4) {
            this.zzx.zzat().zzb().zzb("SystemProperties.get() threw an exception", e4);
            return "";
        }
    }

    public static final long zzz() {
        return zzdw.zzc.zzb(null).longValue();
    }

    final void zza(zzad zzadVar) {
        this.zzb = zzadVar;
    }

    final String zzb() {
        this.zzx.zzas();
        return "FA";
    }

    public final int zzc() {
        zzkk zzkkVarZzl = this.zzx.zzl();
        Boolean boolZzC = zzkkVarZzl.zzx.zzy().zzC();
        if (zzkkVarZzl.zzZ() < 201500) {
            return (boolZzC == null || boolZzC.booleanValue()) ? 25 : 100;
        }
        return 100;
    }

    public final int zzd(String str) {
        return zzl(str, zzdw.zzH, 25, 100);
    }

    final int zze(String str) {
        return zzl(str, zzdw.zzG, 500, 2000);
    }

    public final long zzf() {
        this.zzx.zzas();
        return 39000L;
    }

    @EnsuresNonNull({"this.isMainProcess"})
    public final boolean zzh() {
        if (this.zzc == null) {
            synchronized (this) {
                if (this.zzc == null) {
                    ApplicationInfo applicationInfo = this.zzx.zzaw().getApplicationInfo();
                    String myProcessName = ProcessUtils.getMyProcessName();
                    if (applicationInfo != null) {
                        String str = applicationInfo.processName;
                        boolean z = false;
                        if (str != null && str.equals(myProcessName)) {
                            z = true;
                        }
                        this.zzc = Boolean.valueOf(z);
                    }
                    if (this.zzc == null) {
                        this.zzc = Boolean.TRUE;
                        this.zzx.zzat().zzb().zza("My process not in the list of running processes");
                    }
                }
            }
        }
        return this.zzc.booleanValue();
    }

    public final String zzi(String str, zzdv<String> zzdvVar) {
        return str == null ? zzdvVar.zzb(null) : zzdvVar.zzb(this.zzb.zza(str, zzdvVar.zza()));
    }

    public final long zzj(String str, zzdv<Long> zzdvVar) {
        if (str == null) {
            return zzdvVar.zzb(null).longValue();
        }
        String strZza = this.zzb.zza(str, zzdvVar.zza());
        if (TextUtils.isEmpty(strZza)) {
            return zzdvVar.zzb(null).longValue();
        }
        try {
            return zzdvVar.zzb(Long.valueOf(Long.parseLong(strZza))).longValue();
        } catch (NumberFormatException unused) {
            return zzdvVar.zzb(null).longValue();
        }
    }

    public final int zzk(String str, zzdv<Integer> zzdvVar) {
        if (str == null) {
            return zzdvVar.zzb(null).intValue();
        }
        String strZza = this.zzb.zza(str, zzdvVar.zza());
        if (TextUtils.isEmpty(strZza)) {
            return zzdvVar.zzb(null).intValue();
        }
        try {
            return zzdvVar.zzb(Integer.valueOf(Integer.parseInt(strZza))).intValue();
        } catch (NumberFormatException unused) {
            return zzdvVar.zzb(null).intValue();
        }
    }

    public final int zzl(String str, zzdv<Integer> zzdvVar, int i, int i2) {
        return Math.max(Math.min(zzk(str, zzdvVar), i2), i);
    }

    public final double zzm(String str, zzdv<Double> zzdvVar) {
        if (str == null) {
            return zzdvVar.zzb(null).doubleValue();
        }
        String strZza = this.zzb.zza(str, zzdvVar.zza());
        if (TextUtils.isEmpty(strZza)) {
            return zzdvVar.zzb(null).doubleValue();
        }
        try {
            return zzdvVar.zzb(Double.valueOf(Double.parseDouble(strZza))).doubleValue();
        } catch (NumberFormatException unused) {
            return zzdvVar.zzb(null).doubleValue();
        }
    }

    public final boolean zzn(String str, zzdv<Boolean> zzdvVar) {
        if (str == null) {
            return zzdvVar.zzb(null).booleanValue();
        }
        String strZza = this.zzb.zza(str, zzdvVar.zza());
        return TextUtils.isEmpty(strZza) ? zzdvVar.zzb(null).booleanValue() : zzdvVar.zzb(Boolean.valueOf(Boolean.parseBoolean(strZza))).booleanValue();
    }

    final Bundle zzo() {
        try {
            if (this.zzx.zzaw().getPackageManager() == null) {
                this.zzx.zzat().zzb().zza("Failed to load metadata: PackageManager is null");
                return null;
            }
            ApplicationInfo applicationInfo = Wrappers.packageManager(this.zzx.zzaw()).getApplicationInfo(this.zzx.zzaw().getPackageName(), 128);
            if (applicationInfo != null) {
                return applicationInfo.metaData;
            }
            this.zzx.zzat().zzb().zza("Failed to load metadata: ApplicationInfo is null");
            return null;
        } catch (PackageManager.NameNotFoundException e) {
            this.zzx.zzat().zzb().zzb("Failed to load metadata: Package name not found", e);
            return null;
        }
    }

    final Boolean zzp(String str) {
        Preconditions.checkNotEmpty(str);
        Bundle bundleZzo = zzo();
        if (bundleZzo == null) {
            this.zzx.zzat().zzb().zza("Failed to load metadata: Metadata bundle is null");
            return null;
        }
        if (bundleZzo.containsKey(str)) {
            return Boolean.valueOf(bundleZzo.getBoolean(str));
        }
        return null;
    }

    /* JADX WARN: Code duplicated, block: B:13:0x0042 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:14:0x0043 A[Catch: NotFoundException -> 0x0048, TRY_LEAVE, TryCatch #0 {NotFoundException -> 0x0048, blocks: (B:11:0x002e, B:14:0x0043), top: B:19:0x002e }] */
    /* JADX WARN: Code duplicated, block: B:19:0x002e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    final List<String> zzq(String str) {
        Integer numValueOf;
        String[] stringArray;
        Preconditions.checkNotEmpty("analytics.safelisted_events");
        Bundle bundleZzo = zzo();
        if (bundleZzo != null) {
            if (bundleZzo.containsKey("analytics.safelisted_events")) {
                numValueOf = Integer.valueOf(bundleZzo.getInt("analytics.safelisted_events"));
            }
            if (numValueOf != null) {
                try {
                    stringArray = this.zzx.zzaw().getResources().getStringArray(numValueOf.intValue());
                    if (stringArray == null) {
                        return null;
                    }
                    return Arrays.asList(stringArray);
                } catch (Resources.NotFoundException e) {
                    this.zzx.zzat().zzb().zzb("Failed to load string array from metadata: resource not found", e);
                }
            }
            return null;
        }
        this.zzx.zzat().zzb().zza("Failed to load metadata: Metadata bundle is null");
        numValueOf = null;
        if (numValueOf != null) {
            stringArray = this.zzx.zzaw().getResources().getStringArray(numValueOf.intValue());
            if (stringArray == null) {
                return null;
            }
            return Arrays.asList(stringArray);
        }
        return null;
    }

    public final boolean zzr() {
        this.zzx.zzas();
        Boolean boolZzp = zzp("firebase_analytics_collection_deactivated");
        return boolZzp != null && boolZzp.booleanValue();
    }

    public final boolean zzs() {
        Boolean boolZzp = zzp("google_analytics_adid_collection_enabled");
        return boolZzp == null || boolZzp.booleanValue();
    }

    public final boolean zzt() {
        Boolean boolZzp;
        zzmp.zzb();
        return !zzn(null, zzdw.zzas) || (boolZzp = zzp("google_analytics_automatic_screen_reporting_enabled")) == null || boolZzp.booleanValue();
    }

    public final String zzu() {
        return zzB("debug.firebase.analytics.app", "");
    }

    public final String zzv() {
        return zzB("debug.deferred.deeplink", "");
    }

    public final boolean zzw(String str) {
        return "1".equals(this.zzb.zza(str, "gaia_collection_enabled"));
    }

    public final boolean zzx(String str) {
        return "1".equals(this.zzb.zza(str, "measurement.event_sampling_enabled"));
    }

    final boolean zzy() {
        if (this.zza == null) {
            Boolean boolZzp = zzp("app_measurement_lite");
            this.zza = boolZzp;
            if (boolZzp == null) {
                this.zza = false;
            }
        }
        return this.zza.booleanValue() || !this.zzx.zzu();
    }
}
