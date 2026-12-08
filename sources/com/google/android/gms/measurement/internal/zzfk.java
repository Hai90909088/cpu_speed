package com.google.android.gms.measurement.internal;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzfk implements Runnable {
    final /* synthetic */ zzgn zza;
    final /* synthetic */ zzfl zzb;

    zzfk(zzfl zzflVar, zzgn zzgnVar) {
        this.zzb = zzflVar;
        this.zza = zzgnVar;
    }

    @Override // java.lang.Runnable
    public final void run() {
        zzfl.zzO(this.zzb, this.zza);
        this.zzb.zza(this.zza.zzg);
    }
}
