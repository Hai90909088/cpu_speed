package com.google.android.gms.internal.measurement;

import kotlin.text.Typography;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
public enum zzdn implements zzhu {
    RADS(1),
    PROVISIONING(2);

    private static final zzhv<zzdn> zzc = new zzhv<zzdn>() { // from class: com.google.android.gms.internal.measurement.zzdl
    };
    private final int zzd;

    zzdn(int i) {
        this.zzd = i;
    }

    public static zzdn zza(int i) {
        if (i == 1) {
            return RADS;
        }
        if (i != 2) {
            return null;
        }
        return PROVISIONING;
    }

    public static zzhw zzb() {
        return zzdm.zza;
    }

    @Override // java.lang.Enum
    public final String toString() {
        return "<" + getClass().getName() + '@' + Integer.toHexString(System.identityHashCode(this)) + " number=" + this.zzd + " name=" + name() + Typography.greater;
    }
}
