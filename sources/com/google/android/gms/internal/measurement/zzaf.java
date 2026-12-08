package com.google.android.gms.internal.measurement;

import android.os.RemoteException;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-sdk-api@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzaf extends zzbg {
    final /* synthetic */ Boolean zza;
    final /* synthetic */ zzbr zzb;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    zzaf(zzbr zzbrVar, Boolean bool) {
        super(zzbrVar, true);
        this.zzb = zzbrVar;
        this.zza = bool;
    }

    @Override // com.google.android.gms.internal.measurement.zzbg
    final void zza() throws RemoteException {
        if (this.zza != null) {
            this.zzb.zzk.setMeasurementEnabled(this.zza.booleanValue(), this.zzh);
        } else {
            this.zzb.zzk.clearMeasurementEnabled(this.zzh);
        }
    }
}
