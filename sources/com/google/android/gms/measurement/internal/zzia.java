package com.google.android.gms.measurement.internal;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzia implements Runnable {
    final /* synthetic */ zzib zza;

    zzia(zzib zzibVar) {
        this.zza = zzibVar;
    }

    @Override // java.lang.Runnable
    public final void run() {
        zzib.zzz(this.zza, null);
    }
}
