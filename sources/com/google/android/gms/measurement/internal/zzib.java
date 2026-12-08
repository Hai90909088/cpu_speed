package com.google.android.gms.measurement.internal;

import android.app.Activity;
import android.os.Bundle;
import com.google.android.gms.common.internal.Preconditions;
import com.google.android.gms.measurement.api.AppMeasurementSdk;
import com.google.firebase.analytics.FirebaseAnalytics;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
public final class zzib extends zzf {
    protected zzhu zza;
    private volatile zzhu zzb;
    private zzhu zzc;
    private final Map<Activity, zzhu> zzd;
    private Activity zze;
    private volatile boolean zzf;
    private volatile zzhu zzg;
    private zzhu zzh;
    private boolean zzi;
    private final Object zzj;
    private zzhu zzk;
    private String zzl;

    public zzib(zzfl zzflVar) {
        super(zzflVar);
        this.zzj = new Object();
        this.zzd = new ConcurrentHashMap();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:45:0x00bc  */
    /* JADX WARN: Code duplicated, block: B:53:0x00e1  */
    public final void zzB(zzhu zzhuVar, zzhu zzhuVar2, long j, boolean z, Bundle bundle) {
        String str;
        long j2;
        zzg();
        boolean z2 = false;
        if (z && this.zza != null) {
            z2 = true;
        }
        if (z2) {
            zzC(this.zza, true, j);
        }
        if (zzhuVar2 == null || zzhuVar2.zzc != zzhuVar.zzc || !zzkk.zzS(zzhuVar2.zzb, zzhuVar.zzb) || !zzkk.zzS(zzhuVar2.zza, zzhuVar.zza)) {
            Bundle bundle2 = new Bundle();
            if (this.zzx.zzc().zzn(null, zzdw.zzat)) {
                bundle2 = bundle != null ? new Bundle(bundle) : new Bundle();
            }
            Bundle bundle3 = bundle2;
            zzm(zzhuVar, bundle3, true);
            if (zzhuVar2 != null) {
                String str2 = zzhuVar2.zza;
                if (str2 != null) {
                    bundle3.putString("_pn", str2);
                }
                String str3 = zzhuVar2.zzb;
                if (str3 != null) {
                    bundle3.putString("_pc", str3);
                }
                bundle3.putLong("_pi", zzhuVar2.zzc);
            }
            if (z2) {
                zzjo zzjoVar = this.zzx.zzh().zzb;
                long j3 = j - zzjoVar.zzb;
                zzjoVar.zzb = j;
                if (j3 > 0) {
                    this.zzx.zzl().zzac(bundle3, j3);
                }
            }
            if (this.zzx.zzc().zzn(null, zzdw.zzat)) {
                if (!this.zzx.zzc().zzt()) {
                    bundle3.putLong("_mst", 1L);
                }
                if (true != zzhuVar.zze) {
                    str = "auto";
                } else {
                    str = "app";
                }
            } else {
                str = "auto";
            }
            if (this.zzx.zzc().zzn(null, zzdw.zzat)) {
                long jCurrentTimeMillis = this.zzx.zzax().currentTimeMillis();
                if (zzhuVar.zze) {
                    long j4 = zzhuVar.zzf;
                    if (j4 != 0) {
                        j2 = j4;
                    } else {
                        j2 = jCurrentTimeMillis;
                    }
                } else {
                    j2 = jCurrentTimeMillis;
                }
                this.zzx.zzk().zzt(str, "_vs", j2, bundle3);
            } else {
                zzhn zzhnVarZzk = this.zzx.zzk();
                zzfl zzflVar = zzhnVarZzk.zzx;
                zzhnVarZzk.zzg();
                zzhnVarZzk.zzt(str, "_vs", zzhnVarZzk.zzx.zzax().currentTimeMillis(), bundle3);
            }
        }
        this.zza = zzhuVar;
        if (this.zzx.zzc().zzn(null, zzdw.zzat) && zzhuVar.zze) {
            this.zzh = zzhuVar;
        }
        this.zzx.zzy().zzz(zzhuVar);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void zzC(zzhu zzhuVar, boolean z, long j) {
        this.zzx.zzB().zzc(this.zzx.zzax().elapsedRealtime());
        if (!this.zzx.zzh().zzb.zzd(zzhuVar != null && zzhuVar.zzd, z, j) || zzhuVar == null) {
            return;
        }
        zzhuVar.zzd = false;
    }

    private final zzhu zzD(Activity activity) {
        Preconditions.checkNotNull(activity);
        zzhu zzhuVar = this.zzd.get(activity);
        if (zzhuVar == null) {
            zzhu zzhuVar2 = new zzhu(null, zzi(activity.getClass(), "Activity"), this.zzx.zzl().zzd());
            this.zzd.put(activity, zzhuVar2);
            zzhuVar = zzhuVar2;
        }
        return (this.zzx.zzc().zzn(null, zzdw.zzat) && this.zzg != null) ? this.zzg : zzhuVar;
    }

    public static void zzm(zzhu zzhuVar, Bundle bundle, boolean z) {
        if (zzhuVar != null) {
            if (!bundle.containsKey("_sc") || z) {
                String str = zzhuVar.zza;
                if (str != null) {
                    bundle.putString("_sn", str);
                } else {
                    bundle.remove("_sn");
                }
                String str2 = zzhuVar.zzb;
                if (str2 != null) {
                    bundle.putString("_sc", str2);
                } else {
                    bundle.remove("_sc");
                }
                bundle.putLong("_si", zzhuVar.zzc);
                return;
            }
            z = false;
        }
        if (zzhuVar == null && z) {
            bundle.remove("_sn");
            bundle.remove("_sc");
            bundle.remove("_si");
        }
    }

    static /* synthetic */ void zzu(zzib zzibVar, Bundle bundle, zzhu zzhuVar, zzhu zzhuVar2, long j) {
        bundle.remove(FirebaseAnalytics.Param.SCREEN_NAME);
        bundle.remove(FirebaseAnalytics.Param.SCREEN_CLASS);
        zzibVar.zzB(zzhuVar, zzhuVar2, j, true, zzibVar.zzx.zzl().zzF(null, FirebaseAnalytics.Event.SCREEN_VIEW, bundle, null, true));
    }

    static /* synthetic */ zzhu zzz(zzib zzibVar, zzhu zzhuVar) {
        zzibVar.zzh = null;
        return null;
    }

    @Override // com.google.android.gms.measurement.internal.zzf
    protected final boolean zze() {
        return false;
    }

    public final zzhu zzh(boolean z) {
        zzb();
        zzg();
        if (!this.zzx.zzc().zzn(null, zzdw.zzat) || !z) {
            return this.zza;
        }
        zzhu zzhuVar = this.zza;
        return zzhuVar != null ? zzhuVar : this.zzh;
    }

    final String zzi(Class<?> cls, String str) {
        String canonicalName = cls.getCanonicalName();
        if (canonicalName == null) {
            return "Activity";
        }
        String[] strArrSplit = canonicalName.split("\\.");
        int length = strArrSplit.length;
        String str2 = length > 0 ? strArrSplit[length - 1] : "";
        int length2 = str2.length();
        this.zzx.zzc();
        if (length2 <= 100) {
            return str2;
        }
        this.zzx.zzc();
        return str2.substring(0, 100);
    }

    /* JADX WARN: Code restructure failed: missing block: B:18:0x0050, code lost:
    
        if (r2 > 100) goto L19;
     */
    /* JADX WARN: Code restructure failed: missing block: B:27:0x0082, code lost:
    
        if (r4 > 100) goto L28;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public final void zzj(android.os.Bundle r13, long r14) {
        /*
            Method dump skipped, instruction units count: 317
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.google.android.gms.measurement.internal.zzib.zzj(android.os.Bundle, long):void");
    }

    /* JADX WARN: Code restructure failed: missing block: B:27:0x0088, code lost:
    
        if (r1 <= 100) goto L31;
     */
    /* JADX WARN: Code restructure failed: missing block: B:35:0x00b4, code lost:
    
        if (r1 <= 100) goto L39;
     */
    @java.lang.Deprecated
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public final void zzk(android.app.Activity r4, java.lang.String r5, java.lang.String r6) {
        /*
            Method dump skipped, instruction units count: 253
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.google.android.gms.measurement.internal.zzib.zzk(android.app.Activity, java.lang.String, java.lang.String):void");
    }

    public final zzhu zzl() {
        return this.zzb;
    }

    public final void zzn(String str, zzhu zzhuVar) {
        zzg();
        synchronized (this) {
            String str2 = this.zzl;
            if (str2 == null || str2.equals(str) || zzhuVar != null) {
                this.zzl = str;
                this.zzk = zzhuVar;
            }
        }
    }

    public final void zzo(Activity activity, Bundle bundle) {
        Bundle bundle2;
        if (!this.zzx.zzc().zzt() || bundle == null || (bundle2 = bundle.getBundle("com.google.app_measurement.screen_service")) == null) {
            return;
        }
        this.zzd.put(activity, new zzhu(bundle2.getString(AppMeasurementSdk.ConditionalUserProperty.NAME), bundle2.getString("referrer_name"), bundle2.getLong("id")));
    }

    public final void zzq(Activity activity) {
        if (this.zzx.zzc().zzn(null, zzdw.zzat)) {
            synchronized (this.zzj) {
                this.zzi = true;
                if (activity != this.zze) {
                    synchronized (this.zzj) {
                        this.zze = activity;
                        this.zzf = false;
                    }
                    if (this.zzx.zzc().zzn(null, zzdw.zzas) && this.zzx.zzc().zzt()) {
                        this.zzg = null;
                        this.zzx.zzau().zzh(new zzia(this));
                    }
                }
            }
        }
        if (this.zzx.zzc().zzn(null, zzdw.zzas) && !this.zzx.zzc().zzt()) {
            this.zzb = this.zzg;
            this.zzx.zzau().zzh(new zzhx(this));
        } else {
            zzA(activity, zzD(activity), false);
            zzd zzdVarZzB = this.zzx.zzB();
            zzdVarZzB.zzx.zzau().zzh(new zzc(zzdVarZzB, zzdVarZzB.zzx.zzax().elapsedRealtime()));
        }
    }

    public final void zzr(Activity activity) {
        if (this.zzx.zzc().zzn(null, zzdw.zzat)) {
            synchronized (this.zzj) {
                this.zzi = false;
                this.zzf = true;
            }
        }
        long jElapsedRealtime = this.zzx.zzax().elapsedRealtime();
        if (this.zzx.zzc().zzn(null, zzdw.zzas) && !this.zzx.zzc().zzt()) {
            this.zzb = null;
            this.zzx.zzau().zzh(new zzhy(this, jElapsedRealtime));
        } else {
            zzhu zzhuVarZzD = zzD(activity);
            this.zzc = this.zzb;
            this.zzb = null;
            this.zzx.zzau().zzh(new zzhz(this, zzhuVarZzD, jElapsedRealtime));
        }
    }

    public final void zzs(Activity activity, Bundle bundle) {
        zzhu zzhuVar;
        if (!this.zzx.zzc().zzt() || bundle == null || (zzhuVar = this.zzd.get(activity)) == null) {
            return;
        }
        Bundle bundle2 = new Bundle();
        bundle2.putLong("id", zzhuVar.zzc);
        bundle2.putString(AppMeasurementSdk.ConditionalUserProperty.NAME, zzhuVar.zza);
        bundle2.putString("referrer_name", zzhuVar.zzb);
        bundle.putBundle("com.google.app_measurement.screen_service", bundle2);
    }

    public final void zzt(Activity activity) {
        synchronized (this.zzj) {
            if (activity == this.zze) {
                this.zze = null;
            }
        }
        if (this.zzx.zzc().zzt()) {
            this.zzd.remove(activity);
        }
    }

    private final void zzA(Activity activity, zzhu zzhuVar, boolean z) {
        zzhu zzhuVar2;
        zzhu zzhuVar3 = this.zzb == null ? this.zzc : this.zzb;
        if (zzhuVar.zzb == null) {
            zzhuVar2 = new zzhu(zzhuVar.zza, activity != null ? zzi(activity.getClass(), "Activity") : null, zzhuVar.zzc, zzhuVar.zze, zzhuVar.zzf);
        } else {
            zzhuVar2 = zzhuVar;
        }
        this.zzc = this.zzb;
        this.zzb = zzhuVar2;
        this.zzx.zzau().zzh(new zzhw(this, zzhuVar2, zzhuVar3, this.zzx.zzax().elapsedRealtime(), z));
    }
}
