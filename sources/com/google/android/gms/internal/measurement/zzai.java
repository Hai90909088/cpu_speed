package com.google.android.gms.internal.measurement;

import android.os.RemoteException;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-sdk-api@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzai extends zzbg {
    final /* synthetic */ zzbr zza;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    zzai(zzbr zzbrVar) {
        super(zzbrVar, true);
        this.zza = zzbrVar;
    }

    @Override // com.google.android.gms.internal.measurement.zzbg
    final void zza() throws RemoteException {
        this.zza.zzk.resetAnalyticsData(this.zzh);
    }
}
