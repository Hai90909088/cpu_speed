package com.google.android.gms.internal.measurement;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import sun.misc.Unsafe;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-base@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzja<T> implements zzji<T> {
    private static final int[] zza = new int[0];
    private static final Unsafe zzb = zzkh.zzr();
    private final int[] zzc;
    private final Object[] zzd;
    private final int zze;
    private final int zzf;
    private final zzix zzg;
    private final boolean zzh;
    private final boolean zzi;
    private final int[] zzj;
    private final int zzk;
    private final int zzl;
    private final zzil zzm;
    private final zzjw<?, ?> zzn;
    private final zzhf<?> zzo;
    private final zzjc zzp;
    private final zzis zzq;

    /* JADX WARN: Multi-variable type inference failed */
    private zzja(int[] iArr, int[] iArr2, Object[] objArr, int i, int i2, zzix zzixVar, boolean z, boolean z2, int[] iArr3, int i3, int i4, zzjc zzjcVar, zzil zzilVar, zzjw<?, ?> zzjwVar, zzhf<?> zzhfVar, zzis zzisVar) {
        this.zzc = iArr;
        this.zzd = iArr2;
        this.zze = objArr;
        this.zzf = i;
        this.zzi = zzixVar;
        boolean z3 = false;
        if (zzjwVar != 0 && zzjwVar.zza(i2)) {
            z3 = true;
        }
        this.zzh = z3;
        this.zzj = z2;
        this.zzk = iArr3;
        this.zzl = i3;
        this.zzp = i4;
        this.zzm = zzjcVar;
        this.zzn = zzilVar;
        this.zzo = zzjwVar;
        this.zzg = i2;
        this.zzq = zzhfVar;
    }

    private final int zzA(int i) {
        return this.zzc[i + 1];
    }

    private final int zzB(int i) {
        return this.zzc[i + 2];
    }

    private static int zzC(int i) {
        return (i >>> 20) & 255;
    }

    private static <T> double zzD(T t, long j) {
        return ((Double) zzkh.zzn(t, j)).doubleValue();
    }

    private static <T> float zzE(T t, long j) {
        return ((Float) zzkh.zzn(t, j)).floatValue();
    }

    private static <T> int zzF(T t, long j) {
        return ((Integer) zzkh.zzn(t, j)).intValue();
    }

    private static <T> long zzG(T t, long j) {
        return ((Long) zzkh.zzn(t, j)).longValue();
    }

    private static <T> boolean zzH(T t, long j) {
        return ((Boolean) zzkh.zzn(t, j)).booleanValue();
    }

    private final boolean zzI(T t, T t2, int i) {
        return zzK(t, i) == zzK(t2, i);
    }

    private final boolean zzJ(T t, int i, int i2, int i3, int i4) {
        if (i2 == 1048575) {
            return zzK(t, i);
        }
        return (i3 & i4) != 0;
    }

    private final boolean zzK(T t, int i) {
        int iZzB = zzB(i);
        long j = iZzB & 1048575;
        if (j != 1048575) {
            return (zzkh.zzd(t, j) & (1 << (iZzB >>> 20))) != 0;
        }
        int iZzA = zzA(i);
        long j2 = iZzA & 1048575;
        switch (zzC(iZzA)) {
            case 0:
                return zzkh.zzl(t, j2) != 0.0d;
            case 1:
                return zzkh.zzj(t, j2) != 0.0f;
            case 2:
                return zzkh.zzf(t, j2) != 0;
            case 3:
                return zzkh.zzf(t, j2) != 0;
            case 4:
                return zzkh.zzd(t, j2) != 0;
            case 5:
                return zzkh.zzf(t, j2) != 0;
            case 6:
                return zzkh.zzd(t, j2) != 0;
            case 7:
                return zzkh.zzh(t, j2);
            case 8:
                Object objZzn = zzkh.zzn(t, j2);
                if (objZzn instanceof String) {
                    return !((String) objZzn).isEmpty();
                }
                if (objZzn instanceof zzgs) {
                    return !zzgs.zzb.equals(objZzn);
                }
                throw new IllegalArgumentException();
            case 9:
                return zzkh.zzn(t, j2) != null;
            case 10:
                return !zzgs.zzb.equals(zzkh.zzn(t, j2));
            case 11:
                return zzkh.zzd(t, j2) != 0;
            case 12:
                return zzkh.zzd(t, j2) != 0;
            case 13:
                return zzkh.zzd(t, j2) != 0;
            case 14:
                return zzkh.zzf(t, j2) != 0;
            case 15:
                return zzkh.zzd(t, j2) != 0;
            case 16:
                return zzkh.zzf(t, j2) != 0;
            case 17:
                return zzkh.zzn(t, j2) != null;
            default:
                throw new IllegalArgumentException();
        }
    }

    private final void zzL(T t, int i) {
        int iZzB = zzB(i);
        long j = 1048575 & iZzB;
        if (j == 1048575) {
            return;
        }
        zzkh.zze(t, j, (1 << (iZzB >>> 20)) | zzkh.zzd(t, j));
    }

    private final boolean zzM(T t, int i, int i2) {
        return zzkh.zzd(t, (long) (zzB(i2) & 1048575)) == i;
    }

    private final void zzN(T t, int i, int i2) {
        zzkh.zze(t, zzB(i2) & 1048575, i);
    }

    private final int zzO(int i) {
        if (i < this.zze || i > this.zzf) {
            return -1;
        }
        return zzQ(i, 0);
    }

    private final int zzP(int i, int i2) {
        if (i < this.zze || i > this.zzf) {
            return -1;
        }
        return zzQ(i, i2);
    }

    private final int zzQ(int i, int i2) {
        int length = (this.zzc.length / 3) - 1;
        while (i2 <= length) {
            int i3 = (length + i2) >>> 1;
            int i4 = i3 * 3;
            int i5 = this.zzc[i4];
            if (i == i5) {
                return i4;
            }
            if (i < i5) {
                length = i3 - 1;
            } else {
                i2 = i3 + 1;
            }
        }
        return -1;
    }

    private final void zzR(T t, zzha zzhaVar) throws IOException {
        int i;
        if (this.zzh) {
            this.zzo.zzb(t);
            throw null;
        }
        int length = this.zzc.length;
        Unsafe unsafe = zzb;
        int i2 = 1048575;
        int i3 = 0;
        int i4 = 0;
        int i5 = 1048575;
        while (i3 < length) {
            int iZzA = zzA(i3);
            int i6 = this.zzc[i3];
            int iZzC = zzC(iZzA);
            if (iZzC <= 17) {
                int i7 = this.zzc[i3 + 2];
                int i8 = i7 & i2;
                if (i8 != i5) {
                    i4 = unsafe.getInt(t, i8);
                    i5 = i8;
                }
                i = 1 << (i7 >>> 20);
            } else {
                i = 0;
            }
            long j = iZzA & i2;
            switch (iZzC) {
                case 0:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzf(i6, zzkh.zzl(t, j));
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 1:
                    if ((i4 & i) != 0) {
                        zzhaVar.zze(i6, zzkh.zzj(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 2:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzc(i6, unsafe.getLong(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 3:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzh(i6, unsafe.getLong(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 4:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzi(i6, unsafe.getInt(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 5:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzj(i6, unsafe.getLong(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 6:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzk(i6, unsafe.getInt(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 7:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzl(i6, zzkh.zzh(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 8:
                    if ((i4 & i) != 0) {
                        zzT(i6, unsafe.getObject(t, j), zzhaVar);
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 9:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzr(i6, unsafe.getObject(t, j), zzv(i3));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 10:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzn(i6, (zzgs) unsafe.getObject(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 11:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzo(i6, unsafe.getInt(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 12:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzg(i6, unsafe.getInt(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 13:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzb(i6, unsafe.getInt(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 14:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzd(i6, unsafe.getLong(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 15:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzp(i6, unsafe.getInt(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 16:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzq(i6, unsafe.getLong(t, j));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 17:
                    if ((i4 & i) != 0) {
                        zzhaVar.zzs(i6, unsafe.getObject(t, j), zzv(i3));
                    } else {
                        continue;
                    }
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 18:
                    zzjk.zzJ(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    continue;
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 19:
                    zzjk.zzK(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    continue;
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 20:
                    zzjk.zzL(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    continue;
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 21:
                    zzjk.zzM(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    continue;
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 22:
                    zzjk.zzQ(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    continue;
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 23:
                    zzjk.zzO(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    continue;
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 24:
                    zzjk.zzT(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    continue;
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 25:
                    zzjk.zzW(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    continue;
                    i3 += 3;
                    i2 = 1048575;
                    break;
                case 26:
                    zzjk.zzX(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar);
                    break;
                case 27:
                    zzjk.zzZ(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, zzv(i3));
                    break;
                case 28:
                    zzjk.zzY(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar);
                    break;
                case 29:
                    zzjk.zzR(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    break;
                case 30:
                    zzjk.zzV(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    break;
                case 31:
                    zzjk.zzU(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    break;
                case 32:
                    zzjk.zzP(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    break;
                case 33:
                    zzjk.zzS(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    break;
                case 34:
                    zzjk.zzN(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, false);
                    break;
                case 35:
                    zzjk.zzJ(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 36:
                    zzjk.zzK(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 37:
                    zzjk.zzL(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 38:
                    zzjk.zzM(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 39:
                    zzjk.zzQ(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 40:
                    zzjk.zzO(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 41:
                    zzjk.zzT(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 42:
                    zzjk.zzW(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 43:
                    zzjk.zzR(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 44:
                    zzjk.zzV(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 45:
                    zzjk.zzU(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 46:
                    zzjk.zzP(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 47:
                    zzjk.zzS(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 48:
                    zzjk.zzN(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, true);
                    break;
                case 49:
                    zzjk.zzaa(this.zzc[i3], (List) unsafe.getObject(t, j), zzhaVar, zzv(i3));
                    break;
                case 50:
                    zzS(zzhaVar, i6, unsafe.getObject(t, j), i3);
                    break;
                case 51:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzf(i6, zzD(t, j));
                    }
                    break;
                case 52:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zze(i6, zzE(t, j));
                    }
                    break;
                case 53:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzc(i6, zzG(t, j));
                    }
                    break;
                case 54:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzh(i6, zzG(t, j));
                    }
                    break;
                case 55:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzi(i6, zzF(t, j));
                    }
                    break;
                case 56:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzj(i6, zzG(t, j));
                    }
                    break;
                case 57:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzk(i6, zzF(t, j));
                    }
                    break;
                case 58:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzl(i6, zzH(t, j));
                    }
                    break;
                case 59:
                    if (zzM(t, i6, i3)) {
                        zzT(i6, unsafe.getObject(t, j), zzhaVar);
                    }
                    break;
                case 60:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzr(i6, unsafe.getObject(t, j), zzv(i3));
                    }
                    break;
                case 61:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzn(i6, (zzgs) unsafe.getObject(t, j));
                    }
                    break;
                case 62:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzo(i6, zzF(t, j));
                    }
                    break;
                case 63:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzg(i6, zzF(t, j));
                    }
                    break;
                case 64:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzb(i6, zzF(t, j));
                    }
                    break;
                case 65:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzd(i6, zzG(t, j));
                    }
                    break;
                case 66:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzp(i6, zzF(t, j));
                    }
                    break;
                case 67:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzq(i6, zzG(t, j));
                    }
                    break;
                case 68:
                    if (zzM(t, i6, i3)) {
                        zzhaVar.zzs(i6, unsafe.getObject(t, j), zzv(i3));
                    }
                    break;
            }
            i3 += 3;
            i2 = 1048575;
        }
        zzjw<?, ?> zzjwVar = this.zzn;
        zzjwVar.zzi(zzjwVar.zzd(t), zzhaVar);
    }

    private final <K, V> void zzS(zzha zzhaVar, int i, Object obj, int i2) throws IOException {
        if (obj == null) {
            return;
        }
        throw null;
    }

    private static final void zzT(int i, Object obj, zzha zzhaVar) throws IOException {
        if (obj instanceof String) {
            zzhaVar.zzm(i, (String) obj);
        } else {
            zzhaVar.zzn(i, (zzgs) obj);
        }
    }

    static zzjx zzf(Object obj) {
        zzhs zzhsVar = (zzhs) obj;
        zzjx zzjxVar = zzhsVar.zzc;
        if (zzjxVar != zzjx.zza()) {
            return zzjxVar;
        }
        zzjx zzjxVarZzb = zzjx.zzb();
        zzhsVar.zzc = zzjxVarZzb;
        return zzjxVarZzb;
    }

    static <T> zzja<T> zzk(Class<T> cls, zziu zziuVar, zzjc zzjcVar, zzil zzilVar, zzjw<?, ?> zzjwVar, zzhf<?> zzhfVar, zzis zzisVar) {
        if (zziuVar instanceof zzjh) {
            return zzl((zzjh) zziuVar, zzjcVar, zzilVar, zzjwVar, zzhfVar, zzisVar);
        }
        throw null;
    }

    /* JADX WARN: Code duplicated, block: B:123:0x025d  */
    /* JADX WARN: Code duplicated, block: B:124:0x0260  */
    /* JADX WARN: Code duplicated, block: B:127:0x0278  */
    /* JADX WARN: Code duplicated, block: B:128:0x027b  */
    /* JADX WARN: Code duplicated, block: B:162:0x032b  */
    /* JADX WARN: Code duplicated, block: B:177:0x0378  */
    /* JADX WARN: Code duplicated, block: B:180:0x0385  */
    static <T> zzja<T> zzl(zzjh zzjhVar, zzjc zzjcVar, zzil zzilVar, zzjw<?, ?> zzjwVar, zzhf<?> zzhfVar, zzis zzisVar) {
        int i;
        int iCharAt;
        int iCharAt2;
        int iCharAt3;
        int[] iArr;
        int i2;
        int i3;
        int i4;
        int i5;
        int i6;
        char cCharAt;
        int i7;
        char cCharAt2;
        int i8;
        char cCharAt3;
        int i9;
        char cCharAt4;
        int i10;
        char cCharAt5;
        int i11;
        char cCharAt6;
        int i12;
        char cCharAt7;
        int i13;
        char cCharAt8;
        int i14;
        int i15;
        int i16;
        int i17;
        int i18;
        int iObjectFieldOffset;
        int i19;
        int iObjectFieldOffset2;
        int i20;
        Field fieldZzn;
        char cCharAt9;
        int i21;
        int i22;
        int i23;
        int i24;
        Object obj;
        Field fieldZzn2;
        int i25;
        Object obj2;
        Field fieldZzn3;
        int i26;
        char cCharAt10;
        int i27;
        char cCharAt11;
        int i28;
        char cCharAt12;
        int i29;
        char cCharAt13;
        boolean z = zzjhVar.zzc() == 2;
        String strZzd = zzjhVar.zzd();
        int length = strZzd.length();
        char c = 55296;
        if (strZzd.charAt(0) >= 55296) {
            int i30 = 1;
            while (true) {
                i = i30 + 1;
                if (strZzd.charAt(i30) < 55296) {
                    break;
                }
                i30 = i;
            }
        } else {
            i = 1;
        }
        int i31 = i + 1;
        int iCharAt4 = strZzd.charAt(i);
        if (iCharAt4 >= 55296) {
            int i32 = iCharAt4 & 8191;
            int i33 = 13;
            while (true) {
                i29 = i31 + 1;
                cCharAt13 = strZzd.charAt(i31);
                if (cCharAt13 < 55296) {
                    break;
                }
                i32 |= (cCharAt13 & 8191) << i33;
                i33 += 13;
                i31 = i29;
            }
            iCharAt4 = i32 | (cCharAt13 << i33);
            i31 = i29;
        }
        if (iCharAt4 == 0) {
            iArr = zza;
            i3 = 0;
            iCharAt = 0;
            i5 = 0;
            iCharAt2 = 0;
            i4 = 0;
            iCharAt3 = 0;
            i2 = 0;
        } else {
            int i34 = i31 + 1;
            int iCharAt5 = strZzd.charAt(i31);
            if (iCharAt5 >= 55296) {
                int i35 = iCharAt5 & 8191;
                int i36 = 13;
                while (true) {
                    i13 = i34 + 1;
                    cCharAt8 = strZzd.charAt(i34);
                    if (cCharAt8 < 55296) {
                        break;
                    }
                    i35 |= (cCharAt8 & 8191) << i36;
                    i36 += 13;
                    i34 = i13;
                }
                iCharAt5 = i35 | (cCharAt8 << i36);
                i34 = i13;
            }
            int i37 = i34 + 1;
            int iCharAt6 = strZzd.charAt(i34);
            if (iCharAt6 >= 55296) {
                int i38 = iCharAt6 & 8191;
                int i39 = 13;
                while (true) {
                    i12 = i37 + 1;
                    cCharAt7 = strZzd.charAt(i37);
                    if (cCharAt7 < 55296) {
                        break;
                    }
                    i38 |= (cCharAt7 & 8191) << i39;
                    i39 += 13;
                    i37 = i12;
                }
                iCharAt6 = i38 | (cCharAt7 << i39);
                i37 = i12;
            }
            int i40 = i37 + 1;
            iCharAt = strZzd.charAt(i37);
            if (iCharAt >= 55296) {
                int i41 = iCharAt & 8191;
                int i42 = 13;
                while (true) {
                    i11 = i40 + 1;
                    cCharAt6 = strZzd.charAt(i40);
                    if (cCharAt6 < 55296) {
                        break;
                    }
                    i41 |= (cCharAt6 & 8191) << i42;
                    i42 += 13;
                    i40 = i11;
                }
                iCharAt = i41 | (cCharAt6 << i42);
                i40 = i11;
            }
            int i43 = i40 + 1;
            int iCharAt7 = strZzd.charAt(i40);
            if (iCharAt7 >= 55296) {
                int i44 = iCharAt7 & 8191;
                int i45 = 13;
                while (true) {
                    i10 = i43 + 1;
                    cCharAt5 = strZzd.charAt(i43);
                    if (cCharAt5 < 55296) {
                        break;
                    }
                    i44 |= (cCharAt5 & 8191) << i45;
                    i45 += 13;
                    i43 = i10;
                }
                iCharAt7 = i44 | (cCharAt5 << i45);
                i43 = i10;
            }
            int i46 = i43 + 1;
            iCharAt2 = strZzd.charAt(i43);
            if (iCharAt2 >= 55296) {
                int i47 = iCharAt2 & 8191;
                int i48 = 13;
                while (true) {
                    i9 = i46 + 1;
                    cCharAt4 = strZzd.charAt(i46);
                    if (cCharAt4 < 55296) {
                        break;
                    }
                    i47 |= (cCharAt4 & 8191) << i48;
                    i48 += 13;
                    i46 = i9;
                }
                iCharAt2 = i47 | (cCharAt4 << i48);
                i46 = i9;
            }
            int i49 = i46 + 1;
            int iCharAt8 = strZzd.charAt(i46);
            if (iCharAt8 >= 55296) {
                int i50 = iCharAt8 & 8191;
                int i51 = 13;
                while (true) {
                    i8 = i49 + 1;
                    cCharAt3 = strZzd.charAt(i49);
                    if (cCharAt3 < 55296) {
                        break;
                    }
                    i50 |= (cCharAt3 & 8191) << i51;
                    i51 += 13;
                    i49 = i8;
                }
                iCharAt8 = i50 | (cCharAt3 << i51);
                i49 = i8;
            }
            int i52 = i49 + 1;
            int iCharAt9 = strZzd.charAt(i49);
            if (iCharAt9 >= 55296) {
                int i53 = iCharAt9 & 8191;
                int i54 = 13;
                while (true) {
                    i7 = i52 + 1;
                    cCharAt2 = strZzd.charAt(i52);
                    if (cCharAt2 < 55296) {
                        break;
                    }
                    i53 |= (cCharAt2 & 8191) << i54;
                    i54 += 13;
                    i52 = i7;
                }
                iCharAt9 = i53 | (cCharAt2 << i54);
                i52 = i7;
            }
            int i55 = i52 + 1;
            iCharAt3 = strZzd.charAt(i52);
            if (iCharAt3 >= 55296) {
                int i56 = iCharAt3 & 8191;
                int i57 = 13;
                while (true) {
                    i6 = i55 + 1;
                    cCharAt = strZzd.charAt(i55);
                    if (cCharAt < 55296) {
                        break;
                    }
                    i56 |= (cCharAt & 8191) << i57;
                    i57 += 13;
                    i55 = i6;
                }
                iCharAt3 = i56 | (cCharAt << i57);
                i55 = i6;
            }
            iArr = new int[iCharAt3 + iCharAt8 + iCharAt9];
            i2 = iCharAt5 + iCharAt5 + iCharAt6;
            i3 = iCharAt5;
            i31 = i55;
            int i58 = iCharAt8;
            i4 = iCharAt7;
            i5 = i58;
        }
        Unsafe unsafe = zzb;
        Object[] objArrZze = zzjhVar.zze();
        Class<?> cls = zzjhVar.zzb().getClass();
        int[] iArr2 = new int[iCharAt2 * 3];
        Object[] objArr = new Object[iCharAt2 + iCharAt2];
        int i59 = iCharAt3 + i5;
        int i60 = iCharAt3;
        int i61 = i59;
        int i62 = 0;
        int i63 = 0;
        while (i31 < length) {
            int i64 = i31 + 1;
            int iCharAt10 = strZzd.charAt(i31);
            if (iCharAt10 >= c) {
                int i65 = iCharAt10 & 8191;
                int i66 = i64;
                int i67 = 13;
                while (true) {
                    i28 = i66 + 1;
                    cCharAt12 = strZzd.charAt(i66);
                    if (cCharAt12 < c) {
                        break;
                    }
                    i65 |= (cCharAt12 & 8191) << i67;
                    i67 += 13;
                    i66 = i28;
                }
                iCharAt10 = i65 | (cCharAt12 << i67);
                i14 = i28;
            } else {
                i14 = i64;
            }
            int i68 = i14 + 1;
            int iCharAt11 = strZzd.charAt(i14);
            if (iCharAt11 >= c) {
                int i69 = iCharAt11 & 8191;
                int i70 = i68;
                int i71 = 13;
                while (true) {
                    i27 = i70 + 1;
                    cCharAt11 = strZzd.charAt(i70);
                    i15 = length;
                    if (cCharAt11 < 55296) {
                        break;
                    }
                    i69 |= (cCharAt11 & 8191) << i71;
                    i71 += 13;
                    i70 = i27;
                    length = i15;
                }
                iCharAt11 = i69 | (cCharAt11 << i71);
                i16 = i27;
            } else {
                i15 = length;
                i16 = i68;
            }
            int i72 = iCharAt11 & 255;
            int i73 = iCharAt3;
            if ((iCharAt11 & 1024) != 0) {
                iArr[i63] = i62;
                i63++;
            }
            if (i72 >= 51) {
                int i74 = i16 + 1;
                int iCharAt12 = strZzd.charAt(i16);
                if (iCharAt12 >= 55296) {
                    int i75 = iCharAt12 & 8191;
                    int i76 = i74;
                    int i77 = 13;
                    while (true) {
                        i26 = i76 + 1;
                        cCharAt10 = strZzd.charAt(i76);
                        i17 = i4;
                        if (cCharAt10 < 55296) {
                            break;
                        }
                        i75 |= (cCharAt10 & 8191) << i77;
                        i77 += 13;
                        i76 = i26;
                        i4 = i17;
                    }
                    iCharAt12 = i75 | (cCharAt10 << i77);
                    i22 = i26;
                } else {
                    i17 = i4;
                    i22 = i74;
                }
                int i78 = i72 - 51;
                i19 = i22;
                if (i78 == 9 || i78 == 17) {
                    int i79 = i62 / 3;
                    i23 = i2 + 1;
                    objArr[i79 + i79 + 1] = objArrZze[i2];
                } else {
                    if (i78 == 12 && !z) {
                        int i80 = i62 / 3;
                        i23 = i2 + 1;
                        objArr[i80 + i80 + 1] = objArrZze[i2];
                    }
                    i24 = iCharAt12 + iCharAt12;
                    obj = objArrZze[i24];
                    if (obj instanceof Field) {
                        fieldZzn2 = (Field) obj;
                    } else {
                        fieldZzn2 = zzn(cls, (String) obj);
                        objArrZze[i24] = fieldZzn2;
                    }
                    int iObjectFieldOffset3 = (int) unsafe.objectFieldOffset(fieldZzn2);
                    i25 = i24 + 1;
                    obj2 = objArrZze[i25];
                    if (obj2 instanceof Field) {
                        fieldZzn3 = (Field) obj2;
                    } else {
                        fieldZzn3 = zzn(cls, (String) obj2);
                        objArrZze[i25] = fieldZzn3;
                    }
                    int iObjectFieldOffset4 = (int) unsafe.objectFieldOffset(fieldZzn3);
                    strZzd = strZzd;
                    cls = cls;
                    iObjectFieldOffset2 = iObjectFieldOffset4;
                    iObjectFieldOffset = iObjectFieldOffset3;
                    i20 = 0;
                }
                i2 = i23;
                i24 = iCharAt12 + iCharAt12;
                obj = objArrZze[i24];
                if (obj instanceof Field) {
                    fieldZzn2 = (Field) obj;
                } else {
                    fieldZzn2 = zzn(cls, (String) obj);
                    objArrZze[i24] = fieldZzn2;
                }
                int iObjectFieldOffset5 = (int) unsafe.objectFieldOffset(fieldZzn2);
                i25 = i24 + 1;
                obj2 = objArrZze[i25];
                if (obj2 instanceof Field) {
                    fieldZzn3 = (Field) obj2;
                } else {
                    fieldZzn3 = zzn(cls, (String) obj2);
                    objArrZze[i25] = fieldZzn3;
                }
                int iObjectFieldOffset6 = (int) unsafe.objectFieldOffset(fieldZzn3);
                strZzd = strZzd;
                cls = cls;
                iObjectFieldOffset2 = iObjectFieldOffset6;
                iObjectFieldOffset = iObjectFieldOffset5;
                i20 = 0;
            } else {
                i17 = i4;
                int i81 = i2 + 1;
                Field fieldZzn4 = zzn(cls, (String) objArrZze[i2]);
                if (i72 == 9 || i72 == 17) {
                    int i82 = i62 / 3;
                    objArr[i82 + i82 + 1] = fieldZzn4.getType();
                } else {
                    if (i72 == 27 || i72 == 49) {
                        int i83 = i62 / 3;
                        i21 = i81 + 1;
                        objArr[i83 + i83 + 1] = objArrZze[i81];
                    } else if (i72 == 12 || i72 == 30 || i72 == 44) {
                        if (!z) {
                            int i84 = i62 / 3;
                            i21 = i81 + 1;
                            objArr[i84 + i84 + 1] = objArrZze[i81];
                        }
                    } else if (i72 == 50) {
                        int i85 = i60 + 1;
                        iArr[i60] = i62;
                        int i86 = i62 / 3;
                        int i87 = i86 + i86;
                        int i88 = i81 + 1;
                        objArr[i87] = objArrZze[i81];
                        if ((iCharAt11 & 2048) != 0) {
                            i81 = i88 + 1;
                            objArr[i87 + 1] = objArrZze[i88];
                            i60 = i85;
                        } else {
                            i60 = i85;
                            i18 = i88;
                        }
                        iObjectFieldOffset = (int) unsafe.objectFieldOffset(fieldZzn4);
                        if ((iCharAt11 & 4096) == 4096 || i72 > 17) {
                            i19 = i16;
                            iObjectFieldOffset2 = 1048575;
                            i20 = 0;
                        } else {
                            int i89 = i16 + 1;
                            int iCharAt13 = strZzd.charAt(i16);
                            if (iCharAt13 >= 55296) {
                                int i90 = iCharAt13 & 8191;
                                int i91 = 13;
                                while (true) {
                                    i19 = i89 + 1;
                                    cCharAt9 = strZzd.charAt(i89);
                                    if (cCharAt9 < 55296) {
                                        break;
                                    }
                                    i90 |= (cCharAt9 & 8191) << i91;
                                    i91 += 13;
                                    i89 = i19;
                                }
                                iCharAt13 = i90 | (cCharAt9 << i91);
                            } else {
                                i19 = i89;
                            }
                            int i92 = i3 + i3 + (iCharAt13 / 32);
                            Object obj3 = objArrZze[i92];
                            if (obj3 instanceof Field) {
                                fieldZzn = (Field) obj3;
                            } else {
                                fieldZzn = zzn(cls, (String) obj3);
                                objArrZze[i92] = fieldZzn;
                            }
                            iObjectFieldOffset2 = (int) unsafe.objectFieldOffset(fieldZzn);
                            i20 = iCharAt13 % 32;
                        }
                        if (i72 >= 18 && i72 <= 49) {
                            iArr[i61] = iObjectFieldOffset;
                            i61++;
                        }
                        i2 = i18;
                    }
                    i18 = i21;
                    iObjectFieldOffset = (int) unsafe.objectFieldOffset(fieldZzn4);
                    if ((iCharAt11 & 4096) == 4096) {
                        i19 = i16;
                        iObjectFieldOffset2 = 1048575;
                        i20 = 0;
                    } else {
                        i19 = i16;
                        iObjectFieldOffset2 = 1048575;
                        i20 = 0;
                    }
                    if (i72 >= 18) {
                        iArr[i61] = iObjectFieldOffset;
                        i61++;
                    }
                    i2 = i18;
                }
                i18 = i81;
                iObjectFieldOffset = (int) unsafe.objectFieldOffset(fieldZzn4);
                if ((iCharAt11 & 4096) == 4096) {
                    i19 = i16;
                    iObjectFieldOffset2 = 1048575;
                    i20 = 0;
                } else {
                    i19 = i16;
                    iObjectFieldOffset2 = 1048575;
                    i20 = 0;
                }
                if (i72 >= 18) {
                    iArr[i61] = iObjectFieldOffset;
                    i61++;
                }
                i2 = i18;
            }
            int i93 = i62 + 1;
            iArr2[i62] = iCharAt10;
            int i94 = i93 + 1;
            iArr2[i93] = ((iCharAt11 & 256) != 0 ? 268435456 : 0) | ((iCharAt11 & 512) != 0 ? 536870912 : 0) | (i72 << 20) | iObjectFieldOffset;
            i62 = i94 + 1;
            iArr2[i94] = (i20 << 20) | iObjectFieldOffset2;
            cls = cls;
            iCharAt = iCharAt;
            iCharAt3 = i73;
            i31 = i19;
            length = i15;
            objArr = objArr;
            strZzd = strZzd;
            iArr2 = iArr2;
            i4 = i17;
            c = 55296;
        }
        return new zzja<>(iArr2, objArr, iCharAt, i4, zzjhVar.zzb(), z, false, iArr, iCharAt3, i59, zzjcVar, zzilVar, zzjwVar, zzhfVar, zzisVar, null);
    }

    private static Field zzn(Class<?> cls, String str) {
        try {
            return cls.getDeclaredField(str);
        } catch (NoSuchFieldException unused) {
            Field[] declaredFields = cls.getDeclaredFields();
            for (Field field : declaredFields) {
                if (str.equals(field.getName())) {
                    return field;
                }
            }
            String name = cls.getName();
            String string = Arrays.toString(declaredFields);
            StringBuilder sb = new StringBuilder(String.valueOf(str).length() + 40 + String.valueOf(name).length() + String.valueOf(string).length());
            sb.append("Field ");
            sb.append(str);
            sb.append(" for ");
            sb.append(name);
            sb.append(" not found. Known fields are ");
            sb.append(string);
            throw new RuntimeException(sb.toString());
        }
    }

    private final void zzo(T t, T t2, int i) {
        long jZzA = zzA(i) & 1048575;
        if (zzK(t2, i)) {
            Object objZzn = zzkh.zzn(t, jZzA);
            Object objZzn2 = zzkh.zzn(t2, jZzA);
            if (objZzn != null && objZzn2 != null) {
                zzkh.zzo(t, jZzA, zzia.zzi(objZzn, objZzn2));
                zzL(t, i);
            } else if (objZzn2 != null) {
                zzkh.zzo(t, jZzA, objZzn2);
                zzL(t, i);
            }
        }
    }

    private final void zzp(T t, T t2, int i) {
        int iZzA = zzA(i);
        int i2 = this.zzc[i];
        long j = iZzA & 1048575;
        if (zzM(t2, i2, i)) {
            Object objZzn = zzM(t, i2, i) ? zzkh.zzn(t, j) : null;
            Object objZzn2 = zzkh.zzn(t2, j);
            if (objZzn != null && objZzn2 != null) {
                zzkh.zzo(t, j, zzia.zzi(objZzn, objZzn2));
                zzN(t, i2, i);
            } else if (objZzn2 != null) {
                zzkh.zzo(t, j, objZzn2);
                zzN(t, i2, i);
            }
        }
    }

    private final int zzq(T t) {
        int i;
        int iZzw;
        int iZzw2;
        int iZzw3;
        int iZzx;
        int iZzw4;
        int iZzv;
        int iZzw5;
        int iZzw6;
        int iZzc;
        int iZzw7;
        int iZzw8;
        int iZzu;
        int iZzw9;
        int i2;
        Unsafe unsafe = zzb;
        int i3 = 0;
        int i4 = 0;
        int i5 = 1048575;
        for (int i6 = 0; i6 < this.zzc.length; i6 += 3) {
            int iZzA = zzA(i6);
            int i7 = this.zzc[i6];
            int iZzC = zzC(iZzA);
            if (iZzC <= 17) {
                int i8 = this.zzc[i6 + 2];
                int i9 = i8 & 1048575;
                i = 1 << (i8 >>> 20);
                if (i9 != i5) {
                    i4 = unsafe.getInt(t, i9);
                    i5 = i9;
                }
            } else {
                i = 0;
            }
            long j = iZzA & 1048575;
            switch (iZzC) {
                case 0:
                    if ((i4 & i) != 0) {
                        iZzw = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw + 8;
                        i3 += iZzw8;
                    }
                    break;
                case 1:
                    if ((i4 & i) != 0) {
                        iZzw2 = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw2 + 4;
                        i3 += iZzw8;
                    }
                    break;
                case 2:
                    if ((i4 & i) != 0) {
                        long j2 = unsafe.getLong(t, j);
                        iZzw3 = zzgz.zzw(i7 << 3);
                        iZzx = zzgz.zzx(j2);
                        iZzw8 = iZzw3 + iZzx;
                        i3 += iZzw8;
                    }
                    break;
                case 3:
                    if ((i4 & i) != 0) {
                        long j3 = unsafe.getLong(t, j);
                        iZzw3 = zzgz.zzw(i7 << 3);
                        iZzx = zzgz.zzx(j3);
                        iZzw8 = iZzw3 + iZzx;
                        i3 += iZzw8;
                    }
                    break;
                case 4:
                    if ((i4 & i) != 0) {
                        int i10 = unsafe.getInt(t, j);
                        iZzw4 = zzgz.zzw(i7 << 3);
                        iZzv = zzgz.zzv(i10);
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 5:
                    if ((i4 & i) != 0) {
                        iZzw = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw + 8;
                        i3 += iZzw8;
                    }
                    break;
                case 6:
                    if ((i4 & i) != 0) {
                        iZzw2 = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw2 + 4;
                        i3 += iZzw8;
                    }
                    break;
                case 7:
                    if ((i4 & i) != 0) {
                        iZzw5 = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw5 + 1;
                        i3 += iZzw8;
                    }
                    break;
                case 8:
                    if ((i4 & i) != 0) {
                        Object object = unsafe.getObject(t, j);
                        if (object instanceof zzgs) {
                            iZzw6 = zzgz.zzw(i7 << 3);
                            iZzc = ((zzgs) object).zzc();
                            iZzw7 = zzgz.zzw(iZzc);
                            i2 = iZzw6 + iZzw7 + iZzc;
                            i3 += i2;
                        } else {
                            iZzw4 = zzgz.zzw(i7 << 3);
                            iZzv = zzgz.zzy((String) object);
                            i2 = iZzw4 + iZzv;
                            i3 += i2;
                        }
                    }
                    break;
                case 9:
                    if ((i4 & i) != 0) {
                        iZzw8 = zzjk.zzw(i7, unsafe.getObject(t, j), zzv(i6));
                        i3 += iZzw8;
                    }
                    break;
                case 10:
                    if ((i4 & i) != 0) {
                        zzgs zzgsVar = (zzgs) unsafe.getObject(t, j);
                        iZzw6 = zzgz.zzw(i7 << 3);
                        iZzc = zzgsVar.zzc();
                        iZzw7 = zzgz.zzw(iZzc);
                        i2 = iZzw6 + iZzw7 + iZzc;
                        i3 += i2;
                    }
                    break;
                case 11:
                    if ((i4 & i) != 0) {
                        int i11 = unsafe.getInt(t, j);
                        iZzw4 = zzgz.zzw(i7 << 3);
                        iZzv = zzgz.zzw(i11);
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 12:
                    if ((i4 & i) != 0) {
                        int i12 = unsafe.getInt(t, j);
                        iZzw4 = zzgz.zzw(i7 << 3);
                        iZzv = zzgz.zzv(i12);
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 13:
                    if ((i4 & i) != 0) {
                        iZzw2 = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw2 + 4;
                        i3 += iZzw8;
                    }
                    break;
                case 14:
                    if ((i4 & i) != 0) {
                        iZzw = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw + 8;
                        i3 += iZzw8;
                    }
                    break;
                case 15:
                    if ((i4 & i) != 0) {
                        int i13 = unsafe.getInt(t, j);
                        iZzw4 = zzgz.zzw(i7 << 3);
                        iZzv = zzgz.zzw((i13 >> 31) ^ (i13 + i13));
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 16:
                    if ((i4 & i) != 0) {
                        long j4 = unsafe.getLong(t, j);
                        iZzw4 = zzgz.zzw(i7 << 3);
                        iZzv = zzgz.zzx((j4 >> 63) ^ (j4 + j4));
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 17:
                    if ((i4 & i) != 0) {
                        iZzw8 = zzgz.zzE(i7, (zzix) unsafe.getObject(t, j), zzv(i6));
                        i3 += iZzw8;
                    }
                    break;
                case 18:
                    iZzw8 = zzjk.zzs(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 19:
                    iZzw8 = zzjk.zzq(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 20:
                    iZzw8 = zzjk.zzc(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 21:
                    iZzw8 = zzjk.zze(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 22:
                    iZzw8 = zzjk.zzk(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 23:
                    iZzw8 = zzjk.zzs(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 24:
                    iZzw8 = zzjk.zzq(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 25:
                    iZzw8 = zzjk.zzu(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 26:
                    iZzw8 = zzjk.zzv(i7, (List) unsafe.getObject(t, j));
                    i3 += iZzw8;
                    break;
                case 27:
                    iZzw8 = zzjk.zzx(i7, (List) unsafe.getObject(t, j), zzv(i6));
                    i3 += iZzw8;
                    break;
                case 28:
                    iZzw8 = zzjk.zzy(i7, (List) unsafe.getObject(t, j));
                    i3 += iZzw8;
                    break;
                case 29:
                    iZzw8 = zzjk.zzm(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 30:
                    iZzw8 = zzjk.zzi(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 31:
                    iZzw8 = zzjk.zzq(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 32:
                    iZzw8 = zzjk.zzs(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 33:
                    iZzw8 = zzjk.zzo(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 34:
                    iZzw8 = zzjk.zzg(i7, (List) unsafe.getObject(t, j), false);
                    i3 += iZzw8;
                    break;
                case 35:
                    iZzv = zzjk.zzr((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 36:
                    iZzv = zzjk.zzp((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 37:
                    iZzv = zzjk.zzb((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 38:
                    iZzv = zzjk.zzd((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 39:
                    iZzv = zzjk.zzj((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 40:
                    iZzv = zzjk.zzr((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 41:
                    iZzv = zzjk.zzp((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 42:
                    iZzv = zzjk.zzt((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 43:
                    iZzv = zzjk.zzl((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 44:
                    iZzv = zzjk.zzh((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 45:
                    iZzv = zzjk.zzp((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 46:
                    iZzv = zzjk.zzr((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 47:
                    iZzv = zzjk.zzn((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 48:
                    iZzv = zzjk.zzf((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i7);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 49:
                    iZzw8 = zzjk.zzz(i7, (List) unsafe.getObject(t, j), zzv(i6));
                    i3 += iZzw8;
                    break;
                case 50:
                    zzis.zza(i7, unsafe.getObject(t, j), zzw(i6));
                    break;
                case 51:
                    if (zzM(t, i7, i6)) {
                        iZzw = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw + 8;
                        i3 += iZzw8;
                    }
                    break;
                case 52:
                    if (zzM(t, i7, i6)) {
                        iZzw2 = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw2 + 4;
                        i3 += iZzw8;
                    }
                    break;
                case 53:
                    if (zzM(t, i7, i6)) {
                        long jZzG = zzG(t, j);
                        iZzw3 = zzgz.zzw(i7 << 3);
                        iZzx = zzgz.zzx(jZzG);
                        iZzw8 = iZzw3 + iZzx;
                        i3 += iZzw8;
                    }
                    break;
                case 54:
                    if (zzM(t, i7, i6)) {
                        long jZzG2 = zzG(t, j);
                        iZzw3 = zzgz.zzw(i7 << 3);
                        iZzx = zzgz.zzx(jZzG2);
                        iZzw8 = iZzw3 + iZzx;
                        i3 += iZzw8;
                    }
                    break;
                case 55:
                    if (zzM(t, i7, i6)) {
                        int iZzF = zzF(t, j);
                        iZzw4 = zzgz.zzw(i7 << 3);
                        iZzv = zzgz.zzv(iZzF);
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 56:
                    if (zzM(t, i7, i6)) {
                        iZzw = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw + 8;
                        i3 += iZzw8;
                    }
                    break;
                case 57:
                    if (zzM(t, i7, i6)) {
                        iZzw2 = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw2 + 4;
                        i3 += iZzw8;
                    }
                    break;
                case 58:
                    if (zzM(t, i7, i6)) {
                        iZzw5 = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw5 + 1;
                        i3 += iZzw8;
                    }
                    break;
                case 59:
                    if (zzM(t, i7, i6)) {
                        Object object2 = unsafe.getObject(t, j);
                        if (object2 instanceof zzgs) {
                            iZzw6 = zzgz.zzw(i7 << 3);
                            iZzc = ((zzgs) object2).zzc();
                            iZzw7 = zzgz.zzw(iZzc);
                            i2 = iZzw6 + iZzw7 + iZzc;
                            i3 += i2;
                        } else {
                            iZzw4 = zzgz.zzw(i7 << 3);
                            iZzv = zzgz.zzy((String) object2);
                            i2 = iZzw4 + iZzv;
                            i3 += i2;
                        }
                    }
                    break;
                case 60:
                    if (zzM(t, i7, i6)) {
                        iZzw8 = zzjk.zzw(i7, unsafe.getObject(t, j), zzv(i6));
                        i3 += iZzw8;
                    }
                    break;
                case 61:
                    if (zzM(t, i7, i6)) {
                        zzgs zzgsVar2 = (zzgs) unsafe.getObject(t, j);
                        iZzw6 = zzgz.zzw(i7 << 3);
                        iZzc = zzgsVar2.zzc();
                        iZzw7 = zzgz.zzw(iZzc);
                        i2 = iZzw6 + iZzw7 + iZzc;
                        i3 += i2;
                    }
                    break;
                case 62:
                    if (zzM(t, i7, i6)) {
                        int iZzF2 = zzF(t, j);
                        iZzw4 = zzgz.zzw(i7 << 3);
                        iZzv = zzgz.zzw(iZzF2);
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 63:
                    if (zzM(t, i7, i6)) {
                        int iZzF3 = zzF(t, j);
                        iZzw4 = zzgz.zzw(i7 << 3);
                        iZzv = zzgz.zzv(iZzF3);
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 64:
                    if (zzM(t, i7, i6)) {
                        iZzw2 = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw2 + 4;
                        i3 += iZzw8;
                    }
                    break;
                case 65:
                    if (zzM(t, i7, i6)) {
                        iZzw = zzgz.zzw(i7 << 3);
                        iZzw8 = iZzw + 8;
                        i3 += iZzw8;
                    }
                    break;
                case 66:
                    if (zzM(t, i7, i6)) {
                        int iZzF4 = zzF(t, j);
                        iZzw4 = zzgz.zzw(i7 << 3);
                        iZzv = zzgz.zzw((iZzF4 >> 31) ^ (iZzF4 + iZzF4));
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 67:
                    if (zzM(t, i7, i6)) {
                        long jZzG3 = zzG(t, j);
                        iZzw4 = zzgz.zzw(i7 << 3);
                        iZzv = zzgz.zzx((jZzG3 >> 63) ^ (jZzG3 + jZzG3));
                        i2 = iZzw4 + iZzv;
                        i3 += i2;
                    }
                    break;
                case 68:
                    if (zzM(t, i7, i6)) {
                        iZzw8 = zzgz.zzE(i7, (zzix) unsafe.getObject(t, j), zzv(i6));
                        i3 += iZzw8;
                    }
                    break;
            }
        }
        zzjw<?, ?> zzjwVar = this.zzn;
        int iZzh = i3 + zzjwVar.zzh(zzjwVar.zzd(t));
        if (!this.zzh) {
            return iZzh;
        }
        this.zzo.zzb(t);
        throw null;
    }

    private final int zzr(T t) {
        int iZzw;
        int iZzw2;
        int iZzw3;
        int iZzx;
        int iZzw4;
        int iZzv;
        int iZzw5;
        int iZzw6;
        int iZzc;
        int iZzw7;
        int iZzw8;
        int iZzu;
        int iZzw9;
        int i;
        Unsafe unsafe = zzb;
        int i2 = 0;
        for (int i3 = 0; i3 < this.zzc.length; i3 += 3) {
            int iZzA = zzA(i3);
            int iZzC = zzC(iZzA);
            int i4 = this.zzc[i3];
            long j = iZzA & 1048575;
            if (iZzC >= zzhk.DOUBLE_LIST_PACKED.zza() && iZzC <= zzhk.SINT64_LIST_PACKED.zza()) {
                int i5 = this.zzc[i3 + 2];
            }
            switch (iZzC) {
                case 0:
                    if (zzK(t, i3)) {
                        iZzw = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw + 8;
                        i2 += iZzw8;
                    }
                    break;
                case 1:
                    if (zzK(t, i3)) {
                        iZzw2 = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw2 + 4;
                        i2 += iZzw8;
                    }
                    break;
                case 2:
                    if (zzK(t, i3)) {
                        long jZzf = zzkh.zzf(t, j);
                        iZzw3 = zzgz.zzw(i4 << 3);
                        iZzx = zzgz.zzx(jZzf);
                        i2 += iZzw3 + iZzx;
                    }
                    break;
                case 3:
                    if (zzK(t, i3)) {
                        long jZzf2 = zzkh.zzf(t, j);
                        iZzw3 = zzgz.zzw(i4 << 3);
                        iZzx = zzgz.zzx(jZzf2);
                        i2 += iZzw3 + iZzx;
                    }
                    break;
                case 4:
                    if (zzK(t, i3)) {
                        int iZzd = zzkh.zzd(t, j);
                        iZzw4 = zzgz.zzw(i4 << 3);
                        iZzv = zzgz.zzv(iZzd);
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 5:
                    if (zzK(t, i3)) {
                        iZzw = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw + 8;
                        i2 += iZzw8;
                    }
                    break;
                case 6:
                    if (zzK(t, i3)) {
                        iZzw2 = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw2 + 4;
                        i2 += iZzw8;
                    }
                    break;
                case 7:
                    if (zzK(t, i3)) {
                        iZzw5 = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw5 + 1;
                        i2 += iZzw8;
                    }
                    break;
                case 8:
                    if (zzK(t, i3)) {
                        Object objZzn = zzkh.zzn(t, j);
                        if (objZzn instanceof zzgs) {
                            iZzw6 = zzgz.zzw(i4 << 3);
                            iZzc = ((zzgs) objZzn).zzc();
                            iZzw7 = zzgz.zzw(iZzc);
                            i = iZzw6 + iZzw7 + iZzc;
                            i2 += i;
                        } else {
                            iZzw4 = zzgz.zzw(i4 << 3);
                            iZzv = zzgz.zzy((String) objZzn);
                            i = iZzw4 + iZzv;
                            i2 += i;
                        }
                    }
                    break;
                case 9:
                    if (zzK(t, i3)) {
                        iZzw8 = zzjk.zzw(i4, zzkh.zzn(t, j), zzv(i3));
                        i2 += iZzw8;
                    }
                    break;
                case 10:
                    if (zzK(t, i3)) {
                        zzgs zzgsVar = (zzgs) zzkh.zzn(t, j);
                        iZzw6 = zzgz.zzw(i4 << 3);
                        iZzc = zzgsVar.zzc();
                        iZzw7 = zzgz.zzw(iZzc);
                        i = iZzw6 + iZzw7 + iZzc;
                        i2 += i;
                    }
                    break;
                case 11:
                    if (zzK(t, i3)) {
                        int iZzd2 = zzkh.zzd(t, j);
                        iZzw4 = zzgz.zzw(i4 << 3);
                        iZzv = zzgz.zzw(iZzd2);
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 12:
                    if (zzK(t, i3)) {
                        int iZzd3 = zzkh.zzd(t, j);
                        iZzw4 = zzgz.zzw(i4 << 3);
                        iZzv = zzgz.zzv(iZzd3);
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 13:
                    if (zzK(t, i3)) {
                        iZzw2 = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw2 + 4;
                        i2 += iZzw8;
                    }
                    break;
                case 14:
                    if (zzK(t, i3)) {
                        iZzw = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw + 8;
                        i2 += iZzw8;
                    }
                    break;
                case 15:
                    if (zzK(t, i3)) {
                        int iZzd4 = zzkh.zzd(t, j);
                        iZzw4 = zzgz.zzw(i4 << 3);
                        iZzv = zzgz.zzw((iZzd4 >> 31) ^ (iZzd4 + iZzd4));
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 16:
                    if (zzK(t, i3)) {
                        long jZzf3 = zzkh.zzf(t, j);
                        iZzw4 = zzgz.zzw(i4 << 3);
                        iZzv = zzgz.zzx((jZzf3 >> 63) ^ (jZzf3 + jZzf3));
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 17:
                    if (zzK(t, i3)) {
                        iZzw8 = zzgz.zzE(i4, (zzix) zzkh.zzn(t, j), zzv(i3));
                        i2 += iZzw8;
                    }
                    break;
                case 18:
                    iZzw8 = zzjk.zzs(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 19:
                    iZzw8 = zzjk.zzq(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 20:
                    iZzw8 = zzjk.zzc(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 21:
                    iZzw8 = zzjk.zze(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 22:
                    iZzw8 = zzjk.zzk(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 23:
                    iZzw8 = zzjk.zzs(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 24:
                    iZzw8 = zzjk.zzq(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 25:
                    iZzw8 = zzjk.zzu(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 26:
                    iZzw8 = zzjk.zzv(i4, (List) zzkh.zzn(t, j));
                    i2 += iZzw8;
                    break;
                case 27:
                    iZzw8 = zzjk.zzx(i4, (List) zzkh.zzn(t, j), zzv(i3));
                    i2 += iZzw8;
                    break;
                case 28:
                    iZzw8 = zzjk.zzy(i4, (List) zzkh.zzn(t, j));
                    i2 += iZzw8;
                    break;
                case 29:
                    iZzw8 = zzjk.zzm(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 30:
                    iZzw8 = zzjk.zzi(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 31:
                    iZzw8 = zzjk.zzq(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 32:
                    iZzw8 = zzjk.zzs(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 33:
                    iZzw8 = zzjk.zzo(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 34:
                    iZzw8 = zzjk.zzg(i4, (List) zzkh.zzn(t, j), false);
                    i2 += iZzw8;
                    break;
                case 35:
                    iZzv = zzjk.zzr((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 36:
                    iZzv = zzjk.zzp((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 37:
                    iZzv = zzjk.zzb((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 38:
                    iZzv = zzjk.zzd((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 39:
                    iZzv = zzjk.zzj((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 40:
                    iZzv = zzjk.zzr((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 41:
                    iZzv = zzjk.zzp((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 42:
                    iZzv = zzjk.zzt((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 43:
                    iZzv = zzjk.zzl((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 44:
                    iZzv = zzjk.zzh((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 45:
                    iZzv = zzjk.zzp((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 46:
                    iZzv = zzjk.zzr((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 47:
                    iZzv = zzjk.zzn((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 48:
                    iZzv = zzjk.zzf((List) unsafe.getObject(t, j));
                    if (iZzv > 0) {
                        iZzu = zzgz.zzu(i4);
                        iZzw9 = zzgz.zzw(iZzv);
                        iZzw4 = iZzu + iZzw9;
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 49:
                    iZzw8 = zzjk.zzz(i4, (List) zzkh.zzn(t, j), zzv(i3));
                    i2 += iZzw8;
                    break;
                case 50:
                    zzis.zza(i4, zzkh.zzn(t, j), zzw(i3));
                    break;
                case 51:
                    if (zzM(t, i4, i3)) {
                        iZzw = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw + 8;
                        i2 += iZzw8;
                    }
                    break;
                case 52:
                    if (zzM(t, i4, i3)) {
                        iZzw2 = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw2 + 4;
                        i2 += iZzw8;
                    }
                    break;
                case 53:
                    if (zzM(t, i4, i3)) {
                        long jZzG = zzG(t, j);
                        iZzw3 = zzgz.zzw(i4 << 3);
                        iZzx = zzgz.zzx(jZzG);
                        i2 += iZzw3 + iZzx;
                    }
                    break;
                case 54:
                    if (zzM(t, i4, i3)) {
                        long jZzG2 = zzG(t, j);
                        iZzw3 = zzgz.zzw(i4 << 3);
                        iZzx = zzgz.zzx(jZzG2);
                        i2 += iZzw3 + iZzx;
                    }
                    break;
                case 55:
                    if (zzM(t, i4, i3)) {
                        int iZzF = zzF(t, j);
                        iZzw4 = zzgz.zzw(i4 << 3);
                        iZzv = zzgz.zzv(iZzF);
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 56:
                    if (zzM(t, i4, i3)) {
                        iZzw = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw + 8;
                        i2 += iZzw8;
                    }
                    break;
                case 57:
                    if (zzM(t, i4, i3)) {
                        iZzw2 = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw2 + 4;
                        i2 += iZzw8;
                    }
                    break;
                case 58:
                    if (zzM(t, i4, i3)) {
                        iZzw5 = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw5 + 1;
                        i2 += iZzw8;
                    }
                    break;
                case 59:
                    if (zzM(t, i4, i3)) {
                        Object objZzn2 = zzkh.zzn(t, j);
                        if (objZzn2 instanceof zzgs) {
                            iZzw6 = zzgz.zzw(i4 << 3);
                            iZzc = ((zzgs) objZzn2).zzc();
                            iZzw7 = zzgz.zzw(iZzc);
                            i = iZzw6 + iZzw7 + iZzc;
                            i2 += i;
                        } else {
                            iZzw4 = zzgz.zzw(i4 << 3);
                            iZzv = zzgz.zzy((String) objZzn2);
                            i = iZzw4 + iZzv;
                            i2 += i;
                        }
                    }
                    break;
                case 60:
                    if (zzM(t, i4, i3)) {
                        iZzw8 = zzjk.zzw(i4, zzkh.zzn(t, j), zzv(i3));
                        i2 += iZzw8;
                    }
                    break;
                case 61:
                    if (zzM(t, i4, i3)) {
                        zzgs zzgsVar2 = (zzgs) zzkh.zzn(t, j);
                        iZzw6 = zzgz.zzw(i4 << 3);
                        iZzc = zzgsVar2.zzc();
                        iZzw7 = zzgz.zzw(iZzc);
                        i = iZzw6 + iZzw7 + iZzc;
                        i2 += i;
                    }
                    break;
                case 62:
                    if (zzM(t, i4, i3)) {
                        int iZzF2 = zzF(t, j);
                        iZzw4 = zzgz.zzw(i4 << 3);
                        iZzv = zzgz.zzw(iZzF2);
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 63:
                    if (zzM(t, i4, i3)) {
                        int iZzF3 = zzF(t, j);
                        iZzw4 = zzgz.zzw(i4 << 3);
                        iZzv = zzgz.zzv(iZzF3);
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 64:
                    if (zzM(t, i4, i3)) {
                        iZzw2 = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw2 + 4;
                        i2 += iZzw8;
                    }
                    break;
                case 65:
                    if (zzM(t, i4, i3)) {
                        iZzw = zzgz.zzw(i4 << 3);
                        iZzw8 = iZzw + 8;
                        i2 += iZzw8;
                    }
                    break;
                case 66:
                    if (zzM(t, i4, i3)) {
                        int iZzF4 = zzF(t, j);
                        iZzw4 = zzgz.zzw(i4 << 3);
                        iZzv = zzgz.zzw((iZzF4 >> 31) ^ (iZzF4 + iZzF4));
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 67:
                    if (zzM(t, i4, i3)) {
                        long jZzG3 = zzG(t, j);
                        iZzw4 = zzgz.zzw(i4 << 3);
                        iZzv = zzgz.zzx((jZzG3 >> 63) ^ (jZzG3 + jZzG3));
                        i = iZzw4 + iZzv;
                        i2 += i;
                    }
                    break;
                case 68:
                    if (zzM(t, i4, i3)) {
                        iZzw8 = zzgz.zzE(i4, (zzix) zzkh.zzn(t, j), zzv(i3));
                        i2 += iZzw8;
                    }
                    break;
            }
        }
        zzjw<?, ?> zzjwVar = this.zzn;
        return i2 + zzjwVar.zzh(zzjwVar.zzd(t));
    }

    /* JADX WARN: Multi-variable type inference failed */
    private final int zzs(T t, byte[] bArr, int i, int i2, int i3, int i4, int i5, int i6, long j, int i7, long j2, zzge zzgeVar) throws IOException {
        int i8;
        int i9;
        int i10;
        int i11;
        int iZza;
        int iZza2 = i;
        zzhz zzhzVarZze = (zzhz) zzb.getObject(t, j2);
        if (!zzhzVarZze.zza()) {
            int size = zzhzVarZze.size();
            zzhzVarZze = zzhzVarZze.zze(size == 0 ? 10 : size + size);
            zzb.putObject(t, j2, zzhzVarZze);
        }
        switch (i7) {
            case 18:
            case 35:
                if (i5 == 2) {
                    zzhb zzhbVar = (zzhb) zzhzVarZze;
                    int iZza3 = zzgf.zza(bArr, iZza2, zzgeVar);
                    int i12 = zzgeVar.zza + iZza3;
                    while (iZza3 < i12) {
                        zzhbVar.zzd(Double.longBitsToDouble(zzgf.zze(bArr, iZza3)));
                        iZza3 += 8;
                    }
                    if (iZza3 == i12) {
                        return iZza3;
                    }
                    throw zzic.zza();
                }
                if (i5 == 1) {
                    zzhb zzhbVar2 = (zzhb) zzhzVarZze;
                    zzhbVar2.zzd(Double.longBitsToDouble(zzgf.zze(bArr, i)));
                    while (true) {
                        i8 = iZza2 + 8;
                        if (i8 >= i2) {
                            break;
                        }
                        iZza2 = zzgf.zza(bArr, i8, zzgeVar);
                        if (i3 != zzgeVar.zza) {
                            break;
                        }
                        zzhbVar2.zzd(Double.longBitsToDouble(zzgf.zze(bArr, iZza2)));
                    }
                    return i8;
                }
                return iZza2;
            case 19:
            case 36:
                if (i5 == 2) {
                    zzhl zzhlVar = (zzhl) zzhzVarZze;
                    int iZza4 = zzgf.zza(bArr, iZza2, zzgeVar);
                    int i13 = zzgeVar.zza + iZza4;
                    while (iZza4 < i13) {
                        zzhlVar.zzd(Float.intBitsToFloat(zzgf.zzd(bArr, iZza4)));
                        iZza4 += 4;
                    }
                    if (iZza4 == i13) {
                        return iZza4;
                    }
                    throw zzic.zza();
                }
                if (i5 == 5) {
                    zzhl zzhlVar2 = (zzhl) zzhzVarZze;
                    zzhlVar2.zzd(Float.intBitsToFloat(zzgf.zzd(bArr, i)));
                    while (true) {
                        i9 = iZza2 + 4;
                        if (i9 >= i2) {
                            break;
                        }
                        iZza2 = zzgf.zza(bArr, i9, zzgeVar);
                        if (i3 != zzgeVar.zza) {
                            break;
                        }
                        zzhlVar2.zzd(Float.intBitsToFloat(zzgf.zzd(bArr, iZza2)));
                    }
                    return i9;
                }
                return iZza2;
            case 20:
            case 21:
            case 37:
            case 38:
                if (i5 == 2) {
                    zzim zzimVar = (zzim) zzhzVarZze;
                    int iZza5 = zzgf.zza(bArr, iZza2, zzgeVar);
                    int i14 = zzgeVar.zza + iZza5;
                    while (iZza5 < i14) {
                        iZza5 = zzgf.zzc(bArr, iZza5, zzgeVar);
                        zzimVar.zzg(zzgeVar.zzb);
                    }
                    if (iZza5 == i14) {
                        return iZza5;
                    }
                    throw zzic.zza();
                }
                if (i5 == 0) {
                    zzim zzimVar2 = (zzim) zzhzVarZze;
                    int iZzc = zzgf.zzc(bArr, iZza2, zzgeVar);
                    zzimVar2.zzg(zzgeVar.zzb);
                    while (iZzc < i2) {
                        int iZza6 = zzgf.zza(bArr, iZzc, zzgeVar);
                        if (i3 != zzgeVar.zza) {
                            break;
                        }
                        iZzc = zzgf.zzc(bArr, iZza6, zzgeVar);
                        zzimVar2.zzg(zzgeVar.zzb);
                    }
                    return iZzc;
                }
                return iZza2;
            case 22:
            case 29:
            case 39:
            case 43:
                if (i5 == 2) {
                    return zzgf.zzl(bArr, iZza2, zzhzVarZze, zzgeVar);
                }
                if (i5 == 0) {
                    return zzgf.zzk(i3, bArr, i, i2, zzhzVarZze, zzgeVar);
                }
                return iZza2;
            case 23:
            case 32:
            case 40:
            case 46:
                if (i5 == 2) {
                    zzim zzimVar3 = (zzim) zzhzVarZze;
                    int iZza7 = zzgf.zza(bArr, iZza2, zzgeVar);
                    int i15 = zzgeVar.zza + iZza7;
                    while (iZza7 < i15) {
                        zzimVar3.zzg(zzgf.zze(bArr, iZza7));
                        iZza7 += 8;
                    }
                    if (iZza7 == i15) {
                        return iZza7;
                    }
                    throw zzic.zza();
                }
                if (i5 == 1) {
                    zzim zzimVar4 = (zzim) zzhzVarZze;
                    zzimVar4.zzg(zzgf.zze(bArr, i));
                    while (true) {
                        i10 = iZza2 + 8;
                        if (i10 >= i2) {
                            break;
                        }
                        iZza2 = zzgf.zza(bArr, i10, zzgeVar);
                        if (i3 != zzgeVar.zza) {
                            break;
                        }
                        zzimVar4.zzg(zzgf.zze(bArr, iZza2));
                    }
                    return i10;
                }
                return iZza2;
            case 24:
            case 31:
            case 41:
            case 45:
                if (i5 == 2) {
                    zzht zzhtVar = (zzht) zzhzVarZze;
                    int iZza8 = zzgf.zza(bArr, iZza2, zzgeVar);
                    int i16 = zzgeVar.zza + iZza8;
                    while (iZza8 < i16) {
                        zzhtVar.zzh(zzgf.zzd(bArr, iZza8));
                        iZza8 += 4;
                    }
                    if (iZza8 == i16) {
                        return iZza8;
                    }
                    throw zzic.zza();
                }
                if (i5 == 5) {
                    zzht zzhtVar2 = (zzht) zzhzVarZze;
                    zzhtVar2.zzh(zzgf.zzd(bArr, i));
                    while (true) {
                        i11 = iZza2 + 4;
                        if (i11 >= i2) {
                            break;
                        }
                        iZza2 = zzgf.zza(bArr, i11, zzgeVar);
                        if (i3 != zzgeVar.zza) {
                            break;
                        }
                        zzhtVar2.zzh(zzgf.zzd(bArr, iZza2));
                    }
                    return i11;
                }
                return iZza2;
            case 25:
            case 42:
                if (i5 == 2) {
                    zzgg zzggVar = (zzgg) zzhzVarZze;
                    iZza = zzgf.zza(bArr, iZza2, zzgeVar);
                    int i17 = zzgeVar.zza + iZza;
                    while (iZza < i17) {
                        iZza = zzgf.zzc(bArr, iZza, zzgeVar);
                        zzggVar.zzd(zzgeVar.zzb != 0);
                    }
                    if (iZza != i17) {
                        throw zzic.zza();
                    }
                    return iZza;
                }
                if (i5 == 0) {
                    zzgg zzggVar2 = (zzgg) zzhzVarZze;
                    int iZzc2 = zzgf.zzc(bArr, iZza2, zzgeVar);
                    zzggVar2.zzd(zzgeVar.zzb != 0);
                    while (iZzc2 < i2) {
                        int iZza9 = zzgf.zza(bArr, iZzc2, zzgeVar);
                        if (i3 != zzgeVar.zza) {
                            break;
                        }
                        iZzc2 = zzgf.zzc(bArr, iZza9, zzgeVar);
                        zzggVar2.zzd(zzgeVar.zzb != 0);
                    }
                    return iZzc2;
                }
                return iZza2;
            case 26:
                if (i5 == 2) {
                    if ((j & 536870912) == 0) {
                        iZza2 = zzgf.zza(bArr, iZza2, zzgeVar);
                        int i18 = zzgeVar.zza;
                        if (i18 < 0) {
                            throw zzic.zzb();
                        }
                        if (i18 == 0) {
                            zzhzVarZze.add("");
                        } else {
                            zzhzVarZze.add(new String(bArr, iZza2, i18, zzia.zza));
                            iZza2 += i18;
                        }
                        while (true) {
                            if (iZza2 >= i2) {
                                break;
                            }
                            int iZza10 = zzgf.zza(bArr, iZza2, zzgeVar);
                            if (i3 != zzgeVar.zza) {
                                break;
                            }
                            iZza2 = zzgf.zza(bArr, iZza10, zzgeVar);
                            int i19 = zzgeVar.zza;
                            if (i19 < 0) {
                                throw zzic.zzb();
                            }
                            if (i19 == 0) {
                                zzhzVarZze.add("");
                            } else {
                                zzhzVarZze.add(new String(bArr, iZza2, i19, zzia.zza));
                                iZza2 += i19;
                            }
                        }
                    } else {
                        iZza2 = zzgf.zza(bArr, iZza2, zzgeVar);
                        int i20 = zzgeVar.zza;
                        if (i20 < 0) {
                            throw zzic.zzb();
                        }
                        if (i20 == 0) {
                            zzhzVarZze.add("");
                        } else {
                            int i21 = iZza2 + i20;
                            if (!zzkn.zzb(bArr, iZza2, i21)) {
                                throw zzic.zzf();
                            }
                            zzhzVarZze.add(new String(bArr, iZza2, i20, zzia.zza));
                            iZza2 = i21;
                        }
                        while (true) {
                            if (iZza2 < i2) {
                                int iZza11 = zzgf.zza(bArr, iZza2, zzgeVar);
                                if (i3 == zzgeVar.zza) {
                                    iZza2 = zzgf.zza(bArr, iZza11, zzgeVar);
                                    int i22 = zzgeVar.zza;
                                    if (i22 < 0) {
                                        throw zzic.zzb();
                                    }
                                    if (i22 == 0) {
                                        zzhzVarZze.add("");
                                    } else {
                                        int i23 = iZza2 + i22;
                                        if (!zzkn.zzb(bArr, iZza2, i23)) {
                                            throw zzic.zzf();
                                        }
                                        zzhzVarZze.add(new String(bArr, iZza2, i22, zzia.zza));
                                        iZza2 = i23;
                                    }
                                }
                            }
                        }
                    }
                }
                return iZza2;
            case 27:
                if (i5 == 2) {
                    return zzgf.zzm(zzv(i6), i3, bArr, i, i2, zzhzVarZze, zzgeVar);
                }
                return iZza2;
            case 28:
                if (i5 == 2) {
                    int iZza12 = zzgf.zza(bArr, iZza2, zzgeVar);
                    int i24 = zzgeVar.zza;
                    if (i24 < 0) {
                        throw zzic.zzb();
                    }
                    if (i24 > bArr.length - iZza12) {
                        throw zzic.zza();
                    }
                    if (i24 == 0) {
                        zzhzVarZze.add(zzgs.zzb);
                    } else {
                        zzhzVarZze.add(zzgs.zzj(bArr, iZza12, i24));
                        iZza12 += i24;
                    }
                    while (true) {
                        if (iZza12 >= i2) {
                            break;
                        }
                        int iZza13 = zzgf.zza(bArr, iZza12, zzgeVar);
                        if (i3 != zzgeVar.zza) {
                            break;
                        }
                        iZza12 = zzgf.zza(bArr, iZza13, zzgeVar);
                        int i25 = zzgeVar.zza;
                        if (i25 < 0) {
                            throw zzic.zzb();
                        }
                        if (i25 > bArr.length - iZza12) {
                            throw zzic.zza();
                        }
                        if (i25 == 0) {
                            zzhzVarZze.add(zzgs.zzb);
                        } else {
                            zzhzVarZze.add(zzgs.zzj(bArr, iZza12, i25));
                            iZza12 += i25;
                        }
                    }
                    return iZza12;
                }
                return iZza2;
            case 30:
            case 44:
                if (i5 != 2) {
                    if (i5 == 0) {
                        iZza = zzgf.zzk(i3, bArr, i, i2, zzhzVarZze, zzgeVar);
                    }
                    return iZza2;
                }
                iZza = zzgf.zzl(bArr, iZza2, zzhzVarZze, zzgeVar);
                zzhs zzhsVar = (zzhs) t;
                zzjx zzjxVar = zzhsVar.zzc;
                if (zzjxVar == zzjx.zza()) {
                    zzjxVar = null;
                }
                Object objZzG = zzjk.zzG(i4, zzhzVarZze, zzx(i6), zzjxVar, this.zzn);
                if (objZzG != null) {
                    zzhsVar.zzc = (zzjx) objZzG;
                    return iZza;
                }
                return iZza;
            case 33:
            case 47:
                if (i5 == 2) {
                    zzht zzhtVar3 = (zzht) zzhzVarZze;
                    int iZza14 = zzgf.zza(bArr, iZza2, zzgeVar);
                    int i26 = zzgeVar.zza + iZza14;
                    while (iZza14 < i26) {
                        iZza14 = zzgf.zza(bArr, iZza14, zzgeVar);
                        zzhtVar3.zzh(zzgv.zzb(zzgeVar.zza));
                    }
                    if (iZza14 == i26) {
                        return iZza14;
                    }
                    throw zzic.zza();
                }
                if (i5 == 0) {
                    zzht zzhtVar4 = (zzht) zzhzVarZze;
                    int iZza15 = zzgf.zza(bArr, iZza2, zzgeVar);
                    zzhtVar4.zzh(zzgv.zzb(zzgeVar.zza));
                    while (iZza15 < i2) {
                        int iZza16 = zzgf.zza(bArr, iZza15, zzgeVar);
                        if (i3 != zzgeVar.zza) {
                            break;
                        }
                        iZza15 = zzgf.zza(bArr, iZza16, zzgeVar);
                        zzhtVar4.zzh(zzgv.zzb(zzgeVar.zza));
                    }
                    return iZza15;
                }
                return iZza2;
            case 34:
            case 48:
                if (i5 == 2) {
                    zzim zzimVar5 = (zzim) zzhzVarZze;
                    int iZza17 = zzgf.zza(bArr, iZza2, zzgeVar);
                    int i27 = zzgeVar.zza + iZza17;
                    while (iZza17 < i27) {
                        iZza17 = zzgf.zzc(bArr, iZza17, zzgeVar);
                        zzimVar5.zzg(zzgv.zzc(zzgeVar.zzb));
                    }
                    if (iZza17 == i27) {
                        return iZza17;
                    }
                    throw zzic.zza();
                }
                if (i5 == 0) {
                    zzim zzimVar6 = (zzim) zzhzVarZze;
                    int iZzc3 = zzgf.zzc(bArr, iZza2, zzgeVar);
                    zzimVar6.zzg(zzgv.zzc(zzgeVar.zzb));
                    while (iZzc3 < i2) {
                        int iZza18 = zzgf.zza(bArr, iZzc3, zzgeVar);
                        if (i3 != zzgeVar.zza) {
                            break;
                        }
                        iZzc3 = zzgf.zzc(bArr, iZza18, zzgeVar);
                        zzimVar6.zzg(zzgv.zzc(zzgeVar.zzb));
                    }
                    return iZzc3;
                }
                return iZza2;
            default:
                if (i5 == 3) {
                    zzji zzjiVarZzv = zzv(i6);
                    int i28 = (i3 & (-8)) | 4;
                    int iZzj = zzgf.zzj(zzjiVarZzv, bArr, i, i2, i28, zzgeVar);
                    zzhzVarZze.add(zzgeVar.zzc);
                    while (iZzj < i2) {
                        int iZza19 = zzgf.zza(bArr, iZzj, zzgeVar);
                        if (i3 != zzgeVar.zza) {
                            break;
                        }
                        iZzj = zzgf.zzj(zzjiVarZzv, bArr, iZza19, i2, i28, zzgeVar);
                        zzhzVarZze.add(zzgeVar.zzc);
                    }
                    return iZzj;
                }
                return iZza2;
        }
    }

    private final <K, V> int zzt(T t, byte[] bArr, int i, int i2, int i3, long j, zzge zzgeVar) throws IOException {
        Unsafe unsafe = zzb;
        Object objZzw = zzw(i3);
        Object object = unsafe.getObject(t, j);
        if (!((zzir) object).zze()) {
            zzir<K, V> zzirVarZzc = zzir.zza().zzc();
            zzis.zzb(zzirVarZzc, object);
            unsafe.putObject(t, j, zzirVarZzc);
        }
        throw null;
    }

    private final int zzu(T t, byte[] bArr, int i, int i2, int i3, int i4, int i5, int i6, int i7, long j, int i8, zzge zzgeVar) throws IOException {
        Unsafe unsafe = zzb;
        long j2 = this.zzc[i8 + 2] & 1048575;
        switch (i7) {
            case 51:
                if (i5 != 1) {
                    return i;
                }
                unsafe.putObject(t, j, Double.valueOf(Double.longBitsToDouble(zzgf.zze(bArr, i))));
                unsafe.putInt(t, j2, i4);
                return i + 8;
            case 52:
                if (i5 != 5) {
                    return i;
                }
                unsafe.putObject(t, j, Float.valueOf(Float.intBitsToFloat(zzgf.zzd(bArr, i))));
                unsafe.putInt(t, j2, i4);
                return i + 4;
            case 53:
            case 54:
                if (i5 != 0) {
                    return i;
                }
                int iZzc = zzgf.zzc(bArr, i, zzgeVar);
                unsafe.putObject(t, j, Long.valueOf(zzgeVar.zzb));
                unsafe.putInt(t, j2, i4);
                return iZzc;
            case 55:
            case 62:
                if (i5 != 0) {
                    return i;
                }
                int iZza = zzgf.zza(bArr, i, zzgeVar);
                unsafe.putObject(t, j, Integer.valueOf(zzgeVar.zza));
                unsafe.putInt(t, j2, i4);
                return iZza;
            case 56:
            case 65:
                if (i5 != 1) {
                    return i;
                }
                unsafe.putObject(t, j, Long.valueOf(zzgf.zze(bArr, i)));
                unsafe.putInt(t, j2, i4);
                return i + 8;
            case 57:
            case 64:
                if (i5 != 5) {
                    return i;
                }
                unsafe.putObject(t, j, Integer.valueOf(zzgf.zzd(bArr, i)));
                unsafe.putInt(t, j2, i4);
                return i + 4;
            case 58:
                if (i5 != 0) {
                    return i;
                }
                int iZzc2 = zzgf.zzc(bArr, i, zzgeVar);
                unsafe.putObject(t, j, Boolean.valueOf(zzgeVar.zzb != 0));
                unsafe.putInt(t, j2, i4);
                return iZzc2;
            case 59:
                if (i5 != 2) {
                    return i;
                }
                int iZza2 = zzgf.zza(bArr, i, zzgeVar);
                int i9 = zzgeVar.zza;
                if (i9 == 0) {
                    unsafe.putObject(t, j, "");
                } else {
                    if ((i6 & 536870912) != 0 && !zzkn.zzb(bArr, iZza2, iZza2 + i9)) {
                        throw zzic.zzf();
                    }
                    unsafe.putObject(t, j, new String(bArr, iZza2, i9, zzia.zza));
                    iZza2 += i9;
                }
                unsafe.putInt(t, j2, i4);
                return iZza2;
            case 60:
                if (i5 != 2) {
                    return i;
                }
                int iZzi = zzgf.zzi(zzv(i8), bArr, i, i2, zzgeVar);
                Object object = unsafe.getInt(t, j2) == i4 ? unsafe.getObject(t, j) : null;
                if (object == null) {
                    unsafe.putObject(t, j, zzgeVar.zzc);
                } else {
                    unsafe.putObject(t, j, zzia.zzi(object, zzgeVar.zzc));
                }
                unsafe.putInt(t, j2, i4);
                return iZzi;
            case 61:
                if (i5 != 2) {
                    return i;
                }
                int iZzh = zzgf.zzh(bArr, i, zzgeVar);
                unsafe.putObject(t, j, zzgeVar.zzc);
                unsafe.putInt(t, j2, i4);
                return iZzh;
            case 63:
                if (i5 != 0) {
                    return i;
                }
                int iZza3 = zzgf.zza(bArr, i, zzgeVar);
                int i10 = zzgeVar.zza;
                zzhw zzhwVarZzx = zzx(i8);
                if (zzhwVarZzx == null || zzhwVarZzx.zza(i10)) {
                    unsafe.putObject(t, j, Integer.valueOf(i10));
                    unsafe.putInt(t, j2, i4);
                } else {
                    zzf(t).zzh(i3, Long.valueOf(i10));
                }
                return iZza3;
            case 66:
                if (i5 != 0) {
                    return i;
                }
                int iZza4 = zzgf.zza(bArr, i, zzgeVar);
                unsafe.putObject(t, j, Integer.valueOf(zzgv.zzb(zzgeVar.zza)));
                unsafe.putInt(t, j2, i4);
                return iZza4;
            case 67:
                if (i5 != 0) {
                    return i;
                }
                int iZzc3 = zzgf.zzc(bArr, i, zzgeVar);
                unsafe.putObject(t, j, Long.valueOf(zzgv.zzc(zzgeVar.zzb)));
                unsafe.putInt(t, j2, i4);
                return iZzc3;
            case 68:
                if (i5 != 3) {
                    return i;
                }
                int iZzj = zzgf.zzj(zzv(i8), bArr, i, i2, (i3 & (-8)) | 4, zzgeVar);
                Object object2 = unsafe.getInt(t, j2) == i4 ? unsafe.getObject(t, j) : null;
                if (object2 == null) {
                    unsafe.putObject(t, j, zzgeVar.zzc);
                } else {
                    unsafe.putObject(t, j, zzia.zzi(object2, zzgeVar.zzc));
                }
                unsafe.putInt(t, j2, i4);
                return iZzj;
            default:
                return i;
        }
    }

    private final zzji zzv(int i) {
        int i2 = i / 3;
        int i3 = i2 + i2;
        zzji zzjiVar = (zzji) this.zzd[i3];
        if (zzjiVar != null) {
            return zzjiVar;
        }
        zzji<T> zzjiVarZzb = zzjf.zza().zzb((Class) this.zzd[i3 + 1]);
        this.zzd[i3] = zzjiVarZzb;
        return zzjiVarZzb;
    }

    private final Object zzw(int i) {
        int i2 = i / 3;
        return this.zzd[i2 + i2];
    }

    private final zzhw zzx(int i) {
        int i2 = i / 3;
        return (zzhw) this.zzd[i2 + i2 + 1];
    }

    /* JADX WARN: Code duplicated, block: B:105:0x02aa A[PHI: r0 r19 r24 r25 r28
      0x02aa: PHI (r0v19 int) = (r0v14 int), (r0v17 int), (r0v21 int) binds: [B:117:0x0314, B:112:0x02f1, B:104:0x02a8] A[DONT_GENERATE, DONT_INLINE]
      0x02aa: PHI (r19v6 int) = (r19v4 int), (r19v4 int), (r19v7 int) binds: [B:117:0x0314, B:112:0x02f1, B:104:0x02a8] A[DONT_GENERATE, DONT_INLINE]
      0x02aa: PHI (r24v3 int) = (r24v1 int), (r24v1 int), (r24v4 int) binds: [B:117:0x0314, B:112:0x02f1, B:104:0x02a8] A[DONT_GENERATE, DONT_INLINE]
      0x02aa: PHI (r25v2 int) = (r25v0 int), (r25v0 int), (r25v3 int) binds: [B:117:0x0314, B:112:0x02f1, B:104:0x02a8] A[DONT_GENERATE, DONT_INLINE]
      0x02aa: PHI (r28v6 sun.misc.Unsafe) = (r28v4 sun.misc.Unsafe), (r28v4 sun.misc.Unsafe), (r28v7 sun.misc.Unsafe) binds: [B:117:0x0314, B:112:0x02f1, B:104:0x02a8] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:106:0x02be A[PHI: r0 r19 r24 r25 r28
      0x02be: PHI (r0v18 int) = (r0v14 int), (r0v17 int), (r0v21 int) binds: [B:117:0x0314, B:112:0x02f1, B:104:0x02a8] A[DONT_GENERATE, DONT_INLINE]
      0x02be: PHI (r19v5 int) = (r19v4 int), (r19v4 int), (r19v7 int) binds: [B:117:0x0314, B:112:0x02f1, B:104:0x02a8] A[DONT_GENERATE, DONT_INLINE]
      0x02be: PHI (r24v2 int) = (r24v1 int), (r24v1 int), (r24v4 int) binds: [B:117:0x0314, B:112:0x02f1, B:104:0x02a8] A[DONT_GENERATE, DONT_INLINE]
      0x02be: PHI (r25v1 int) = (r25v0 int), (r25v0 int), (r25v3 int) binds: [B:117:0x0314, B:112:0x02f1, B:104:0x02a8] A[DONT_GENERATE, DONT_INLINE]
      0x02be: PHI (r28v5 sun.misc.Unsafe) = (r28v4 sun.misc.Unsafe), (r28v4 sun.misc.Unsafe), (r28v7 sun.misc.Unsafe) binds: [B:117:0x0314, B:112:0x02f1, B:104:0x02a8] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Failed to find 'out' block for switch in B:28:0x0097. Please report as an issue. */
    private final int zzy(T t, byte[] bArr, int i, int i2, zzge zzgeVar) throws IOException {
        int i3;
        int iZzb;
        int i4;
        int i5;
        Unsafe unsafe;
        int i6;
        int i7;
        Unsafe unsafe2;
        int i8;
        int i9;
        int i10;
        int iZzc;
        int i11;
        Unsafe unsafe3;
        this = this;
        t = t;
        bArr = bArr;
        i2 = i2;
        zzgeVar = zzgeVar;
        Unsafe unsafe4 = zzb;
        int i12 = -1;
        int i13 = 1048575;
        int iZzn = i;
        int i14 = -1;
        int i15 = 0;
        int i16 = 0;
        int i17 = 1048575;
        while (iZzn < i2) {
            int i18 = iZzn + 1;
            byte b = bArr[iZzn];
            if (b < 0) {
                iZzb = zzgf.zzb(b, bArr, i18, zzgeVar);
                i3 = zzgeVar.zza;
            } else {
                i3 = b;
                iZzb = i18;
            }
            int i19 = i3 >>> 3;
            int i20 = i3 & 7;
            int iZzP = i19 > i14 ? this.zzP(i19, i15 / 3) : this.zzO(i19);
            if (iZzP == i12) {
                i4 = iZzb;
                i5 = i19;
                unsafe = unsafe4;
                i6 = 0;
            } else {
                int i21 = this.zzc[iZzP + 1];
                int iZzC = zzC(i21);
                Unsafe unsafe5 = unsafe4;
                long j = i21 & i13;
                if (iZzC <= 17) {
                    int i22 = this.zzc[iZzP + 2];
                    int i23 = 1 << (i22 >>> 20);
                    int i24 = i22 & 1048575;
                    if (i24 != i17) {
                        if (i17 != 1048575) {
                            long j2 = i17;
                            unsafe3 = unsafe5;
                            unsafe3.putInt(t, j2, i16);
                        } else {
                            unsafe3 = unsafe5;
                        }
                        if (i24 != 1048575) {
                            i16 = unsafe3.getInt(t, i24);
                        }
                        unsafe2 = unsafe3;
                        i17 = i24;
                    } else {
                        unsafe2 = unsafe5;
                    }
                    switch (iZzC) {
                        case 0:
                            i7 = iZzP;
                            i5 = i19;
                            if (i20 != 1) {
                                i4 = iZzb;
                                unsafe = unsafe2;
                                i6 = i7;
                            } else {
                                zzkh.zzm(t, j, Double.longBitsToDouble(zzgf.zze(bArr, iZzb)));
                                iZzn = iZzb + 8;
                                i16 |= i23;
                                unsafe4 = unsafe2;
                                i15 = i7;
                                i14 = i5;
                                i13 = 1048575;
                                i12 = -1;
                                i2 = i2;
                            }
                            break;
                        case 1:
                            i7 = iZzP;
                            i5 = i19;
                            if (i20 != 5) {
                                i4 = iZzb;
                                unsafe = unsafe2;
                                i6 = i7;
                            } else {
                                zzkh.zzk(t, j, Float.intBitsToFloat(zzgf.zzd(bArr, iZzb)));
                                iZzn = iZzb + 4;
                                i16 |= i23;
                                unsafe4 = unsafe2;
                                i15 = i7;
                                i14 = i5;
                                i13 = 1048575;
                                i12 = -1;
                                i2 = i2;
                            }
                            break;
                        case 2:
                        case 3:
                            i7 = iZzP;
                            i5 = i19;
                            if (i20 != 0) {
                                i4 = iZzb;
                                unsafe = unsafe2;
                                i6 = i7;
                            } else {
                                iZzc = zzgf.zzc(bArr, iZzb, zzgeVar);
                                unsafe2.putLong(t, j, zzgeVar.zzb);
                                i16 |= i23;
                                unsafe4 = unsafe2;
                                i15 = i7;
                                iZzn = iZzc;
                                i14 = i5;
                                i13 = 1048575;
                                i12 = -1;
                                i2 = i2;
                            }
                            break;
                        case 4:
                        case 11:
                            i7 = iZzP;
                            i5 = i19;
                            if (i20 != 0) {
                                i4 = iZzb;
                                unsafe = unsafe2;
                                i6 = i7;
                            } else {
                                iZzn = zzgf.zza(bArr, iZzb, zzgeVar);
                                unsafe2.putInt(t, j, zzgeVar.zza);
                                i16 |= i23;
                                unsafe4 = unsafe2;
                                i15 = i7;
                                i14 = i5;
                                i13 = 1048575;
                                i12 = -1;
                                i2 = i2;
                            }
                            break;
                        case 5:
                        case 14:
                            i7 = iZzP;
                            i5 = i19;
                            if (i20 != 1) {
                                i4 = iZzb;
                                unsafe = unsafe2;
                                i6 = i7;
                            } else {
                                unsafe2.putLong(t, j, zzgf.zze(bArr, iZzb));
                                iZzn = iZzb + 8;
                                i16 |= i23;
                                unsafe4 = unsafe2;
                                i15 = i7;
                                i14 = i5;
                                i13 = 1048575;
                                i12 = -1;
                                i2 = i2;
                            }
                            break;
                        case 6:
                        case 13:
                            i11 = i2;
                            i7 = iZzP;
                            i5 = i19;
                            if (i20 != 5) {
                                i4 = iZzb;
                                unsafe = unsafe2;
                                i6 = i7;
                            } else {
                                unsafe2.putInt(t, j, zzgf.zzd(bArr, iZzb));
                                iZzn = iZzb + 4;
                                i16 |= i23;
                                unsafe4 = unsafe2;
                                i14 = i5;
                                i13 = 1048575;
                                i12 = -1;
                                int i25 = i7;
                                i2 = i11;
                                i15 = i25;
                            }
                            break;
                        case 7:
                            i11 = i2;
                            i7 = iZzP;
                            i5 = i19;
                            if (i20 != 0) {
                                i4 = iZzb;
                                unsafe = unsafe2;
                                i6 = i7;
                            } else {
                                iZzn = zzgf.zzc(bArr, iZzb, zzgeVar);
                                zzkh.zzi(t, j, zzgeVar.zzb != 0);
                                i16 |= i23;
                                unsafe4 = unsafe2;
                                i14 = i5;
                                i13 = 1048575;
                                i12 = -1;
                                int i26 = i7;
                                i2 = i11;
                                i15 = i26;
                            }
                            break;
                        case 8:
                            i11 = i2;
                            i7 = iZzP;
                            i5 = i19;
                            if (i20 != 2) {
                                i4 = iZzb;
                                unsafe = unsafe2;
                                i6 = i7;
                            } else {
                                iZzn = (i21 & 536870912) == 0 ? zzgf.zzf(bArr, iZzb, zzgeVar) : zzgf.zzg(bArr, iZzb, zzgeVar);
                                unsafe2.putObject(t, j, zzgeVar.zzc);
                                i16 |= i23;
                                unsafe4 = unsafe2;
                                i14 = i5;
                                i13 = 1048575;
                                i12 = -1;
                                int i27 = i7;
                                i2 = i11;
                                i15 = i27;
                            }
                            break;
                        case 9:
                            i7 = iZzP;
                            i5 = i19;
                            if (i20 != 2) {
                                i4 = iZzb;
                                unsafe = unsafe2;
                                i6 = i7;
                            } else {
                                i11 = i2;
                                iZzn = zzgf.zzi(this.zzv(i7), bArr, iZzb, i11, zzgeVar);
                                Object object = unsafe2.getObject(t, j);
                                if (object == null) {
                                    unsafe2.putObject(t, j, zzgeVar.zzc);
                                } else {
                                    unsafe2.putObject(t, j, zzia.zzi(object, zzgeVar.zzc));
                                }
                                i16 |= i23;
                                unsafe4 = unsafe2;
                                i14 = i5;
                                i13 = 1048575;
                                i12 = -1;
                                int i28 = i7;
                                i2 = i11;
                                i15 = i28;
                            }
                            break;
                        case 10:
                            i7 = iZzP;
                            i5 = i19;
                            if (i20 != 2) {
                                i4 = iZzb;
                                unsafe = unsafe2;
                                i6 = i7;
                            } else {
                                iZzn = zzgf.zzh(bArr, iZzb, zzgeVar);
                                unsafe2.putObject(t, j, zzgeVar.zzc);
                                i16 |= i23;
                                unsafe4 = unsafe2;
                                i15 = i7;
                                i14 = i5;
                                i13 = 1048575;
                                i12 = -1;
                                i2 = i2;
                            }
                            break;
                        case 12:
                            i7 = iZzP;
                            i5 = i19;
                            if (i20 != 0) {
                                i4 = iZzb;
                                unsafe = unsafe2;
                                i6 = i7;
                            } else {
                                iZzn = zzgf.zza(bArr, iZzb, zzgeVar);
                                unsafe2.putInt(t, j, zzgeVar.zza);
                                i16 |= i23;
                                unsafe4 = unsafe2;
                                i15 = i7;
                                i14 = i5;
                                i13 = 1048575;
                                i12 = -1;
                                i2 = i2;
                            }
                            break;
                        case 15:
                            i7 = iZzP;
                            i5 = i19;
                            if (i20 != 0) {
                                i4 = iZzb;
                                unsafe = unsafe2;
                                i6 = i7;
                            } else {
                                iZzn = zzgf.zza(bArr, iZzb, zzgeVar);
                                unsafe2.putInt(t, j, zzgv.zzb(zzgeVar.zza));
                                i16 |= i23;
                                unsafe4 = unsafe2;
                                i15 = i7;
                                i14 = i5;
                                i13 = 1048575;
                                i12 = -1;
                                i2 = i2;
                            }
                            break;
                        case 16:
                            if (i20 != 0) {
                                i7 = iZzP;
                                i5 = i19;
                                i4 = iZzb;
                                unsafe = unsafe2;
                                i6 = i7;
                            } else {
                                iZzc = zzgf.zzc(bArr, iZzb, zzgeVar);
                                i7 = iZzP;
                                i5 = i19;
                                unsafe2.putLong(t, j, zzgv.zzc(zzgeVar.zzb));
                                i16 |= i23;
                                unsafe4 = unsafe2;
                                i15 = i7;
                                iZzn = iZzc;
                                i14 = i5;
                                i13 = 1048575;
                                i12 = -1;
                                i2 = i2;
                            }
                            break;
                        default:
                            i7 = iZzP;
                            i5 = i19;
                            i4 = iZzb;
                            unsafe = unsafe2;
                            i6 = i7;
                            break;
                    }
                } else {
                    i5 = i19;
                    i7 = iZzP;
                    unsafe2 = unsafe5;
                    if (iZzC != 27) {
                        if (iZzC <= 49) {
                            int i29 = iZzb;
                            i9 = i16;
                            i10 = i17;
                            unsafe = unsafe2;
                            i6 = i7;
                            iZzn = zzs(t, bArr, iZzb, i2, i3, i5, i20, i7, i21, iZzC, j, zzgeVar);
                            if (iZzn != i29) {
                                i15 = i6;
                                i14 = i5;
                                i16 = i9;
                                i17 = i10;
                            } else {
                                i4 = iZzn;
                                i16 = i9;
                                i17 = i10;
                            }
                        } else {
                            i8 = iZzb;
                            i9 = i16;
                            i10 = i17;
                            unsafe = unsafe2;
                            i6 = i7;
                            if (iZzC == 50) {
                                if (i20 == 2) {
                                    iZzn = zzt(t, bArr, i8, i2, i6, j, zzgeVar);
                                    if (iZzn != i8) {
                                        i15 = i6;
                                        i14 = i5;
                                        i16 = i9;
                                        i17 = i10;
                                    } else {
                                        i4 = iZzn;
                                    }
                                }
                                i16 = i9;
                                i17 = i10;
                            } else {
                                iZzn = zzu(t, bArr, i8, i2, i3, i5, i20, i21, iZzC, j, i6, zzgeVar);
                                if (iZzn != i8) {
                                    i15 = i6;
                                    i14 = i5;
                                    i16 = i9;
                                    i17 = i10;
                                } else {
                                    i4 = iZzn;
                                    i16 = i9;
                                    i17 = i10;
                                }
                            }
                        }
                        unsafe4 = unsafe;
                        i13 = 1048575;
                        i12 = -1;
                    } else if (i20 == 2) {
                        zzhz zzhzVarZze = (zzhz) unsafe2.getObject(t, j);
                        if (!zzhzVarZze.zza()) {
                            int size = zzhzVarZze.size();
                            zzhzVarZze = zzhzVarZze.zze(size == 0 ? 10 : size + size);
                            unsafe2.putObject(t, j, zzhzVarZze);
                        }
                        iZzn = zzgf.zzm(this.zzv(i7), i3, bArr, iZzb, i2, zzhzVarZze, zzgeVar);
                        i16 = i16;
                        unsafe4 = unsafe2;
                        i15 = i7;
                        i14 = i5;
                        i13 = 1048575;
                        i12 = -1;
                        i2 = i2;
                    } else {
                        i8 = iZzb;
                        i9 = i16;
                        i10 = i17;
                        unsafe = unsafe2;
                        i6 = i7;
                    }
                    i4 = i8;
                    i16 = i9;
                    i17 = i10;
                }
            }
            iZzn = zzgf.zzn(i3, bArr, i4, i2, zzf(t), zzgeVar);
            i15 = i6;
            i14 = i5;
            unsafe4 = unsafe;
            i13 = 1048575;
            i12 = -1;
        }
        int i30 = i16;
        Unsafe unsafe6 = unsafe4;
        if (i17 != 1048575) {
            unsafe6.putInt(t, i17, i30);
        }
        if (iZzn == i2) {
            return iZzn;
        }
        throw zzic.zze();
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static boolean zzz(Object obj, int i, zzji zzjiVar) {
        return zzjiVar.zzj(zzkh.zzn(obj, i & 1048575));
    }

    @Override // com.google.android.gms.internal.measurement.zzji
    public final T zza() {
        return (T) ((zzhs) this.zzg).zzl(4, null, null);
    }

    @Override // com.google.android.gms.internal.measurement.zzji
    public final boolean zzb(T t, T t2) {
        boolean zZzD;
        int length = this.zzc.length;
        for (int i = 0; i < length; i += 3) {
            int iZzA = zzA(i);
            long j = iZzA & 1048575;
            switch (zzC(iZzA)) {
                case 0:
                    if (!zzI(t, t2, i) || Double.doubleToLongBits(zzkh.zzl(t, j)) != Double.doubleToLongBits(zzkh.zzl(t2, j))) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 1:
                    if (!zzI(t, t2, i) || Float.floatToIntBits(zzkh.zzj(t, j)) != Float.floatToIntBits(zzkh.zzj(t2, j))) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 2:
                    if (!zzI(t, t2, i) || zzkh.zzf(t, j) != zzkh.zzf(t2, j)) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 3:
                    if (!zzI(t, t2, i) || zzkh.zzf(t, j) != zzkh.zzf(t2, j)) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 4:
                    if (!zzI(t, t2, i) || zzkh.zzd(t, j) != zzkh.zzd(t2, j)) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 5:
                    if (!zzI(t, t2, i) || zzkh.zzf(t, j) != zzkh.zzf(t2, j)) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 6:
                    if (!zzI(t, t2, i) || zzkh.zzd(t, j) != zzkh.zzd(t2, j)) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 7:
                    if (!zzI(t, t2, i) || zzkh.zzh(t, j) != zzkh.zzh(t2, j)) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 8:
                    if (!zzI(t, t2, i) || !zzjk.zzD(zzkh.zzn(t, j), zzkh.zzn(t2, j))) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 9:
                    if (!zzI(t, t2, i) || !zzjk.zzD(zzkh.zzn(t, j), zzkh.zzn(t2, j))) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 10:
                    if (!zzI(t, t2, i) || !zzjk.zzD(zzkh.zzn(t, j), zzkh.zzn(t2, j))) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 11:
                    if (!zzI(t, t2, i) || zzkh.zzd(t, j) != zzkh.zzd(t2, j)) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 12:
                    if (!zzI(t, t2, i) || zzkh.zzd(t, j) != zzkh.zzd(t2, j)) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 13:
                    if (!zzI(t, t2, i) || zzkh.zzd(t, j) != zzkh.zzd(t2, j)) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 14:
                    if (!zzI(t, t2, i) || zzkh.zzf(t, j) != zzkh.zzf(t2, j)) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 15:
                    if (!zzI(t, t2, i) || zzkh.zzd(t, j) != zzkh.zzd(t2, j)) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 16:
                    if (!zzI(t, t2, i) || zzkh.zzf(t, j) != zzkh.zzf(t2, j)) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 17:
                    if (!zzI(t, t2, i) || !zzjk.zzD(zzkh.zzn(t, j), zzkh.zzn(t2, j))) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                case 18:
                case 19:
                case 20:
                case 21:
                case 22:
                case 23:
                case 24:
                case 25:
                case 26:
                case 27:
                case 28:
                case 29:
                case 30:
                case 31:
                case 32:
                case 33:
                case 34:
                case 35:
                case 36:
                case 37:
                case 38:
                case 39:
                case 40:
                case 41:
                case 42:
                case 43:
                case 44:
                case 45:
                case 46:
                case 47:
                case 48:
                case 49:
                    zZzD = zzjk.zzD(zzkh.zzn(t, j), zzkh.zzn(t2, j));
                    break;
                case 50:
                    zZzD = zzjk.zzD(zzkh.zzn(t, j), zzkh.zzn(t2, j));
                    break;
                case 51:
                case 52:
                case 53:
                case 54:
                case 55:
                case 56:
                case 57:
                case 58:
                case 59:
                case 60:
                case 61:
                case 62:
                case 63:
                case 64:
                case 65:
                case 66:
                case 67:
                case 68:
                    long jZzB = zzB(i) & 1048575;
                    if (zzkh.zzd(t, jZzB) != zzkh.zzd(t2, jZzB) || !zzjk.zzD(zzkh.zzn(t, j), zzkh.zzn(t2, j))) {
                        return false;
                    }
                    continue;
                    break;
                    break;
                default:
                    continue;
                    break;
            }
            if (!zZzD) {
                return false;
            }
        }
        if (!this.zzn.zzd(t).equals(this.zzn.zzd(t2))) {
            return false;
        }
        if (!this.zzh) {
            return true;
        }
        this.zzo.zzb(t);
        this.zzo.zzb(t2);
        throw null;
    }

    @Override // com.google.android.gms.internal.measurement.zzji
    public final int zzc(T t) {
        int i;
        int iZze;
        int length = this.zzc.length;
        int i2 = 0;
        for (int i3 = 0; i3 < length; i3 += 3) {
            int iZzA = zzA(i3);
            int i4 = this.zzc[i3];
            long j = 1048575 & iZzA;
            int iHashCode = 37;
            switch (zzC(iZzA)) {
                case 0:
                    i = i2 * 53;
                    iZze = zzia.zze(Double.doubleToLongBits(zzkh.zzl(t, j)));
                    i2 = i + iZze;
                    break;
                case 1:
                    i = i2 * 53;
                    iZze = Float.floatToIntBits(zzkh.zzj(t, j));
                    i2 = i + iZze;
                    break;
                case 2:
                    i = i2 * 53;
                    iZze = zzia.zze(zzkh.zzf(t, j));
                    i2 = i + iZze;
                    break;
                case 3:
                    i = i2 * 53;
                    iZze = zzia.zze(zzkh.zzf(t, j));
                    i2 = i + iZze;
                    break;
                case 4:
                    i = i2 * 53;
                    iZze = zzkh.zzd(t, j);
                    i2 = i + iZze;
                    break;
                case 5:
                    i = i2 * 53;
                    iZze = zzia.zze(zzkh.zzf(t, j));
                    i2 = i + iZze;
                    break;
                case 6:
                    i = i2 * 53;
                    iZze = zzkh.zzd(t, j);
                    i2 = i + iZze;
                    break;
                case 7:
                    i = i2 * 53;
                    iZze = zzia.zzf(zzkh.zzh(t, j));
                    i2 = i + iZze;
                    break;
                case 8:
                    i = i2 * 53;
                    iZze = ((String) zzkh.zzn(t, j)).hashCode();
                    i2 = i + iZze;
                    break;
                case 9:
                    Object objZzn = zzkh.zzn(t, j);
                    if (objZzn != null) {
                        iHashCode = objZzn.hashCode();
                    }
                    i2 = (i2 * 53) + iHashCode;
                    break;
                case 10:
                    i = i2 * 53;
                    iZze = zzkh.zzn(t, j).hashCode();
                    i2 = i + iZze;
                    break;
                case 11:
                    i = i2 * 53;
                    iZze = zzkh.zzd(t, j);
                    i2 = i + iZze;
                    break;
                case 12:
                    i = i2 * 53;
                    iZze = zzkh.zzd(t, j);
                    i2 = i + iZze;
                    break;
                case 13:
                    i = i2 * 53;
                    iZze = zzkh.zzd(t, j);
                    i2 = i + iZze;
                    break;
                case 14:
                    i = i2 * 53;
                    iZze = zzia.zze(zzkh.zzf(t, j));
                    i2 = i + iZze;
                    break;
                case 15:
                    i = i2 * 53;
                    iZze = zzkh.zzd(t, j);
                    i2 = i + iZze;
                    break;
                case 16:
                    i = i2 * 53;
                    iZze = zzia.zze(zzkh.zzf(t, j));
                    i2 = i + iZze;
                    break;
                case 17:
                    Object objZzn2 = zzkh.zzn(t, j);
                    if (objZzn2 != null) {
                        iHashCode = objZzn2.hashCode();
                    }
                    i2 = (i2 * 53) + iHashCode;
                    break;
                case 18:
                case 19:
                case 20:
                case 21:
                case 22:
                case 23:
                case 24:
                case 25:
                case 26:
                case 27:
                case 28:
                case 29:
                case 30:
                case 31:
                case 32:
                case 33:
                case 34:
                case 35:
                case 36:
                case 37:
                case 38:
                case 39:
                case 40:
                case 41:
                case 42:
                case 43:
                case 44:
                case 45:
                case 46:
                case 47:
                case 48:
                case 49:
                    i = i2 * 53;
                    iZze = zzkh.zzn(t, j).hashCode();
                    i2 = i + iZze;
                    break;
                case 50:
                    i = i2 * 53;
                    iZze = zzkh.zzn(t, j).hashCode();
                    i2 = i + iZze;
                    break;
                case 51:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzia.zze(Double.doubleToLongBits(zzD(t, j)));
                        i2 = i + iZze;
                    }
                    break;
                case 52:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = Float.floatToIntBits(zzE(t, j));
                        i2 = i + iZze;
                    }
                    break;
                case 53:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzia.zze(zzG(t, j));
                        i2 = i + iZze;
                    }
                    break;
                case 54:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzia.zze(zzG(t, j));
                        i2 = i + iZze;
                    }
                    break;
                case 55:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzF(t, j);
                        i2 = i + iZze;
                    }
                    break;
                case 56:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzia.zze(zzG(t, j));
                        i2 = i + iZze;
                    }
                    break;
                case 57:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzF(t, j);
                        i2 = i + iZze;
                    }
                    break;
                case 58:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzia.zzf(zzH(t, j));
                        i2 = i + iZze;
                    }
                    break;
                case 59:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = ((String) zzkh.zzn(t, j)).hashCode();
                        i2 = i + iZze;
                    }
                    break;
                case 60:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzkh.zzn(t, j).hashCode();
                        i2 = i + iZze;
                    }
                    break;
                case 61:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzkh.zzn(t, j).hashCode();
                        i2 = i + iZze;
                    }
                    break;
                case 62:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzF(t, j);
                        i2 = i + iZze;
                    }
                    break;
                case 63:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzF(t, j);
                        i2 = i + iZze;
                    }
                    break;
                case 64:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzF(t, j);
                        i2 = i + iZze;
                    }
                    break;
                case 65:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzia.zze(zzG(t, j));
                        i2 = i + iZze;
                    }
                    break;
                case 66:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzF(t, j);
                        i2 = i + iZze;
                    }
                    break;
                case 67:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzia.zze(zzG(t, j));
                        i2 = i + iZze;
                    }
                    break;
                case 68:
                    if (zzM(t, i4, i3)) {
                        i = i2 * 53;
                        iZze = zzkh.zzn(t, j).hashCode();
                        i2 = i + iZze;
                    }
                    break;
            }
        }
        int iHashCode2 = (i2 * 53) + this.zzn.zzd(t).hashCode();
        if (!this.zzh) {
            return iHashCode2;
        }
        this.zzo.zzb(t);
        throw null;
    }

    @Override // com.google.android.gms.internal.measurement.zzji
    public final void zzd(T t, T t2) {
        if (t2 == null) {
            throw null;
        }
        for (int i = 0; i < this.zzc.length; i += 3) {
            int iZzA = zzA(i);
            long j = 1048575 & iZzA;
            int i2 = this.zzc[i];
            switch (zzC(iZzA)) {
                case 0:
                    if (zzK(t2, i)) {
                        zzkh.zzm(t, j, zzkh.zzl(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 1:
                    if (zzK(t2, i)) {
                        zzkh.zzk(t, j, zzkh.zzj(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 2:
                    if (zzK(t2, i)) {
                        zzkh.zzg(t, j, zzkh.zzf(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 3:
                    if (zzK(t2, i)) {
                        zzkh.zzg(t, j, zzkh.zzf(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 4:
                    if (zzK(t2, i)) {
                        zzkh.zze(t, j, zzkh.zzd(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 5:
                    if (zzK(t2, i)) {
                        zzkh.zzg(t, j, zzkh.zzf(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 6:
                    if (zzK(t2, i)) {
                        zzkh.zze(t, j, zzkh.zzd(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 7:
                    if (zzK(t2, i)) {
                        zzkh.zzi(t, j, zzkh.zzh(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 8:
                    if (zzK(t2, i)) {
                        zzkh.zzo(t, j, zzkh.zzn(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 9:
                    zzo(t, t2, i);
                    break;
                case 10:
                    if (zzK(t2, i)) {
                        zzkh.zzo(t, j, zzkh.zzn(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 11:
                    if (zzK(t2, i)) {
                        zzkh.zze(t, j, zzkh.zzd(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 12:
                    if (zzK(t2, i)) {
                        zzkh.zze(t, j, zzkh.zzd(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 13:
                    if (zzK(t2, i)) {
                        zzkh.zze(t, j, zzkh.zzd(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 14:
                    if (zzK(t2, i)) {
                        zzkh.zzg(t, j, zzkh.zzf(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 15:
                    if (zzK(t2, i)) {
                        zzkh.zze(t, j, zzkh.zzd(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 16:
                    if (zzK(t2, i)) {
                        zzkh.zzg(t, j, zzkh.zzf(t2, j));
                        zzL(t, i);
                    }
                    break;
                case 17:
                    zzo(t, t2, i);
                    break;
                case 18:
                case 19:
                case 20:
                case 21:
                case 22:
                case 23:
                case 24:
                case 25:
                case 26:
                case 27:
                case 28:
                case 29:
                case 30:
                case 31:
                case 32:
                case 33:
                case 34:
                case 35:
                case 36:
                case 37:
                case 38:
                case 39:
                case 40:
                case 41:
                case 42:
                case 43:
                case 44:
                case 45:
                case 46:
                case 47:
                case 48:
                case 49:
                    this.zzm.zzb(t, t2, j);
                    break;
                case 50:
                    zzjk.zzI(this.zzq, t, t2, j);
                    break;
                case 51:
                case 52:
                case 53:
                case 54:
                case 55:
                case 56:
                case 57:
                case 58:
                case 59:
                    if (zzM(t2, i2, i)) {
                        zzkh.zzo(t, j, zzkh.zzn(t2, j));
                        zzN(t, i2, i);
                    }
                    break;
                case 60:
                    zzp(t, t2, i);
                    break;
                case 61:
                case 62:
                case 63:
                case 64:
                case 65:
                case 66:
                case 67:
                    if (zzM(t2, i2, i)) {
                        zzkh.zzo(t, j, zzkh.zzn(t2, j));
                        zzN(t, i2, i);
                    }
                    break;
                case 68:
                    zzp(t, t2, i);
                    break;
            }
        }
        zzjk.zzF(this.zzn, t, t2);
        if (this.zzh) {
            zzjk.zzE(this.zzo, t, t2);
        }
    }

    @Override // com.google.android.gms.internal.measurement.zzji
    public final int zze(T t) {
        return this.zzi ? zzr(t) : zzq(t);
    }

    /*  JADX ERROR: Type inference failed
        jadx.core.utils.exceptions.JadxOverflowException: Type inference error: updates count limit reached with updateSeq = 11641. Try increasing type updates limit count.
        	at jadx.core.utils.ErrorsCounter.addError(ErrorsCounter.java:59)
        	at jadx.core.utils.ErrorsCounter.error(ErrorsCounter.java:31)
        	at jadx.core.dex.attributes.nodes.NotificationAttrNode.addError(NotificationAttrNode.java:19)
        	at jadx.core.dex.visitors.typeinference.TypeInferenceVisitor.visit(TypeInferenceVisitor.java:79)
        */
    final int zzg(T r29, byte[] r30, int r31, int r32, int r33, com.google.android.gms.internal.measurement.zzge r34) throws java.io.IOException {
        /*
            Method dump skipped, instruction units count: 1164
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.google.android.gms.internal.measurement.zzja.zzg(java.lang.Object, byte[], int, int, int, com.google.android.gms.internal.measurement.zzge):int");
    }

    @Override // com.google.android.gms.internal.measurement.zzji
    public final void zzh(T t, byte[] bArr, int i, int i2, zzge zzgeVar) throws IOException {
        if (this.zzi) {
            zzy(t, bArr, i, i2, zzgeVar);
        } else {
            zzg(t, bArr, i, i2, 0, zzgeVar);
        }
    }

    @Override // com.google.android.gms.internal.measurement.zzji
    public final void zzi(T t) {
        int i;
        int i2 = this.zzk;
        while (true) {
            i = this.zzl;
            if (i2 >= i) {
                break;
            }
            long jZzA = zzA(this.zzj[i2]) & 1048575;
            Object objZzn = zzkh.zzn(t, jZzA);
            if (objZzn != null) {
                ((zzir) objZzn).zzd();
                zzkh.zzo(t, jZzA, objZzn);
            }
            i2++;
        }
        int length = this.zzj.length;
        while (i < length) {
            this.zzm.zza(t, this.zzj[i]);
            i++;
        }
        this.zzn.zze(t);
        if (this.zzh) {
            this.zzo.zzc(t);
        }
    }

    /* JADX WARN: Code duplicated, block: B:42:0x00a0  */
    /* JADX WARN: Code duplicated, block: B:44:0x00af  */
    /* JADX WARN: Code duplicated, block: B:47:0x00ba  */
    /* JADX WARN: Code duplicated, block: B:50:0x00c5 A[LOOP:1: B:45:0x00b4->B:50:0x00c5, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:67:0x00c4 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:71:0x00e3 A[SYNTHETIC] */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // com.google.android.gms.internal.measurement.zzji
    public final boolean zzj(T t) {
        int i;
        int i2;
        List list;
        zzji zzjiVarZzv;
        int i3;
        int i4 = 1048575;
        int i5 = 0;
        int i6 = 0;
        while (i6 < this.zzk) {
            int i7 = this.zzj[i6];
            int i8 = this.zzc[i7];
            int iZzA = zzA(i7);
            int i9 = this.zzc[i7 + 2];
            int i10 = i9 & 1048575;
            int i11 = 1 << (i9 >>> 20);
            if (i10 != i4) {
                if (i10 != 1048575) {
                    i5 = zzb.getInt(t, i10);
                }
                i2 = i5;
                i = i10;
            } else {
                i = i4;
                i2 = i5;
            }
            if ((268435456 & iZzA) != 0 && !zzJ(t, i7, i, i2, i11)) {
                return false;
            }
            int iZzC = zzC(iZzA);
            if (iZzC == 9 || iZzC == 17) {
                if (zzJ(t, i7, i, i2, i11) && !zzz(t, iZzA, zzv(i7))) {
                    return false;
                }
            } else if (iZzC == 27) {
                list = (List) zzkh.zzn(t, iZzA & 1048575);
                if (list.isEmpty()) {
                    continue;
                } else {
                    zzjiVarZzv = zzv(i7);
                    for (i3 = 0; i3 < list.size(); i3++) {
                        if (!zzjiVarZzv.zzj(list.get(i3))) {
                            return false;
                        }
                    }
                }
            } else if (iZzC == 60 || iZzC == 68) {
                if (zzM(t, i8, i7) && !zzz(t, iZzA, zzv(i7))) {
                    return false;
                }
            } else if (iZzC == 49) {
                list = (List) zzkh.zzn(t, iZzA & 1048575);
                if (list.isEmpty()) {
                    zzjiVarZzv = zzv(i7);
                    while (i3 < list.size()) {
                        if (!zzjiVarZzv.zzj(list.get(i3))) {
                            return false;
                        }
                    }
                } else {
                    continue;
                }
            } else if (iZzC == 50 && !((zzir) zzkh.zzn(t, iZzA & 1048575)).isEmpty()) {
                throw null;
            }
            i6++;
            i4 = i;
            i5 = i2;
        }
        if (!this.zzh) {
            return true;
        }
        this.zzo.zzb(t);
        throw null;
    }

    @Override // com.google.android.gms.internal.measurement.zzji
    public final void zzm(T t, zzha zzhaVar) throws IOException {
        if (!this.zzi) {
            zzR(t, zzhaVar);
            return;
        }
        if (this.zzh) {
            this.zzo.zzb(t);
            throw null;
        }
        int length = this.zzc.length;
        for (int i = 0; i < length; i += 3) {
            int iZzA = zzA(i);
            int i2 = this.zzc[i];
            switch (zzC(iZzA)) {
                case 0:
                    if (zzK(t, i)) {
                        zzhaVar.zzf(i2, zzkh.zzl(t, iZzA & 1048575));
                    }
                    break;
                case 1:
                    if (zzK(t, i)) {
                        zzhaVar.zze(i2, zzkh.zzj(t, iZzA & 1048575));
                    }
                    break;
                case 2:
                    if (zzK(t, i)) {
                        zzhaVar.zzc(i2, zzkh.zzf(t, iZzA & 1048575));
                    }
                    break;
                case 3:
                    if (zzK(t, i)) {
                        zzhaVar.zzh(i2, zzkh.zzf(t, iZzA & 1048575));
                    }
                    break;
                case 4:
                    if (zzK(t, i)) {
                        zzhaVar.zzi(i2, zzkh.zzd(t, iZzA & 1048575));
                    }
                    break;
                case 5:
                    if (zzK(t, i)) {
                        zzhaVar.zzj(i2, zzkh.zzf(t, iZzA & 1048575));
                    }
                    break;
                case 6:
                    if (zzK(t, i)) {
                        zzhaVar.zzk(i2, zzkh.zzd(t, iZzA & 1048575));
                    }
                    break;
                case 7:
                    if (zzK(t, i)) {
                        zzhaVar.zzl(i2, zzkh.zzh(t, iZzA & 1048575));
                    }
                    break;
                case 8:
                    if (zzK(t, i)) {
                        zzT(i2, zzkh.zzn(t, iZzA & 1048575), zzhaVar);
                    }
                    break;
                case 9:
                    if (zzK(t, i)) {
                        zzhaVar.zzr(i2, zzkh.zzn(t, iZzA & 1048575), zzv(i));
                    }
                    break;
                case 10:
                    if (zzK(t, i)) {
                        zzhaVar.zzn(i2, (zzgs) zzkh.zzn(t, iZzA & 1048575));
                    }
                    break;
                case 11:
                    if (zzK(t, i)) {
                        zzhaVar.zzo(i2, zzkh.zzd(t, iZzA & 1048575));
                    }
                    break;
                case 12:
                    if (zzK(t, i)) {
                        zzhaVar.zzg(i2, zzkh.zzd(t, iZzA & 1048575));
                    }
                    break;
                case 13:
                    if (zzK(t, i)) {
                        zzhaVar.zzb(i2, zzkh.zzd(t, iZzA & 1048575));
                    }
                    break;
                case 14:
                    if (zzK(t, i)) {
                        zzhaVar.zzd(i2, zzkh.zzf(t, iZzA & 1048575));
                    }
                    break;
                case 15:
                    if (zzK(t, i)) {
                        zzhaVar.zzp(i2, zzkh.zzd(t, iZzA & 1048575));
                    }
                    break;
                case 16:
                    if (zzK(t, i)) {
                        zzhaVar.zzq(i2, zzkh.zzf(t, iZzA & 1048575));
                    }
                    break;
                case 17:
                    if (zzK(t, i)) {
                        zzhaVar.zzs(i2, zzkh.zzn(t, iZzA & 1048575), zzv(i));
                    }
                    break;
                case 18:
                    zzjk.zzJ(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 19:
                    zzjk.zzK(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 20:
                    zzjk.zzL(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 21:
                    zzjk.zzM(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 22:
                    zzjk.zzQ(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 23:
                    zzjk.zzO(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 24:
                    zzjk.zzT(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 25:
                    zzjk.zzW(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 26:
                    zzjk.zzX(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar);
                    break;
                case 27:
                    zzjk.zzZ(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, zzv(i));
                    break;
                case 28:
                    zzjk.zzY(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar);
                    break;
                case 29:
                    zzjk.zzR(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 30:
                    zzjk.zzV(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 31:
                    zzjk.zzU(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 32:
                    zzjk.zzP(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 33:
                    zzjk.zzS(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 34:
                    zzjk.zzN(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, false);
                    break;
                case 35:
                    zzjk.zzJ(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 36:
                    zzjk.zzK(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 37:
                    zzjk.zzL(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 38:
                    zzjk.zzM(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 39:
                    zzjk.zzQ(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 40:
                    zzjk.zzO(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 41:
                    zzjk.zzT(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 42:
                    zzjk.zzW(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 43:
                    zzjk.zzR(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 44:
                    zzjk.zzV(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 45:
                    zzjk.zzU(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 46:
                    zzjk.zzP(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 47:
                    zzjk.zzS(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 48:
                    zzjk.zzN(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, true);
                    break;
                case 49:
                    zzjk.zzaa(this.zzc[i], (List) zzkh.zzn(t, iZzA & 1048575), zzhaVar, zzv(i));
                    break;
                case 50:
                    zzS(zzhaVar, i2, zzkh.zzn(t, iZzA & 1048575), i);
                    break;
                case 51:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzf(i2, zzD(t, iZzA & 1048575));
                    }
                    break;
                case 52:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zze(i2, zzE(t, iZzA & 1048575));
                    }
                    break;
                case 53:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzc(i2, zzG(t, iZzA & 1048575));
                    }
                    break;
                case 54:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzh(i2, zzG(t, iZzA & 1048575));
                    }
                    break;
                case 55:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzi(i2, zzF(t, iZzA & 1048575));
                    }
                    break;
                case 56:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzj(i2, zzG(t, iZzA & 1048575));
                    }
                    break;
                case 57:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzk(i2, zzF(t, iZzA & 1048575));
                    }
                    break;
                case 58:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzl(i2, zzH(t, iZzA & 1048575));
                    }
                    break;
                case 59:
                    if (zzM(t, i2, i)) {
                        zzT(i2, zzkh.zzn(t, iZzA & 1048575), zzhaVar);
                    }
                    break;
                case 60:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzr(i2, zzkh.zzn(t, iZzA & 1048575), zzv(i));
                    }
                    break;
                case 61:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzn(i2, (zzgs) zzkh.zzn(t, iZzA & 1048575));
                    }
                    break;
                case 62:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzo(i2, zzF(t, iZzA & 1048575));
                    }
                    break;
                case 63:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzg(i2, zzF(t, iZzA & 1048575));
                    }
                    break;
                case 64:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzb(i2, zzF(t, iZzA & 1048575));
                    }
                    break;
                case 65:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzd(i2, zzG(t, iZzA & 1048575));
                    }
                    break;
                case 66:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzp(i2, zzF(t, iZzA & 1048575));
                    }
                    break;
                case 67:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzq(i2, zzG(t, iZzA & 1048575));
                    }
                    break;
                case 68:
                    if (zzM(t, i2, i)) {
                        zzhaVar.zzs(i2, zzkh.zzn(t, iZzA & 1048575), zzv(i));
                    }
                    break;
            }
        }
        zzjw<?, ?> zzjwVar = this.zzn;
        zzjwVar.zzi(zzjwVar.zzd(t), zzhaVar);
    }
}
