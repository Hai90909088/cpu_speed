package com.google.android.gms.measurement.internal;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzin extends zzal {
    final /* synthetic */ zzjb zza;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    zzin(zzjb zzjbVar, zzgg zzggVar) {
        super(zzggVar);
        this.zza = zzjbVar;
    }

    @Override // com.google.android.gms.measurement.internal.zzal
    public final void zza() {
        this.zza.zzx.zzat().zze().zza("Tasks have been queued for a long time");
    }
}
