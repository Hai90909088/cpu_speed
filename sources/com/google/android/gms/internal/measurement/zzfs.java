package com.google.android.gms.internal.measurement;

import java.io.Serializable;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
public final class zzfs {
    public static <T> zzfo<T> zza(zzfo<T> zzfoVar) {
        if ((zzfoVar instanceof zzfq) || (zzfoVar instanceof zzfp)) {
            return zzfoVar;
        }
        return zzfoVar instanceof Serializable ? new zzfp(zzfoVar) : new zzfq(zzfoVar);
    }

    public static <T> zzfo<T> zzb(@NullableDecl T t) {
        return new zzfr(t);
    }
}
