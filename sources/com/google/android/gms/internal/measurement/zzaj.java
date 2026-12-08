package com.google.android.gms.internal.measurement;

import android.os.RemoteException;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-sdk-api@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzaj extends zzbg {
    final /* synthetic */ long zza;
    final /* synthetic */ zzbr zzb;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    zzaj(zzbr zzbrVar, long j) {
        super(zzbrVar, true);
        this.zzb = zzbrVar;
        this.zza = j;
    }

    @Override // com.google.android.gms.internal.measurement.zzbg
    final void zza() throws RemoteException {
        this.zzb.zzk.setSessionTimeoutDuration(this.zza);
    }
}
