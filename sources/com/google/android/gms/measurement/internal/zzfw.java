package com.google.android.gms.measurement.internal;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzfw implements Runnable {
    final /* synthetic */ zzas zza;
    final /* synthetic */ zzp zzb;
    final /* synthetic */ zzgd zzc;

    zzfw(zzgd zzgdVar, zzas zzasVar, zzp zzpVar) {
        this.zzc = zzgdVar;
        this.zza = zzasVar;
        this.zzb = zzpVar;
    }

    @Override // java.lang.Runnable
    public final void run() throws Throwable {
        zzas zzasVarZzb = this.zzc.zzb(this.zza, this.zzb);
        this.zzc.zza.zzK();
        this.zzc.zza.zzB(zzasVarZzb, this.zzb);
    }
}
