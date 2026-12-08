package com.google.android.gms.internal.measurement;

import java.util.Arrays;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-base@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzgl implements zzgn {
    private zzgl() {
    }

    /* synthetic */ zzgl(zzgi zzgiVar) {
    }

    @Override // com.google.android.gms.internal.measurement.zzgn
    public final byte[] zza(byte[] bArr, int i, int i2) {
        return Arrays.copyOfRange(bArr, i, i2 + i);
    }
}
