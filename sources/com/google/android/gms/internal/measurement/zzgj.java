package com.google.android.gms.internal.measurement;

import defpackage.C$r8$backportedMethods$utility$Integer$2$compare;
import java.util.Comparator;
import kotlin.UByte;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-base@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzgj implements Comparator<zzgs> {
    zzgj() {
    }

    @Override // java.util.Comparator
    public final /* bridge */ /* synthetic */ int compare(zzgs zzgsVar, zzgs zzgsVar2) {
        zzgs zzgsVar3 = zzgsVar;
        zzgs zzgsVar4 = zzgsVar2;
        zzgi zzgiVar = new zzgi(zzgsVar3);
        zzgi zzgiVar2 = new zzgi(zzgsVar4);
        while (zzgiVar.hasNext() && zzgiVar2.hasNext()) {
            int iCompare = C$r8$backportedMethods$utility$Integer$2$compare.compare(zzgiVar.zza() & UByte.MAX_VALUE, zzgiVar2.zza() & UByte.MAX_VALUE);
            if (iCompare != 0) {
                return iCompare;
            }
        }
        return C$r8$backportedMethods$utility$Integer$2$compare.compare(zzgsVar3.zzc(), zzgsVar4.zzc());
    }
}
