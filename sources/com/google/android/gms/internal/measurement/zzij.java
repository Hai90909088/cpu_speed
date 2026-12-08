package com.google.android.gms.internal.measurement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-base@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzij extends zzil {
    private static final Class<?> zza = Collections.unmodifiableList(Collections.emptyList()).getClass();

    private zzij() {
        super(null);
    }

    /* synthetic */ zzij(zzii zziiVar) {
        super(null);
    }

    @Override // com.google.android.gms.internal.measurement.zzil
    final void zza(Object obj, long j) {
        Object objUnmodifiableList;
        List list = (List) zzkh.zzn(obj, j);
        if (list instanceof zzih) {
            objUnmodifiableList = ((zzih) list).zzi();
        } else {
            if (zza.isAssignableFrom(list.getClass())) {
                return;
            }
            if ((list instanceof zzje) && (list instanceof zzhz)) {
                zzhz zzhzVar = (zzhz) list;
                if (zzhzVar.zza()) {
                    zzhzVar.zzb();
                    return;
                }
                return;
            }
            objUnmodifiableList = Collections.unmodifiableList(list);
        }
        zzkh.zzo(obj, j, objUnmodifiableList);
    }

    @Override // com.google.android.gms.internal.measurement.zzil
    final <E> void zzb(Object obj, Object obj2, long j) {
        List list;
        List list2;
        List listZze;
        List list3 = (List) zzkh.zzn(obj2, j);
        int size = list3.size();
        List list4 = (List) zzkh.zzn(obj, j);
        if (list4.isEmpty()) {
            if (list4 instanceof zzih) {
                listZze = new zzig(size);
            } else {
                listZze = ((list4 instanceof zzje) && (list4 instanceof zzhz)) ? ((zzhz) list4).zze(size) : new ArrayList(size);
            }
            zzkh.zzo(obj, j, listZze);
            list2 = listZze;
        } else {
            if (zza.isAssignableFrom(list4.getClass())) {
                ArrayList arrayList = new ArrayList(list4.size() + size);
                arrayList.addAll(list4);
                zzkh.zzo(obj, j, arrayList);
                list = arrayList;
            } else if (list4 instanceof zzkb) {
                zzig zzigVar = new zzig(list4.size() + size);
                zzigVar.addAll(zzigVar.size(), (zzkb) list4);
                zzkh.zzo(obj, j, zzigVar);
                list = zzigVar;
            } else if ((list4 instanceof zzje) && (list4 instanceof zzhz)) {
                zzhz zzhzVar = (zzhz) list4;
                if (!zzhzVar.zza()) {
                    list2 = list4;
                    list2 = list4;
                    list2 = list4;
                    zzhz<E> zzhzVarZze = zzhzVar.zze(list4.size() + size);
                    zzkh.zzo(obj, j, zzhzVarZze);
                    list2 = zzhzVarZze;
                }
            }
            list2 = list;
        }
        list2 = list4;
        list2 = list4;
        list2 = list4;
        list2 = list4;
        list2 = list4;
        list2 = list4;
        int size2 = list2.size();
        int size3 = list3.size();
        if (size2 > 0 && size3 > 0) {
            list2.addAll(list3);
        }
        if (size2 > 0) {
            list3 = list2;
        }
        zzkh.zzo(obj, j, list3);
    }
}
