package com.google.android.gms.internal.measurement;

import java.util.List;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
public final class zzdq extends zzhs<zzdq, zzdp> implements zziy {
    private static final zzdq zzh;
    private zzhy zza = zzbC();
    private zzhy zze = zzbC();
    private zzhz<zzcz> zzf = zzbE();
    private zzhz<zzds> zzg = zzbE();

    static {
        zzdq zzdqVar = new zzdq();
        zzh = zzdqVar;
        zzhs.zzby(zzdq.class, zzdqVar);
    }

    private zzdq() {
    }

    public static zzdp zzk() {
        return zzh.zzbt();
    }

    public static zzdq zzm() {
        return zzh;
    }

    static /* synthetic */ void zzo(zzdq zzdqVar, Iterable iterable) {
        zzhy zzhyVar = zzdqVar.zza;
        if (!zzhyVar.zza()) {
            zzdqVar.zza = zzhs.zzbD(zzhyVar);
        }
        zzgb.zzbs(iterable, zzdqVar.zza);
    }

    static /* synthetic */ void zzq(zzdq zzdqVar, Iterable iterable) {
        zzhy zzhyVar = zzdqVar.zze;
        if (!zzhyVar.zza()) {
            zzdqVar.zze = zzhs.zzbD(zzhyVar);
        }
        zzgb.zzbs(iterable, zzdqVar.zze);
    }

    static /* synthetic */ void zzs(zzdq zzdqVar, Iterable iterable) {
        zzdqVar.zzw();
        zzgb.zzbs(iterable, zzdqVar.zzf);
    }

    static /* synthetic */ void zzt(zzdq zzdqVar, int i) {
        zzdqVar.zzw();
        zzdqVar.zzf.remove(i);
    }

    static /* synthetic */ void zzu(zzdq zzdqVar, Iterable iterable) {
        zzdqVar.zzx();
        zzgb.zzbs(iterable, zzdqVar.zzg);
    }

    static /* synthetic */ void zzv(zzdq zzdqVar, int i) {
        zzdqVar.zzx();
        zzdqVar.zzg.remove(i);
    }

    private final void zzw() {
        zzhz<zzcz> zzhzVar = this.zzf;
        if (zzhzVar.zza()) {
            return;
        }
        this.zzf = zzhs.zzbF(zzhzVar);
    }

    private final void zzx() {
        zzhz<zzds> zzhzVar = this.zzg;
        if (zzhzVar.zza()) {
            return;
        }
        this.zzg = zzhs.zzbF(zzhzVar);
    }

    public final List<Long> zza() {
        return this.zza;
    }

    public final int zzb() {
        return this.zza.size();
    }

    public final List<Long> zzc() {
        return this.zze;
    }

    public final int zzd() {
        return this.zze.size();
    }

    public final List<zzcz> zze() {
        return this.zzf;
    }

    public final int zzf() {
        return this.zzf.size();
    }

    public final zzcz zzg(int i) {
        return this.zzf.get(i);
    }

    public final List<zzds> zzh() {
        return this.zzg;
    }

    public final int zzi() {
        return this.zzg.size();
    }

    public final zzds zzj(int i) {
        return this.zzg.get(i);
    }

    @Override // com.google.android.gms.internal.measurement.zzhs
    protected final Object zzl(int i, Object obj, Object obj2) {
        int i2 = i - 1;
        if (i2 == 0) {
            return (byte) 1;
        }
        if (i2 == 2) {
            return zzbz(zzh, "\u0001\u0004\u0000\u0000\u0001\u0004\u0004\u0000\u0004\u0000\u0001\u0015\u0002\u0015\u0003\u001b\u0004\u001b", new Object[]{"zza", "zze", "zzf", zzcz.class, "zzg", zzds.class});
        }
        if (i2 == 3) {
            return new zzdq();
        }
        zzcs zzcsVar = null;
        if (i2 == 4) {
            return new zzdp(zzcsVar);
        }
        if (i2 != 5) {
            return null;
        }
        return zzh;
    }
}
