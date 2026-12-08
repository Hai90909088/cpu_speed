package com.google.android.gms.internal.measurement;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-base@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzit {
    private static final zzis zza;
    private static final zzis zzb;

    static {
        zzis zzisVar;
        try {
            zzisVar = (zzis) Class.forName("com.google.protobuf.MapFieldSchemaFull").getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
        } catch (Exception unused) {
            zzisVar = null;
        }
        zza = zzisVar;
        zzb = new zzis();
    }

    static zzis zza() {
        return zza;
    }

    static zzis zzb() {
        return zzb;
    }
}
