package com.google.android.gms.measurement.internal;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzhx implements Runnable {
    final /* synthetic */ zzib zza;

    zzhx(zzib zzibVar) {
        this.zza = zzibVar;
    }

    @Override // java.lang.Runnable
    public final void run() {
        zzib zzibVar = this.zza;
        zzibVar.zza = zzibVar.zzh;
    }
}
