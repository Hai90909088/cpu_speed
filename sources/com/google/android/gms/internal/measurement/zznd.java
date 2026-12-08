package com.google.android.gms.internal.measurement;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
public final class zznd implements zznc {
    public static final zzfg<Boolean> zza = new zzfe(zzex.zza("com.google.android.gms.measurement")).zzb("measurement.client.safer_resources", true);

    @Override // com.google.android.gms.internal.measurement.zznc
    public final boolean zza() {
        return true;
    }

    @Override // com.google.android.gms.internal.measurement.zznc
    public final boolean zzb() {
        return zza.zze().booleanValue();
    }
}
