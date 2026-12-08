package com.google.android.gms.measurement.internal;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzhk implements Runnable {
    final /* synthetic */ zzaf zza;
    final /* synthetic */ int zzb;
    final /* synthetic */ long zzc;
    final /* synthetic */ boolean zzd;
    final /* synthetic */ zzhn zze;

    zzhk(zzhn zzhnVar, zzaf zzafVar, int i, long j, boolean z) {
        this.zze = zzhnVar;
        this.zza = zzafVar;
        this.zzb = i;
        this.zzc = j;
        this.zzd = z;
    }

    @Override // java.lang.Runnable
    public final void run() {
        this.zze.zzr(this.zza);
        zzhn.zzW(this.zze, this.zza, this.zzb, this.zzc, false, this.zzd);
    }
}
