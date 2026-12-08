package com.google.android.gms.measurement.internal;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.util.Log;
import androidx.collection.ArrayMap;
import com.google.android.gms.common.internal.Preconditions;
import com.google.android.gms.internal.measurement.zzlo;
import java.io.IOException;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzy extends zzjv {
    private String zzb;
    private Set<Integer> zzc;
    private Map<Integer, zzt> zzd;
    private Long zze;
    private Long zzf;

    zzy(zzkd zzkdVar) {
        super(zzkdVar);
    }

    private final zzt zzc(Integer num) {
        if (this.zzd.containsKey(num)) {
            return this.zzd.get(num);
        }
        zzt zztVar = new zzt(this, this.zzb, null);
        this.zzd.put(num, zztVar);
        return zztVar;
    }

    private final boolean zzd(int i, int i2) {
        zzt zztVar = this.zzd.get(Integer.valueOf(i));
        if (zztVar == null) {
            return false;
        }
        return zztVar.zze.get(i2);
    }

    @Override // com.google.android.gms.measurement.internal.zzjv
    protected final boolean zzaz() {
        return false;
    }

    /* JADX WARN: Code duplicated, block: B:101:0x027f  */
    /* JADX WARN: Code duplicated, block: B:105:0x02ae A[Catch: all -> 0x02e6, SQLiteException -> 0x02e9, LOOP:11: B:105:0x02ae->B:499:?, LOOP_START, TryCatch #4 {all -> 0x02e6, blocks: (B:103:0x02a8, B:105:0x02ae, B:107:0x02bf, B:108:0x02c7, B:112:0x02df, B:123:0x02f1), top: B:425:0x0298 }] */
    /* JADX WARN: Code duplicated, block: B:107:0x02bf A[Catch: all -> 0x02e6, SQLiteException -> 0x02e9, TryCatch #4 {all -> 0x02e6, blocks: (B:103:0x02a8, B:105:0x02ae, B:107:0x02bf, B:108:0x02c7, B:112:0x02df, B:123:0x02f1), top: B:425:0x0298 }] */
    /* JADX WARN: Code duplicated, block: B:111:0x02db A[PHI: r0 r5
      0x02db: PHI (r0v64 java.util.Map) = (r0v46 java.util.Map), (r0v66 java.util.Map), (r0v40 java.util.Map) binds: [B:124:0x0308, B:113:0x02e3, B:110:0x02d9] A[DONT_GENERATE, DONT_INLINE]
      0x02db: PHI (r5v16 android.database.Cursor) = (r5v9 android.database.Cursor), (r5v17 android.database.Cursor), (r5v17 android.database.Cursor) binds: [B:124:0x0308, B:113:0x02e3, B:110:0x02d9] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:112:0x02df A[Catch: all -> 0x02e6, SQLiteException -> 0x02e9, TRY_ENTER, TRY_LEAVE, TryCatch #4 {all -> 0x02e6, blocks: (B:103:0x02a8, B:105:0x02ae, B:107:0x02bf, B:108:0x02c7, B:112:0x02df, B:123:0x02f1), top: B:425:0x0298 }] */
    /* JADX WARN: Code duplicated, block: B:129:0x0319  */
    /* JADX WARN: Code duplicated, block: B:131:0x0335  */
    /* JADX WARN: Code duplicated, block: B:156:0x03d6  */
    /* JADX WARN: Code duplicated, block: B:158:0x03da  */
    /* JADX WARN: Code duplicated, block: B:162:0x03e5  */
    /* JADX WARN: Code duplicated, block: B:164:0x040a  */
    /* JADX WARN: Code duplicated, block: B:170:0x041f  */
    /* JADX WARN: Code duplicated, block: B:174:0x0439  */
    /* JADX WARN: Code duplicated, block: B:175:0x0442  */
    /* JADX WARN: Code duplicated, block: B:179:0x044e  */
    /* JADX WARN: Code duplicated, block: B:185:0x0463  */
    /* JADX WARN: Code duplicated, block: B:192:0x049b  */
    /* JADX WARN: Code duplicated, block: B:195:0x04a4  */
    /* JADX WARN: Code duplicated, block: B:197:0x04ae  */
    /* JADX WARN: Code duplicated, block: B:199:0x04d6  */
    /* JADX WARN: Code duplicated, block: B:200:0x04da  */
    /* JADX WARN: Code duplicated, block: B:205:0x04fd A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:229:0x0597  */
    /* JADX WARN: Code duplicated, block: B:232:0x05ab  */
    /* JADX WARN: Code duplicated, block: B:234:0x05b9  */
    /* JADX WARN: Code duplicated, block: B:236:0x05cf  */
    /* JADX WARN: Code duplicated, block: B:237:0x060e  */
    /* JADX WARN: Code duplicated, block: B:240:0x065a  */
    /* JADX WARN: Code duplicated, block: B:248:0x06a9 A[Catch: SQLiteException -> 0x0725, all -> 0x075a, LOOP:8: B:248:0x06a9->B:266:0x070c, LOOP_START, PHI: r2 r13 r29
      0x06a9: PHI (r2v48 java.lang.String) = (r2v46 java.lang.String), (r2v52 java.lang.String) binds: [B:247:0x06a7, B:266:0x070c] A[DONT_GENERATE, DONT_INLINE]
      0x06a9: PHI (r13v17 androidx.collection.ArrayMap) = (r13v10 androidx.collection.ArrayMap), (r13v20 androidx.collection.ArrayMap) binds: [B:247:0x06a7, B:266:0x070c] A[DONT_GENERATE, DONT_INLINE]
      0x06a9: PHI (r29v7 java.lang.String) = (r29v2 java.lang.String), (r29v8 java.lang.String) binds: [B:247:0x06a7, B:266:0x070c] A[DONT_GENERATE, DONT_INLINE], TRY_LEAVE, TryCatch #20 {SQLiteException -> 0x0725, blocks: (B:246:0x06a3, B:248:0x06a9, B:249:0x06ae, B:251:0x06bf), top: B:444:0x06a3 }] */
    /* JADX WARN: Code duplicated, block: B:253:0x06cf  */
    /* JADX WARN: Code duplicated, block: B:255:0x06da  */
    /* JADX WARN: Code duplicated, block: B:264:0x0706  */
    /* JADX WARN: Code duplicated, block: B:266:0x070c A[LOOP:8: B:248:0x06a9->B:266:0x070c, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:269:0x0715  */
    /* JADX WARN: Code duplicated, block: B:272:0x071f A[PHI: r0 r4 r13 r26 r28 r66
      0x071f: PHI (r0v98 java.util.Map) = (r0v100 java.util.Map), (r0v109 java.util.Map) binds: [B:288:0x0753, B:271:0x071d] A[DONT_GENERATE, DONT_INLINE]
      0x071f: PHI (r4v28 android.database.Cursor) = (r4v29 android.database.Cursor), (r4v31 android.database.Cursor) binds: [B:288:0x0753, B:271:0x071d] A[DONT_GENERATE, DONT_INLINE]
      0x071f: PHI (r13v12 java.lang.String) = (r13v13 java.lang.String), (r13v16 java.lang.String) binds: [B:288:0x0753, B:271:0x071d] A[DONT_GENERATE, DONT_INLINE]
      0x071f: PHI (r26v5 java.lang.String) = (r26v6 java.lang.String), (r26v8 java.lang.String) binds: [B:288:0x0753, B:271:0x071d] A[DONT_GENERATE, DONT_INLINE]
      0x071f: PHI (r28v7 java.lang.String) = (r28v8 java.lang.String), (r28v14 java.lang.String) binds: [B:288:0x0753, B:271:0x071d] A[DONT_GENERATE, DONT_INLINE]
      0x071f: PHI (r66v5 java.util.Iterator<com.google.android.gms.internal.measurement.zzdb>) = 
      (r66v6 java.util.Iterator<com.google.android.gms.internal.measurement.zzdb>)
      (r66v8 java.util.Iterator<com.google.android.gms.internal.measurement.zzdb>)
     binds: [B:288:0x0753, B:271:0x071d] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:296:0x0762  */
    /* JADX WARN: Code duplicated, block: B:300:0x0778  */
    /* JADX WARN: Code duplicated, block: B:306:0x07ad  */
    /* JADX WARN: Code duplicated, block: B:308:0x07da A[LOOP:10: B:304:0x07a7->B:308:0x07da, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:312:0x07f6  */
    /* JADX WARN: Code duplicated, block: B:319:0x0816  */
    /* JADX WARN: Code duplicated, block: B:322:0x0825  */
    /* JADX WARN: Code duplicated, block: B:324:0x0838  */
    /* JADX WARN: Code duplicated, block: B:328:0x087c A[Catch: SQLiteException -> 0x08dd, all -> 0x0902, LOOP:3: B:328:0x087c->B:475:?, LOOP_START, TRY_LEAVE, TryCatch #12 {SQLiteException -> 0x08dd, blocks: (B:326:0x0876, B:328:0x087c, B:329:0x0881), top: B:435:0x0876 }] */
    /* JADX WARN: Code duplicated, block: B:333:0x08a2 A[Catch: SQLiteException -> 0x08db, all -> 0x0902, TryCatch #8 {SQLiteException -> 0x08db, blocks: (B:331:0x0892, B:333:0x08a2, B:334:0x08aa, B:337:0x08c3, B:336:0x08af, B:343:0x08d1), top: B:428:0x0892 }] */
    /* JADX WARN: Code duplicated, block: B:340:0x08cb  */
    /* JADX WARN: Code duplicated, block: B:342:0x08d0  */
    /* JADX WARN: Code duplicated, block: B:345:0x08d7 A[PHI: r0 r9
      0x08d7: PHI (r0v150 java.util.Map) = (r0v152 java.util.Map), (r0v158 java.util.Map) binds: [B:355:0x08fb, B:344:0x08d5] A[DONT_GENERATE, DONT_INLINE]
      0x08d7: PHI (r9v41 android.database.Cursor) = (r9v42 android.database.Cursor), (r9v43 android.database.Cursor) binds: [B:355:0x08fb, B:344:0x08d5] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:363:0x090a  */
    /* JADX WARN: Code duplicated, block: B:367:0x0919  */
    /* JADX WARN: Code duplicated, block: B:370:0x093e  */
    /* JADX WARN: Code duplicated, block: B:373:0x094f  */
    /* JADX WARN: Code duplicated, block: B:375:0x0966  */
    /* JADX WARN: Code duplicated, block: B:377:0x097a  */
    /* JADX WARN: Code duplicated, block: B:378:0x0983  */
    /* JADX WARN: Code duplicated, block: B:382:0x09b6  */
    /* JADX WARN: Code duplicated, block: B:391:0x0a06  */
    /* JADX WARN: Code duplicated, block: B:392:0x0a0f  */
    /* JADX WARN: Code duplicated, block: B:395:0x0a1c  */
    /* JADX WARN: Code duplicated, block: B:400:0x0a42  */
    /* JADX WARN: Code duplicated, block: B:405:0x0aa4 A[Catch: SQLiteException -> 0x0ab8, TRY_LEAVE, TryCatch #25 {SQLiteException -> 0x0ab8, blocks: (B:403:0x0a9a, B:405:0x0aa4), top: B:449:0x0a9a }] */
    /* JADX WARN: Code duplicated, block: B:470:0x092f A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:477:0x0a25 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:479:0x0a1a A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:480:0x09f0 A[ADDED_TO_REGION, REMOVE, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:484:0x0acf A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:488:0x080b A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:489:0x0704 A[EDGE_INSN: B:489:0x0704->B:263:0x0704 BREAK  A[LOOP:8: B:248:0x06a9->B:266:0x070c], SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:491:0x079c A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:492:0x078e A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:496:0x07f2 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:497:0x07e8 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:502:0x03c5 A[ADDED_TO_REGION, REMOVE, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:515:0x055b A[ADDED_TO_REGION, REMOVE, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:522:0x042b A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:524:0x0419 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:527:0x046f A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:530:0x045d A[ADDED_TO_REGION, REMOVE, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:540:0x0218 A[EDGE_INSN: B:540:0x0218->B:77:0x0218 BREAK  A[LOOP:20: B:68:0x01d0->B:80:0x0220], SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:56:0x017f  */
    /* JADX WARN: Code duplicated, block: B:63:0x01bd A[Catch: SQLiteException -> 0x0228, all -> 0x0ad6, TRY_LEAVE, TryCatch #13 {SQLiteException -> 0x0228, blocks: (B:61:0x01b7, B:63:0x01bd, B:67:0x01cb, B:68:0x01d0, B:69:0x01da, B:70:0x01ea, B:72:0x01f7), top: B:436:0x01b7 }] */
    /* JADX WARN: Code duplicated, block: B:65:0x01c3  */
    /* JADX WARN: Code duplicated, block: B:67:0x01cb A[Catch: SQLiteException -> 0x0228, all -> 0x0ad6, TRY_ENTER, TryCatch #13 {SQLiteException -> 0x0228, blocks: (B:61:0x01b7, B:63:0x01bd, B:67:0x01cb, B:68:0x01d0, B:69:0x01da, B:70:0x01ea, B:72:0x01f7), top: B:436:0x01b7 }] */
    /* JADX WARN: Code duplicated, block: B:78:0x021a  */
    /* JADX WARN: Code duplicated, block: B:80:0x0220 A[LOOP:20: B:68:0x01d0->B:80:0x0220, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:96:0x025f  */
    /* JADX WARN: Code duplicated, block: B:98:0x026a  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r4v41, types: [android.database.sqlite.SQLiteDatabase] */
    /* JADX WARN: Type inference failed for: r5v0 */
    /* JADX WARN: Type inference failed for: r5v37 */
    /* JADX WARN: Type inference failed for: r5v39, types: [android.database.Cursor] */
    /* JADX WARN: Type inference failed for: r5v44, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r5v45 */
    /* JADX WARN: Type inference failed for: r5v46, types: [java.lang.String[]] */
    /* JADX WARN: Type inference failed for: r5v47 */
    /* JADX WARN: Type inference failed for: r5v48 */
    /* JADX WARN: Type inference failed for: r5v5, types: [android.database.sqlite.SQLiteDatabase] */
    /* JADX WARN: Type inference failed for: r5v6 */
    /* JADX WARN: Type inference failed for: r5v8, types: [android.database.Cursor] */
    final List<com.google.android.gms.internal.measurement.zzcx> zzb(String str, List<com.google.android.gms.internal.measurement.zzdb> list, List<com.google.android.gms.internal.measurement.zzdu> list2, Long l, Long l2) throws Throwable {
        int i;
        int i2;
        boolean z;
        ?? r5;
        Map map;
        Cursor cursor;
        Cursor cursorQuery;
        Map map2;
        Map map3;
        Iterator it;
        int iIntValue;
        com.google.android.gms.internal.measurement.zzdq zzdqVar;
        BitSet bitSet;
        BitSet bitSet2;
        ArrayMap arrayMap;
        List<com.google.android.gms.internal.measurement.zzbw> list3;
        int i3;
        String str2;
        String str3;
        Iterator<com.google.android.gms.internal.measurement.zzds> it2;
        com.google.android.gms.internal.measurement.zzds next;
        Long lValueOf;
        String str4;
        ArrayMap arrayMap2;
        Map arrayMap3;
        ?? Zze;
        Cursor cursorRawQuery;
        Iterator it3;
        com.google.android.gms.internal.measurement.zzdq zzdqVar2;
        List<Integer> list4;
        Map map4;
        Integer numValueOf;
        List arrayList;
        String str5;
        String str6;
        zzs zzsVar;
        zzu zzuVar;
        ArrayMap arrayMap4;
        Iterator<com.google.android.gms.internal.measurement.zzdb> it4;
        com.google.android.gms.internal.measurement.zzdb next2;
        com.google.android.gms.internal.measurement.zzdb zzdbVarZza;
        zzai zzaiVarZzi;
        String str7;
        String strZzd;
        zzao zzaoVarZzf;
        zzao zzaoVar;
        long j;
        String strZzd2;
        Map mapEmptyMap;
        Iterator<com.google.android.gms.internal.measurement.zzdb> it5;
        String str8;
        String str9;
        Iterator it6;
        int iIntValue2;
        Set<Integer> set;
        Integer numValueOf2;
        Iterator it7;
        boolean zZzd;
        Map map5;
        zzv zzvVar;
        String str10;
        ArrayMap arrayMap5;
        Cursor cursor2;
        Cursor cursorQuery2;
        String str11;
        Integer numValueOf3;
        List list5;
        List arrayList2;
        String str12;
        ArrayList arrayList3;
        Iterator<Integer> it8;
        zzai zzaiVarZzi2;
        String str13;
        ContentValues contentValues;
        ArrayMap arrayMap6;
        String strZzc;
        Map mapEmptyMap2;
        Iterator it9;
        int iIntValue3;
        Set<Integer> set2;
        Integer numValueOf4;
        Iterator it10;
        boolean zZzd2;
        com.google.android.gms.internal.measurement.zzcf zzcfVar;
        Integer numValueOf5;
        zzx zzxVar;
        Integer numValueOf6;
        zzai zzaiVarZzi3;
        String str14;
        ArrayMap arrayMap7;
        Cursor cursor3;
        Cursor cursorQuery3;
        Integer numValueOf7;
        List arrayList4;
        ArrayMap arrayMap8;
        int i4;
        Cursor cursorQuery4;
        List arrayList5;
        String str15 = "current_results";
        Preconditions.checkNotEmpty(str);
        Preconditions.checkNotNull(list);
        Preconditions.checkNotNull(list2);
        this.zzb = str;
        this.zzc = new HashSet();
        this.zzd = new ArrayMap();
        this.zze = l;
        this.zzf = l2;
        Iterator<com.google.android.gms.internal.measurement.zzdb> it11 = list.iterator();
        while (true) {
            i = 0;
            i2 = 1;
            if (!it11.hasNext()) {
                z = false;
                break;
            }
            if ("_s".equals(it11.next().zzd())) {
                z = true;
                break;
            }
        }
        zzlo.zzb();
        boolean zZzn = this.zzx.zzc().zzn(this.zzb, zzdw.zzaa);
        zzlo.zzb();
        boolean zZzn2 = this.zzx.zzc().zzn(this.zzb, zzdw.zzZ);
        if (z) {
            zzai zzaiVarZzi4 = this.zza.zzi();
            String str16 = this.zzb;
            zzaiVarZzi4.zzX();
            zzaiVarZzi4.zzg();
            Preconditions.checkNotEmpty(str16);
            ContentValues contentValues2 = new ContentValues();
            ?? r6 = "current_session_count";
            contentValues2.put("current_session_count", (Integer) 0);
            try {
                r6 = new String[]{str16};
                zzaiVarZzi4.zze().update("events", contentValues2, "app_id = ?", r6);
                r5 = r6;
            } catch (SQLiteException e) {
                zzaiVarZzi4.zzx.zzat().zzb().zzc("Error resetting session-scoped event counts. appId", zzei.zzl(str16), e);
                r5 = r6;
            }
        }
        Map mapEmptyMap3 = Collections.emptyMap();
        String str17 = "Failed to merge filter. appId";
        String str18 = "Database error querying filters. appId";
        String str19 = "audience_id";
        if (zZzn2 && zZzn) {
            zzai zzaiVarZzi5 = this.zza.zzi();
            String str20 = this.zzb;
            Preconditions.checkNotEmpty(str20);
            ArrayMap arrayMap9 = new ArrayMap();
            try {
                try {
                    cursorQuery4 = zzaiVarZzi5.zze().query("event_filters", new String[]{"audience_id", "data"}, "app_id=?", new String[]{str20}, null, null, null);
                    try {
                        if (cursorQuery4.moveToFirst()) {
                            while (true) {
                                try {
                                    com.google.android.gms.internal.measurement.zzbw zzbwVarZzaA = ((com.google.android.gms.internal.measurement.zzbv) zzkf.zzt(com.google.android.gms.internal.measurement.zzbw.zzn(), cursorQuery4.getBlob(i2))).zzaA();
                                    if (zzbwVarZzaA.zzg()) {
                                        Integer numValueOf8 = Integer.valueOf(cursorQuery4.getInt(i));
                                        List list6 = (List) arrayMap9.get(numValueOf8);
                                        if (list6 == null) {
                                            arrayList5 = new ArrayList();
                                            arrayMap9.put(numValueOf8, arrayList5);
                                        } else {
                                            arrayList5 = list6;
                                        }
                                        arrayList5.add(zzbwVarZzaA);
                                    }
                                } catch (IOException e2) {
                                    zzaiVarZzi5.zzx.zzat().zzb().zzc("Failed to merge filter. appId", zzei.zzl(str20), e2);
                                }
                                if (!cursorQuery4.moveToNext()) {
                                    break;
                                }
                                i = 0;
                                i2 = 1;
                            }
                            if (cursorQuery4 != null) {
                                cursorQuery4.close();
                            }
                            map = arrayMap9;
                        } else {
                            mapEmptyMap3 = Collections.emptyMap();
                            if (cursorQuery4 != null) {
                                cursorQuery4.close();
                            }
                            map = mapEmptyMap3;
                        }
                    } catch (SQLiteException e3) {
                        e = e3;
                        zzaiVarZzi5.zzx.zzat().zzb().zzc("Database error querying filters. appId", zzei.zzl(str20), e);
                        mapEmptyMap3 = Collections.emptyMap();
                        if (cursorQuery4 != null) {
                        }
                        map = mapEmptyMap3;
                        zzai zzaiVarZzi6 = this.zza.zzi();
                        String str21 = this.zzb;
                        zzaiVarZzi6.zzX();
                        zzaiVarZzi6.zzg();
                        Preconditions.checkNotEmpty(str21);
                        cursorQuery = zzaiVarZzi6.zze().query("audience_filter_values", new String[]{"audience_id", "current_results"}, "app_id=?", new String[]{str21}, null, null, null);
                        try {
                            try {
                                if (cursorQuery.moveToFirst()) {
                                    arrayMap8 = new ArrayMap();
                                    while (true) {
                                        i4 = cursorQuery.getInt(0);
                                        try {
                                            arrayMap8.put(Integer.valueOf(i4), ((com.google.android.gms.internal.measurement.zzdp) zzkf.zzt(com.google.android.gms.internal.measurement.zzdq.zzk(), cursorQuery.getBlob(1))).zzaA());
                                        } catch (IOException e4) {
                                            zzaiVarZzi6.zzx.zzat().zzb().zzd("Failed to merge filter results. appId, audienceId, error", zzei.zzl(str21), Integer.valueOf(i4), e4);
                                        }
                                        try {
                                            if (!cursorQuery.moveToNext()) {
                                                break;
                                            }
                                            arrayMap8 = arrayMap8;
                                            str19 = str19;
                                        } catch (SQLiteException e5) {
                                            e = e5;
                                            zzaiVarZzi6.zzx.zzat().zzb().zzc("Database error querying filter results. appId", zzei.zzl(str21), e);
                                            Map mapEmptyMap4 = Collections.emptyMap();
                                            if (cursorQuery != null) {
                                                cursorQuery.close();
                                            }
                                            map2 = mapEmptyMap4;
                                        }
                                    }
                                    if (cursorQuery != null) {
                                        cursorQuery.close();
                                    }
                                    map2 = arrayMap8;
                                } else {
                                    Map mapEmptyMap5 = Collections.emptyMap();
                                    if (cursorQuery != null) {
                                        cursorQuery.close();
                                    }
                                    map2 = mapEmptyMap5;
                                    str19 = "audience_id";
                                }
                            } catch (SQLiteException e6) {
                                e = e6;
                                str19 = "audience_id";
                            }
                            if (!map2.isEmpty()) {
                                HashSet hashSet = new HashSet(map2.keySet());
                                if (z) {
                                    str4 = this.zzb;
                                    Preconditions.checkNotEmpty(str4);
                                    Preconditions.checkNotNull(map2);
                                    arrayMap2 = new ArrayMap();
                                    if (!map2.isEmpty()) {
                                        zzai zzaiVarZzi7 = this.zza.zzi();
                                        zzaiVarZzi7.zzX();
                                        zzaiVarZzi7.zzg();
                                        Preconditions.checkNotEmpty(str4);
                                        arrayMap3 = new ArrayMap();
                                        Zze = zzaiVarZzi7.zze();
                                        try {
                                            try {
                                                cursorRawQuery = Zze.rawQuery("select audience_id, filter_id from event_filters where app_id = ? and session_scoped = 1 UNION select audience_id, filter_id from property_filters where app_id = ? and session_scoped = 1;", new String[]{str4, str4});
                                                try {
                                                    if (cursorRawQuery.moveToFirst()) {
                                                        do {
                                                            numValueOf = Integer.valueOf(cursorRawQuery.getInt(0));
                                                            arrayList = (List) arrayMap3.get(numValueOf);
                                                            if (arrayList == null) {
                                                                arrayList = new ArrayList();
                                                                arrayMap3.put(numValueOf, arrayList);
                                                            }
                                                            arrayList.add(Integer.valueOf(cursorRawQuery.getInt(1)));
                                                        } while (cursorRawQuery.moveToNext());
                                                        if (cursorRawQuery != null) {
                                                            cursorRawQuery.close();
                                                        }
                                                    } else {
                                                        arrayMap3 = Collections.emptyMap();
                                                        if (cursorRawQuery != null) {
                                                            cursorRawQuery.close();
                                                        }
                                                    }
                                                } catch (SQLiteException e7) {
                                                    e = e7;
                                                    zzaiVarZzi7.zzx.zzat().zzb().zzc("Database error querying scoped filters. appId", zzei.zzl(str4), e);
                                                    arrayMap3 = Collections.emptyMap();
                                                    if (cursorRawQuery != null) {
                                                    }
                                                    it3 = map2.keySet().iterator();
                                                    while (it3.hasNext()) {
                                                        int iIntValue4 = ((Integer) it3.next()).intValue();
                                                        Integer numValueOf9 = Integer.valueOf(iIntValue4);
                                                        zzdqVar2 = (com.google.android.gms.internal.measurement.zzdq) map2.get(numValueOf9);
                                                        list4 = (List) arrayMap3.get(numValueOf9);
                                                        if (list4 != null) {
                                                        }
                                                        map4 = arrayMap3;
                                                        arrayMap2.put(numValueOf9, zzdqVar2);
                                                        arrayMap3 = map4;
                                                        it3 = it3;
                                                    }
                                                    map3 = arrayMap2;
                                                    it = hashSet.iterator();
                                                    while (it.hasNext()) {
                                                        iIntValue = ((Integer) it.next()).intValue();
                                                        zzdqVar = (com.google.android.gms.internal.measurement.zzdq) map3.get(Integer.valueOf(iIntValue));
                                                        bitSet = new BitSet();
                                                        bitSet2 = new BitSet();
                                                        arrayMap = new ArrayMap();
                                                        if (zzdqVar != null) {
                                                            for (com.google.android.gms.internal.measurement.zzcz zzczVar : zzdqVar.zze()) {
                                                                if (zzczVar.zza()) {
                                                                    Integer numValueOf10 = Integer.valueOf(zzczVar.zzb());
                                                                    if (zzczVar.zzc()) {
                                                                        lValueOf = Long.valueOf(zzczVar.zzd());
                                                                    } else {
                                                                        lValueOf = null;
                                                                    }
                                                                    arrayMap.put(numValueOf10, lValueOf);
                                                                }
                                                            }
                                                        }
                                                        ArrayMap arrayMap10 = new ArrayMap();
                                                        if (zzdqVar != null) {
                                                            it2 = zzdqVar.zzh().iterator();
                                                            while (it2.hasNext()) {
                                                                next = it2.next();
                                                                if (!next.zza()) {
                                                                }
                                                            }
                                                        }
                                                        Map map6 = map3;
                                                        if (zzdqVar != null) {
                                                            i3 = 0;
                                                            while (i3 < zzdqVar.zzb() * 64) {
                                                                if (zzkf.zzm(zzdqVar.zza(), i3)) {
                                                                    str2 = str18;
                                                                    str3 = str17;
                                                                    this.zzx.zzat().zzk().zzc("Filter already evaluated. audience ID, filter ID", Integer.valueOf(iIntValue), Integer.valueOf(i3));
                                                                    bitSet2.set(i3);
                                                                    if (zzkf.zzm(zzdqVar.zzc(), i3)) {
                                                                        bitSet.set(i3);
                                                                    }
                                                                    i3++;
                                                                    str18 = str2;
                                                                    str17 = str3;
                                                                } else {
                                                                    str2 = str18;
                                                                    str3 = str17;
                                                                }
                                                                arrayMap.remove(Integer.valueOf(i3));
                                                                i3++;
                                                                str18 = str2;
                                                                str17 = str3;
                                                            }
                                                        }
                                                        String str22 = str18;
                                                        String str23 = str17;
                                                        Integer numValueOf11 = Integer.valueOf(iIntValue);
                                                        com.google.android.gms.internal.measurement.zzdq zzdqVar3 = (com.google.android.gms.internal.measurement.zzdq) map2.get(numValueOf11);
                                                        if (!zZzn2) {
                                                        }
                                                        this.zzd.put(Integer.valueOf(iIntValue), new zzt(this, this.zzb, zzdqVar3, bitSet, bitSet2, arrayMap, arrayMap10, null));
                                                        map2 = map2;
                                                        str18 = str22;
                                                        map = map;
                                                        map3 = map6;
                                                        str17 = str23;
                                                    }
                                                    String str24 = str18;
                                                    str5 = str17;
                                                    str6 = str19;
                                                    zzsVar = null;
                                                    if (!list.isEmpty()) {
                                                        zzuVar = new zzu(this, zzsVar);
                                                        arrayMap4 = new ArrayMap();
                                                        it4 = list.iterator();
                                                        while (it4.hasNext()) {
                                                            next2 = it4.next();
                                                            zzdbVarZza = zzuVar.zza(this.zzb, next2);
                                                            if (zzdbVarZza != null) {
                                                                zzaiVarZzi = this.zza.zzi();
                                                                str7 = this.zzb;
                                                                strZzd = zzdbVarZza.zzd();
                                                                zzaoVarZzf = zzaiVarZzi.zzf(str7, next2.zzd());
                                                                if (zzaoVarZzf == null) {
                                                                    zzaiVarZzi.zzx.zzat().zze().zzc("Event aggregate wasn't created during raw event logging. appId, event", zzei.zzl(str7), zzaiVarZzi.zzx.zzm().zzc(strZzd));
                                                                    zzaoVar = new zzao(str7, next2.zzd(), 1L, 1L, 1L, next2.zzf(), 0L, null, null, null, null);
                                                                } else {
                                                                    zzaoVar = new zzao(zzaoVarZzf.zza, zzaoVarZzf.zzb, zzaoVarZzf.zzc + 1, zzaoVarZzf.zzd + 1, zzaoVarZzf.zze + 1, zzaoVarZzf.zzf, zzaoVarZzf.zzg, zzaoVarZzf.zzh, zzaoVarZzf.zzi, zzaoVarZzf.zzj, zzaoVarZzf.zzk);
                                                                }
                                                                this.zza.zzi().zzh(zzaoVar);
                                                                j = zzaoVar.zzc;
                                                                strZzd2 = zzdbVarZza.zzd();
                                                                mapEmptyMap = (Map) arrayMap4.get(strZzd2);
                                                                if (mapEmptyMap == null) {
                                                                    zzai zzaiVarZzi8 = this.zza.zzi();
                                                                    str10 = this.zzb;
                                                                    zzaiVarZzi8.zzX();
                                                                    zzaiVarZzi8.zzg();
                                                                    Preconditions.checkNotEmpty(str10);
                                                                    Preconditions.checkNotEmpty(strZzd2);
                                                                    arrayMap5 = new ArrayMap();
                                                                    SQLiteDatabase sQLiteDatabaseZze = zzaiVarZzi8.zze();
                                                                    try {
                                                                        try {
                                                                            String[] strArr = new String[2];
                                                                            str11 = str6;
                                                                            try {
                                                                                strArr[0] = str11;
                                                                                strArr[1] = "data";
                                                                                it5 = it4;
                                                                                str8 = str15;
                                                                                try {
                                                                                    cursorQuery2 = sQLiteDatabaseZze.query("event_filters", strArr, "app_id=? AND event_name=?", new String[]{str10, strZzd2}, null, null, null);
                                                                                    try {
                                                                                        try {
                                                                                            if (cursorQuery2.moveToFirst()) {
                                                                                                while (true) {
                                                                                                    try {
                                                                                                        com.google.android.gms.internal.measurement.zzbw zzbwVarZzaA2 = ((com.google.android.gms.internal.measurement.zzbv) zzkf.zzt(com.google.android.gms.internal.measurement.zzbw.zzn(), cursorQuery2.getBlob(1))).zzaA();
                                                                                                        numValueOf3 = Integer.valueOf(cursorQuery2.getInt(0));
                                                                                                        list5 = (List) arrayMap5.get(numValueOf3);
                                                                                                        if (list5 == null) {
                                                                                                            str6 = str11;
                                                                                                            try {
                                                                                                                arrayList2 = new ArrayList();
                                                                                                                arrayMap5.put(numValueOf3, arrayList2);
                                                                                                            } catch (SQLiteException e8) {
                                                                                                                e = e8;
                                                                                                                str9 = str5;
                                                                                                                zzaiVarZzi8.zzx.zzat().zzb().zzc(str24, zzei.zzl(str10), e);
                                                                                                                mapEmptyMap = Collections.emptyMap();
                                                                                                                if (cursorQuery2 != null) {
                                                                                                                    cursorQuery2.close();
                                                                                                                }
                                                                                                                arrayMap4.put(strZzd2, mapEmptyMap);
                                                                                                                it6 = mapEmptyMap.keySet().iterator();
                                                                                                                while (it6.hasNext()) {
                                                                                                                    iIntValue2 = ((Integer) it6.next()).intValue();
                                                                                                                    set = this.zzc;
                                                                                                                    numValueOf2 = Integer.valueOf(iIntValue2);
                                                                                                                    if (set.contains(numValueOf2)) {
                                                                                                                        this.zzx.zzat().zzk().zzb("Skipping failed audience ID", numValueOf2);
                                                                                                                    } else {
                                                                                                                        it7 = ((List) mapEmptyMap.get(numValueOf2)).iterator();
                                                                                                                        zZzd = true;
                                                                                                                        while (true) {
                                                                                                                            if (it7.hasNext()) {
                                                                                                                                map5 = mapEmptyMap;
                                                                                                                                break;
                                                                                                                            }
                                                                                                                            com.google.android.gms.internal.measurement.zzbw zzbwVar = (com.google.android.gms.internal.measurement.zzbw) it7.next();
                                                                                                                            zzvVar = new zzv(this, this.zzb, iIntValue2, zzbwVar);
                                                                                                                            map5 = mapEmptyMap;
                                                                                                                            zZzd = zzvVar.zzd(this.zze, this.zzf, zzdbVarZza, j, zzaoVar, zzd(iIntValue2, zzbwVar.zzb()));
                                                                                                                            if (zZzd) {
                                                                                                                                this.zzc.add(Integer.valueOf(iIntValue2));
                                                                                                                                break;
                                                                                                                            }
                                                                                                                            zzc(Integer.valueOf(iIntValue2)).zza(zzvVar);
                                                                                                                            mapEmptyMap = map5;
                                                                                                                        }
                                                                                                                        if (!zZzd) {
                                                                                                                            this.zzc.add(Integer.valueOf(iIntValue2));
                                                                                                                        }
                                                                                                                        mapEmptyMap = map5;
                                                                                                                    }
                                                                                                                }
                                                                                                                it4 = it5;
                                                                                                                str5 = str9;
                                                                                                                zzuVar = zzuVar;
                                                                                                                str15 = str8;
                                                                                                            }
                                                                                                        } else {
                                                                                                            str6 = str11;
                                                                                                            arrayList2 = list5;
                                                                                                        }
                                                                                                        arrayList2.add(zzbwVarZzaA2);
                                                                                                        str9 = str5;
                                                                                                    } catch (IOException e9) {
                                                                                                        str6 = str11;
                                                                                                        str9 = str5;
                                                                                                        zzaiVarZzi8.zzx.zzat().zzb().zzc(str9, zzei.zzl(str10), e9);
                                                                                                    }
                                                                                                    try {
                                                                                                        if (!cursorQuery2.moveToNext()) {
                                                                                                            break;
                                                                                                        }
                                                                                                        str5 = str9;
                                                                                                        arrayMap5 = arrayMap5;
                                                                                                        str11 = str6;
                                                                                                    } catch (SQLiteException e10) {
                                                                                                        e = e10;
                                                                                                        zzaiVarZzi8.zzx.zzat().zzb().zzc(str24, zzei.zzl(str10), e);
                                                                                                        mapEmptyMap = Collections.emptyMap();
                                                                                                        if (cursorQuery2 != null) {
                                                                                                            cursorQuery2.close();
                                                                                                        }
                                                                                                    }
                                                                                                }
                                                                                                if (cursorQuery2 != null) {
                                                                                                    cursorQuery2.close();
                                                                                                }
                                                                                                mapEmptyMap = arrayMap5;
                                                                                            } else {
                                                                                                str6 = str11;
                                                                                                str9 = str5;
                                                                                                mapEmptyMap = Collections.emptyMap();
                                                                                                if (cursorQuery2 != null) {
                                                                                                    cursorQuery2.close();
                                                                                                }
                                                                                            }
                                                                                        } catch (SQLiteException e11) {
                                                                                            e = e11;
                                                                                            str6 = str11;
                                                                                        }
                                                                                        arrayMap4.put(strZzd2, mapEmptyMap);
                                                                                    } catch (Throwable th) {
                                                                                        th = th;
                                                                                        cursor2 = cursorQuery2;
                                                                                        if (cursor2 != null) {
                                                                                            cursor2.close();
                                                                                        }
                                                                                        throw th;
                                                                                    }
                                                                                } catch (SQLiteException e12) {
                                                                                    e = e12;
                                                                                    str6 = str11;
                                                                                    str9 = str5;
                                                                                    cursorQuery2 = null;
                                                                                    zzaiVarZzi8.zzx.zzat().zzb().zzc(str24, zzei.zzl(str10), e);
                                                                                    mapEmptyMap = Collections.emptyMap();
                                                                                    if (cursorQuery2 != null) {
                                                                                        cursorQuery2.close();
                                                                                    }
                                                                                    arrayMap4.put(strZzd2, mapEmptyMap);
                                                                                    it6 = mapEmptyMap.keySet().iterator();
                                                                                    while (it6.hasNext()) {
                                                                                        iIntValue2 = ((Integer) it6.next()).intValue();
                                                                                        set = this.zzc;
                                                                                        numValueOf2 = Integer.valueOf(iIntValue2);
                                                                                        if (set.contains(numValueOf2)) {
                                                                                            this.zzx.zzat().zzk().zzb("Skipping failed audience ID", numValueOf2);
                                                                                        } else {
                                                                                            it7 = ((List) mapEmptyMap.get(numValueOf2)).iterator();
                                                                                            zZzd = true;
                                                                                            while (true) {
                                                                                                if (it7.hasNext()) {
                                                                                                    map5 = mapEmptyMap;
                                                                                                    break;
                                                                                                }
                                                                                                com.google.android.gms.internal.measurement.zzbw zzbwVar2 = (com.google.android.gms.internal.measurement.zzbw) it7.next();
                                                                                                zzvVar = new zzv(this, this.zzb, iIntValue2, zzbwVar2);
                                                                                                map5 = mapEmptyMap;
                                                                                                zZzd = zzvVar.zzd(this.zze, this.zzf, zzdbVarZza, j, zzaoVar, zzd(iIntValue2, zzbwVar2.zzb()));
                                                                                                if (zZzd) {
                                                                                                    this.zzc.add(Integer.valueOf(iIntValue2));
                                                                                                    break;
                                                                                                }
                                                                                                zzc(Integer.valueOf(iIntValue2)).zza(zzvVar);
                                                                                                mapEmptyMap = map5;
                                                                                            }
                                                                                            if (!zZzd) {
                                                                                                this.zzc.add(Integer.valueOf(iIntValue2));
                                                                                            }
                                                                                            mapEmptyMap = map5;
                                                                                        }
                                                                                    }
                                                                                    it4 = it5;
                                                                                    str5 = str9;
                                                                                    zzuVar = zzuVar;
                                                                                    str15 = str8;
                                                                                }
                                                                            } catch (SQLiteException e13) {
                                                                                e = e13;
                                                                                str6 = str11;
                                                                                it5 = it4;
                                                                                str8 = str15;
                                                                                str9 = str5;
                                                                                cursorQuery2 = null;
                                                                                zzaiVarZzi8.zzx.zzat().zzb().zzc(str24, zzei.zzl(str10), e);
                                                                                mapEmptyMap = Collections.emptyMap();
                                                                                if (cursorQuery2 != null) {
                                                                                    cursorQuery2.close();
                                                                                }
                                                                                arrayMap4.put(strZzd2, mapEmptyMap);
                                                                                it6 = mapEmptyMap.keySet().iterator();
                                                                                while (it6.hasNext()) {
                                                                                    iIntValue2 = ((Integer) it6.next()).intValue();
                                                                                    set = this.zzc;
                                                                                    numValueOf2 = Integer.valueOf(iIntValue2);
                                                                                    if (set.contains(numValueOf2)) {
                                                                                        this.zzx.zzat().zzk().zzb("Skipping failed audience ID", numValueOf2);
                                                                                    } else {
                                                                                        it7 = ((List) mapEmptyMap.get(numValueOf2)).iterator();
                                                                                        zZzd = true;
                                                                                        while (true) {
                                                                                            if (it7.hasNext()) {
                                                                                                map5 = mapEmptyMap;
                                                                                                break;
                                                                                            }
                                                                                            com.google.android.gms.internal.measurement.zzbw zzbwVar3 = (com.google.android.gms.internal.measurement.zzbw) it7.next();
                                                                                            zzvVar = new zzv(this, this.zzb, iIntValue2, zzbwVar3);
                                                                                            map5 = mapEmptyMap;
                                                                                            zZzd = zzvVar.zzd(this.zze, this.zzf, zzdbVarZza, j, zzaoVar, zzd(iIntValue2, zzbwVar3.zzb()));
                                                                                            if (zZzd) {
                                                                                                this.zzc.add(Integer.valueOf(iIntValue2));
                                                                                                break;
                                                                                            }
                                                                                            zzc(Integer.valueOf(iIntValue2)).zza(zzvVar);
                                                                                            mapEmptyMap = map5;
                                                                                        }
                                                                                        if (!zZzd) {
                                                                                            this.zzc.add(Integer.valueOf(iIntValue2));
                                                                                        }
                                                                                        mapEmptyMap = map5;
                                                                                    }
                                                                                }
                                                                                it4 = it5;
                                                                                str5 = str9;
                                                                                zzuVar = zzuVar;
                                                                                str15 = str8;
                                                                            }
                                                                        } catch (Throwable th2) {
                                                                            th = th2;
                                                                            cursor2 = null;
                                                                        }
                                                                    } catch (SQLiteException e14) {
                                                                        e = e14;
                                                                    }
                                                                } else {
                                                                    it5 = it4;
                                                                    str8 = str15;
                                                                    str9 = str5;
                                                                }
                                                                it6 = mapEmptyMap.keySet().iterator();
                                                                while (it6.hasNext()) {
                                                                    iIntValue2 = ((Integer) it6.next()).intValue();
                                                                    set = this.zzc;
                                                                    numValueOf2 = Integer.valueOf(iIntValue2);
                                                                    if (set.contains(numValueOf2)) {
                                                                        this.zzx.zzat().zzk().zzb("Skipping failed audience ID", numValueOf2);
                                                                    } else {
                                                                        it7 = ((List) mapEmptyMap.get(numValueOf2)).iterator();
                                                                        zZzd = true;
                                                                        while (true) {
                                                                            if (it7.hasNext()) {
                                                                                map5 = mapEmptyMap;
                                                                                break;
                                                                            }
                                                                            com.google.android.gms.internal.measurement.zzbw zzbwVar4 = (com.google.android.gms.internal.measurement.zzbw) it7.next();
                                                                            zzvVar = new zzv(this, this.zzb, iIntValue2, zzbwVar4);
                                                                            map5 = mapEmptyMap;
                                                                            zZzd = zzvVar.zzd(this.zze, this.zzf, zzdbVarZza, j, zzaoVar, zzd(iIntValue2, zzbwVar4.zzb()));
                                                                            if (zZzd) {
                                                                                this.zzc.add(Integer.valueOf(iIntValue2));
                                                                                break;
                                                                            }
                                                                            zzc(Integer.valueOf(iIntValue2)).zza(zzvVar);
                                                                            mapEmptyMap = map5;
                                                                        }
                                                                        if (!zZzd) {
                                                                            this.zzc.add(Integer.valueOf(iIntValue2));
                                                                        }
                                                                        mapEmptyMap = map5;
                                                                    }
                                                                }
                                                                it4 = it5;
                                                                str5 = str9;
                                                                zzuVar = zzuVar;
                                                                str15 = str8;
                                                            }
                                                        }
                                                    }
                                                    str12 = str15;
                                                    if (!list2.isEmpty()) {
                                                        arrayMap6 = new ArrayMap();
                                                        while (r3.hasNext()) {
                                                            strZzc = zzduVar.zzc();
                                                            mapEmptyMap2 = (Map) arrayMap6.get(strZzc);
                                                            if (mapEmptyMap2 == null) {
                                                                zzaiVarZzi3 = this.zza.zzi();
                                                                str14 = this.zzb;
                                                                zzaiVarZzi3.zzX();
                                                                zzaiVarZzi3.zzg();
                                                                Preconditions.checkNotEmpty(str14);
                                                                Preconditions.checkNotEmpty(strZzc);
                                                                arrayMap7 = new ArrayMap();
                                                                try {
                                                                    cursorQuery3 = zzaiVarZzi3.zze().query("property_filters", new String[]{str6, "data"}, "app_id=? AND property_name=?", new String[]{str14, strZzc}, null, null, null);
                                                                    try {
                                                                        try {
                                                                            if (cursorQuery3.moveToFirst()) {
                                                                                do {
                                                                                    try {
                                                                                        com.google.android.gms.internal.measurement.zzcf zzcfVarZzaA = ((com.google.android.gms.internal.measurement.zzce) zzkf.zzt(com.google.android.gms.internal.measurement.zzcf.zzi(), cursorQuery3.getBlob(1))).zzaA();
                                                                                        try {
                                                                                            numValueOf7 = Integer.valueOf(cursorQuery3.getInt(0));
                                                                                            arrayList4 = (List) arrayMap7.get(numValueOf7);
                                                                                            if (arrayList4 == null) {
                                                                                                arrayList4 = new ArrayList();
                                                                                                arrayMap7.put(numValueOf7, arrayList4);
                                                                                            }
                                                                                            arrayList4.add(zzcfVarZzaA);
                                                                                        } catch (SQLiteException e15) {
                                                                                            e = e15;
                                                                                            zzaiVarZzi3.zzx.zzat().zzb().zzc(str24, zzei.zzl(str14), e);
                                                                                            mapEmptyMap2 = Collections.emptyMap();
                                                                                            if (cursorQuery3 != null) {
                                                                                                cursorQuery3.close();
                                                                                            }
                                                                                        }
                                                                                    } catch (IOException e16) {
                                                                                        zzaiVarZzi3.zzx.zzat().zzb().zzc("Failed to merge filter", zzei.zzl(str14), e16);
                                                                                    }
                                                                                } while (cursorQuery3.moveToNext());
                                                                                if (cursorQuery3 != null) {
                                                                                    cursorQuery3.close();
                                                                                }
                                                                                mapEmptyMap2 = arrayMap7;
                                                                            } else {
                                                                                mapEmptyMap2 = Collections.emptyMap();
                                                                                if (cursorQuery3 != null) {
                                                                                    cursorQuery3.close();
                                                                                }
                                                                            }
                                                                        } catch (SQLiteException e17) {
                                                                            e = e17;
                                                                        }
                                                                    } catch (Throwable th3) {
                                                                        th = th3;
                                                                        cursor3 = cursorQuery3;
                                                                        if (cursor3 != null) {
                                                                            cursor3.close();
                                                                        }
                                                                        throw th;
                                                                    }
                                                                } catch (SQLiteException e18) {
                                                                    e = e18;
                                                                    cursorQuery3 = null;
                                                                } catch (Throwable th4) {
                                                                    th = th4;
                                                                    cursor3 = null;
                                                                }
                                                                arrayMap6.put(strZzc, mapEmptyMap2);
                                                            }
                                                            it9 = mapEmptyMap2.keySet().iterator();
                                                            while (it9.hasNext()) {
                                                                iIntValue3 = ((Integer) it9.next()).intValue();
                                                                set2 = this.zzc;
                                                                numValueOf4 = Integer.valueOf(iIntValue3);
                                                                if (set2.contains(numValueOf4)) {
                                                                    this.zzx.zzat().zzk().zzb("Skipping failed audience ID", numValueOf4);
                                                                    break;
                                                                }
                                                                it10 = ((List) mapEmptyMap2.get(numValueOf4)).iterator();
                                                                zZzd2 = true;
                                                                while (true) {
                                                                    if (it10.hasNext()) {
                                                                        zzcfVar = (com.google.android.gms.internal.measurement.zzcf) it10.next();
                                                                        if (Log.isLoggable(this.zzx.zzat().zzn(), 2)) {
                                                                            zzeg zzegVarZzk = this.zzx.zzat().zzk();
                                                                            Integer numValueOf12 = Integer.valueOf(iIntValue3);
                                                                            if (zzcfVar.zza()) {
                                                                                numValueOf6 = Integer.valueOf(zzcfVar.zzb());
                                                                            } else {
                                                                                numValueOf6 = null;
                                                                            }
                                                                            zzegVarZzk.zzd("Evaluating filter. audience, filter, property", numValueOf12, numValueOf6, this.zzx.zzm().zze(zzcfVar.zzc()));
                                                                            this.zzx.zzat().zzk().zzb("Filter definition", this.zza.zzn().zzj(zzcfVar));
                                                                        }
                                                                        if (zzcfVar.zza()) {
                                                                        }
                                                                        zzeg zzegVarZze = this.zzx.zzat().zze();
                                                                        Object objZzl = zzei.zzl(this.zzb);
                                                                        if (zzcfVar.zza()) {
                                                                            numValueOf5 = Integer.valueOf(zzcfVar.zzb());
                                                                        } else {
                                                                            numValueOf5 = null;
                                                                        }
                                                                        zzegVarZze.zzc("Invalid property filter ID. appId, id", objZzl, String.valueOf(numValueOf5));
                                                                        this.zzc.add(Integer.valueOf(iIntValue3));
                                                                    }
                                                                    if (!zZzd2) {
                                                                        this.zzc.add(Integer.valueOf(iIntValue3));
                                                                    }
                                                                    zzc(Integer.valueOf(iIntValue3)).zza(zzxVar);
                                                                }
                                                            }
                                                        }
                                                    }
                                                    arrayList3 = new ArrayList();
                                                    Set<Integer> setKeySet = this.zzd.keySet();
                                                    setKeySet.removeAll(this.zzc);
                                                    it8 = setKeySet.iterator();
                                                    while (it8.hasNext()) {
                                                        int iIntValue5 = it8.next().intValue();
                                                        Map<Integer, zzt> map7 = this.zzd;
                                                        Integer numValueOf13 = Integer.valueOf(iIntValue5);
                                                        zzt zztVar = map7.get(numValueOf13);
                                                        Preconditions.checkNotNull(zztVar);
                                                        com.google.android.gms.internal.measurement.zzcx zzcxVarZzb = zztVar.zzb(iIntValue5);
                                                        arrayList3.add(zzcxVarZzb);
                                                        zzaiVarZzi2 = this.zza.zzi();
                                                        str13 = this.zzb;
                                                        com.google.android.gms.internal.measurement.zzdq zzdqVarZzc = zzcxVarZzb.zzc();
                                                        zzaiVarZzi2.zzX();
                                                        zzaiVarZzi2.zzg();
                                                        Preconditions.checkNotEmpty(str13);
                                                        Preconditions.checkNotNull(zzdqVarZzc);
                                                        byte[] bArrZzbp = zzdqVarZzc.zzbp();
                                                        contentValues = new ContentValues();
                                                        contentValues.put("app_id", str13);
                                                        String str25 = str6;
                                                        contentValues.put(str25, numValueOf13);
                                                        String str26 = str12;
                                                        contentValues.put(str26, bArrZzbp);
                                                        try {
                                                            try {
                                                                if (zzaiVarZzi2.zze().insertWithOnConflict("audience_filter_values", null, contentValues, 5) == -1) {
                                                                    zzaiVarZzi2.zzx.zzat().zzb().zzb("Failed to insert filter results (got -1). appId", zzei.zzl(str13));
                                                                }
                                                            } catch (SQLiteException e19) {
                                                                e = e19;
                                                                zzaiVarZzi2.zzx.zzat().zzb().zzc("Error storing filter results. appId", zzei.zzl(str13), e);
                                                            }
                                                        } catch (SQLiteException e20) {
                                                            e = e20;
                                                        }
                                                        str12 = str26;
                                                        str6 = str25;
                                                    }
                                                    return arrayList3;
                                                }
                                            } catch (Throwable th5) {
                                                th = th5;
                                                if (Zze != 0) {
                                                    Zze.close();
                                                }
                                                throw th;
                                            }
                                        } catch (SQLiteException e21) {
                                            e = e21;
                                            cursorRawQuery = null;
                                        } catch (Throwable th6) {
                                            th = th6;
                                            Zze = 0;
                                            if (Zze != 0) {
                                                Zze.close();
                                            }
                                            throw th;
                                        }
                                        it3 = map2.keySet().iterator();
                                        while (it3.hasNext()) {
                                            int iIntValue6 = ((Integer) it3.next()).intValue();
                                            Integer numValueOf14 = Integer.valueOf(iIntValue6);
                                            zzdqVar2 = (com.google.android.gms.internal.measurement.zzdq) map2.get(numValueOf14);
                                            list4 = (List) arrayMap3.get(numValueOf14);
                                            if (list4 != null) {
                                            }
                                            map4 = arrayMap3;
                                            arrayMap2.put(numValueOf14, zzdqVar2);
                                            arrayMap3 = map4;
                                            it3 = it3;
                                        }
                                    }
                                    map3 = arrayMap2;
                                } else {
                                    map3 = map2;
                                }
                                it = hashSet.iterator();
                                while (it.hasNext()) {
                                    iIntValue = ((Integer) it.next()).intValue();
                                    zzdqVar = (com.google.android.gms.internal.measurement.zzdq) map3.get(Integer.valueOf(iIntValue));
                                    bitSet = new BitSet();
                                    bitSet2 = new BitSet();
                                    arrayMap = new ArrayMap();
                                    if (zzdqVar != null) {
                                        while (r2.hasNext()) {
                                            if (zzczVar.zza()) {
                                                Integer numValueOf15 = Integer.valueOf(zzczVar.zzb());
                                                if (zzczVar.zzc()) {
                                                    lValueOf = Long.valueOf(zzczVar.zzd());
                                                } else {
                                                    lValueOf = null;
                                                }
                                                arrayMap.put(numValueOf15, lValueOf);
                                            }
                                        }
                                    }
                                    ArrayMap arrayMap11 = new ArrayMap();
                                    if (zzdqVar != null) {
                                        it2 = zzdqVar.zzh().iterator();
                                        while (it2.hasNext()) {
                                            next = it2.next();
                                            if (!next.zza()) {
                                            }
                                        }
                                    }
                                    Map map8 = map3;
                                    if (zzdqVar != null) {
                                        i3 = 0;
                                        while (i3 < zzdqVar.zzb() * 64) {
                                            if (zzkf.zzm(zzdqVar.zza(), i3)) {
                                                str2 = str18;
                                                str3 = str17;
                                                this.zzx.zzat().zzk().zzc("Filter already evaluated. audience ID, filter ID", Integer.valueOf(iIntValue), Integer.valueOf(i3));
                                                bitSet2.set(i3);
                                                if (zzkf.zzm(zzdqVar.zzc(), i3)) {
                                                    bitSet.set(i3);
                                                }
                                                i3++;
                                                str18 = str2;
                                                str17 = str3;
                                            } else {
                                                str2 = str18;
                                                str3 = str17;
                                            }
                                            arrayMap.remove(Integer.valueOf(i3));
                                            i3++;
                                            str18 = str2;
                                            str17 = str3;
                                        }
                                    }
                                    String str27 = str18;
                                    String str28 = str17;
                                    Integer numValueOf16 = Integer.valueOf(iIntValue);
                                    com.google.android.gms.internal.measurement.zzdq zzdqVar4 = (com.google.android.gms.internal.measurement.zzdq) map2.get(numValueOf16);
                                    if (!zZzn2) {
                                    }
                                    this.zzd.put(Integer.valueOf(iIntValue), new zzt(this, this.zzb, zzdqVar4, bitSet, bitSet2, arrayMap, arrayMap11, null));
                                    map2 = map2;
                                    str18 = str27;
                                    map = map;
                                    map3 = map8;
                                    str17 = str28;
                                }
                            }
                            String str29 = str18;
                            str5 = str17;
                            str6 = str19;
                            zzsVar = null;
                            if (!list.isEmpty()) {
                                zzuVar = new zzu(this, zzsVar);
                                arrayMap4 = new ArrayMap();
                                it4 = list.iterator();
                                while (it4.hasNext()) {
                                    next2 = it4.next();
                                    zzdbVarZza = zzuVar.zza(this.zzb, next2);
                                    if (zzdbVarZza != null) {
                                        zzaiVarZzi = this.zza.zzi();
                                        str7 = this.zzb;
                                        strZzd = zzdbVarZza.zzd();
                                        zzaoVarZzf = zzaiVarZzi.zzf(str7, next2.zzd());
                                        if (zzaoVarZzf == null) {
                                            zzaiVarZzi.zzx.zzat().zze().zzc("Event aggregate wasn't created during raw event logging. appId, event", zzei.zzl(str7), zzaiVarZzi.zzx.zzm().zzc(strZzd));
                                            zzaoVar = new zzao(str7, next2.zzd(), 1L, 1L, 1L, next2.zzf(), 0L, null, null, null, null);
                                        } else {
                                            zzaoVar = new zzao(zzaoVarZzf.zza, zzaoVarZzf.zzb, zzaoVarZzf.zzc + 1, zzaoVarZzf.zzd + 1, zzaoVarZzf.zze + 1, zzaoVarZzf.zzf, zzaoVarZzf.zzg, zzaoVarZzf.zzh, zzaoVarZzf.zzi, zzaoVarZzf.zzj, zzaoVarZzf.zzk);
                                        }
                                        this.zza.zzi().zzh(zzaoVar);
                                        j = zzaoVar.zzc;
                                        strZzd2 = zzdbVarZza.zzd();
                                        mapEmptyMap = (Map) arrayMap4.get(strZzd2);
                                        if (mapEmptyMap == null) {
                                            zzai zzaiVarZzi9 = this.zza.zzi();
                                            str10 = this.zzb;
                                            zzaiVarZzi9.zzX();
                                            zzaiVarZzi9.zzg();
                                            Preconditions.checkNotEmpty(str10);
                                            Preconditions.checkNotEmpty(strZzd2);
                                            arrayMap5 = new ArrayMap();
                                            SQLiteDatabase sQLiteDatabaseZze2 = zzaiVarZzi9.zze();
                                            String[] strArr2 = new String[2];
                                            str11 = str6;
                                            strArr2[0] = str11;
                                            strArr2[1] = "data";
                                            it5 = it4;
                                            str8 = str15;
                                            cursorQuery2 = sQLiteDatabaseZze2.query("event_filters", strArr2, "app_id=? AND event_name=?", new String[]{str10, strZzd2}, null, null, null);
                                            if (cursorQuery2.moveToFirst()) {
                                                while (true) {
                                                    com.google.android.gms.internal.measurement.zzbw zzbwVarZzaA3 = ((com.google.android.gms.internal.measurement.zzbv) zzkf.zzt(com.google.android.gms.internal.measurement.zzbw.zzn(), cursorQuery2.getBlob(1))).zzaA();
                                                    numValueOf3 = Integer.valueOf(cursorQuery2.getInt(0));
                                                    list5 = (List) arrayMap5.get(numValueOf3);
                                                    if (list5 == null) {
                                                        str6 = str11;
                                                        arrayList2 = new ArrayList();
                                                        arrayMap5.put(numValueOf3, arrayList2);
                                                    } else {
                                                        str6 = str11;
                                                        arrayList2 = list5;
                                                    }
                                                    arrayList2.add(zzbwVarZzaA3);
                                                    str9 = str5;
                                                    if (!cursorQuery2.moveToNext()) {
                                                        break;
                                                        break;
                                                    }
                                                    str5 = str9;
                                                    arrayMap5 = arrayMap5;
                                                    str11 = str6;
                                                }
                                                if (cursorQuery2 != null) {
                                                    cursorQuery2.close();
                                                }
                                                mapEmptyMap = arrayMap5;
                                            } else {
                                                str6 = str11;
                                                str9 = str5;
                                                mapEmptyMap = Collections.emptyMap();
                                                if (cursorQuery2 != null) {
                                                    cursorQuery2.close();
                                                }
                                            }
                                            arrayMap4.put(strZzd2, mapEmptyMap);
                                        } else {
                                            it5 = it4;
                                            str8 = str15;
                                            str9 = str5;
                                        }
                                        it6 = mapEmptyMap.keySet().iterator();
                                        while (it6.hasNext()) {
                                            iIntValue2 = ((Integer) it6.next()).intValue();
                                            set = this.zzc;
                                            numValueOf2 = Integer.valueOf(iIntValue2);
                                            if (set.contains(numValueOf2)) {
                                                this.zzx.zzat().zzk().zzb("Skipping failed audience ID", numValueOf2);
                                            } else {
                                                it7 = ((List) mapEmptyMap.get(numValueOf2)).iterator();
                                                zZzd = true;
                                                while (true) {
                                                    if (it7.hasNext()) {
                                                        map5 = mapEmptyMap;
                                                        break;
                                                    }
                                                    com.google.android.gms.internal.measurement.zzbw zzbwVar5 = (com.google.android.gms.internal.measurement.zzbw) it7.next();
                                                    zzvVar = new zzv(this, this.zzb, iIntValue2, zzbwVar5);
                                                    map5 = mapEmptyMap;
                                                    zZzd = zzvVar.zzd(this.zze, this.zzf, zzdbVarZza, j, zzaoVar, zzd(iIntValue2, zzbwVar5.zzb()));
                                                    if (zZzd) {
                                                        this.zzc.add(Integer.valueOf(iIntValue2));
                                                        break;
                                                    }
                                                    zzc(Integer.valueOf(iIntValue2)).zza(zzvVar);
                                                    mapEmptyMap = map5;
                                                }
                                                if (!zZzd) {
                                                    this.zzc.add(Integer.valueOf(iIntValue2));
                                                }
                                                mapEmptyMap = map5;
                                            }
                                        }
                                        it4 = it5;
                                        str5 = str9;
                                        zzuVar = zzuVar;
                                        str15 = str8;
                                    }
                                }
                            }
                            str12 = str15;
                            if (!list2.isEmpty()) {
                                arrayMap6 = new ArrayMap();
                                while (r3.hasNext()) {
                                    strZzc = zzduVar.zzc();
                                    mapEmptyMap2 = (Map) arrayMap6.get(strZzc);
                                    if (mapEmptyMap2 == null) {
                                        zzaiVarZzi3 = this.zza.zzi();
                                        str14 = this.zzb;
                                        zzaiVarZzi3.zzX();
                                        zzaiVarZzi3.zzg();
                                        Preconditions.checkNotEmpty(str14);
                                        Preconditions.checkNotEmpty(strZzc);
                                        arrayMap7 = new ArrayMap();
                                        cursorQuery3 = zzaiVarZzi3.zze().query("property_filters", new String[]{str6, "data"}, "app_id=? AND property_name=?", new String[]{str14, strZzc}, null, null, null);
                                        if (cursorQuery3.moveToFirst()) {
                                            do {
                                                com.google.android.gms.internal.measurement.zzcf zzcfVarZzaA2 = ((com.google.android.gms.internal.measurement.zzce) zzkf.zzt(com.google.android.gms.internal.measurement.zzcf.zzi(), cursorQuery3.getBlob(1))).zzaA();
                                                numValueOf7 = Integer.valueOf(cursorQuery3.getInt(0));
                                                arrayList4 = (List) arrayMap7.get(numValueOf7);
                                                if (arrayList4 == null) {
                                                    arrayList4 = new ArrayList();
                                                    arrayMap7.put(numValueOf7, arrayList4);
                                                }
                                                arrayList4.add(zzcfVarZzaA2);
                                            } while (cursorQuery3.moveToNext());
                                            if (cursorQuery3 != null) {
                                                cursorQuery3.close();
                                            }
                                            mapEmptyMap2 = arrayMap7;
                                        } else {
                                            mapEmptyMap2 = Collections.emptyMap();
                                            if (cursorQuery3 != null) {
                                                cursorQuery3.close();
                                            }
                                        }
                                        arrayMap6.put(strZzc, mapEmptyMap2);
                                    }
                                    it9 = mapEmptyMap2.keySet().iterator();
                                    while (it9.hasNext()) {
                                        iIntValue3 = ((Integer) it9.next()).intValue();
                                        set2 = this.zzc;
                                        numValueOf4 = Integer.valueOf(iIntValue3);
                                        if (set2.contains(numValueOf4)) {
                                            this.zzx.zzat().zzk().zzb("Skipping failed audience ID", numValueOf4);
                                            break;
                                            break;
                                        }
                                        it10 = ((List) mapEmptyMap2.get(numValueOf4)).iterator();
                                        zZzd2 = true;
                                        while (true) {
                                            if (it10.hasNext()) {
                                                zzcfVar = (com.google.android.gms.internal.measurement.zzcf) it10.next();
                                                if (Log.isLoggable(this.zzx.zzat().zzn(), 2)) {
                                                    zzeg zzegVarZzk2 = this.zzx.zzat().zzk();
                                                    Integer numValueOf17 = Integer.valueOf(iIntValue3);
                                                    if (zzcfVar.zza()) {
                                                        numValueOf6 = Integer.valueOf(zzcfVar.zzb());
                                                    } else {
                                                        numValueOf6 = null;
                                                    }
                                                    zzegVarZzk2.zzd("Evaluating filter. audience, filter, property", numValueOf17, numValueOf6, this.zzx.zzm().zze(zzcfVar.zzc()));
                                                    this.zzx.zzat().zzk().zzb("Filter definition", this.zza.zzn().zzj(zzcfVar));
                                                }
                                                if (zzcfVar.zza()) {
                                                }
                                                zzeg zzegVarZze2 = this.zzx.zzat().zze();
                                                Object objZzl2 = zzei.zzl(this.zzb);
                                                if (zzcfVar.zza()) {
                                                    numValueOf5 = Integer.valueOf(zzcfVar.zzb());
                                                } else {
                                                    numValueOf5 = null;
                                                }
                                                zzegVarZze2.zzc("Invalid property filter ID. appId, id", objZzl2, String.valueOf(numValueOf5));
                                                this.zzc.add(Integer.valueOf(iIntValue3));
                                            }
                                            if (!zZzd2) {
                                                this.zzc.add(Integer.valueOf(iIntValue3));
                                            }
                                            zzc(Integer.valueOf(iIntValue3)).zza(zzxVar);
                                        }
                                    }
                                }
                            }
                            arrayList3 = new ArrayList();
                            Set<Integer> setKeySet2 = this.zzd.keySet();
                            setKeySet2.removeAll(this.zzc);
                            it8 = setKeySet2.iterator();
                            while (it8.hasNext()) {
                                int iIntValue7 = it8.next().intValue();
                                Map<Integer, zzt> map9 = this.zzd;
                                Integer numValueOf18 = Integer.valueOf(iIntValue7);
                                zzt zztVar2 = map9.get(numValueOf18);
                                Preconditions.checkNotNull(zztVar2);
                                com.google.android.gms.internal.measurement.zzcx zzcxVarZzb2 = zztVar2.zzb(iIntValue7);
                                arrayList3.add(zzcxVarZzb2);
                                zzaiVarZzi2 = this.zza.zzi();
                                str13 = this.zzb;
                                com.google.android.gms.internal.measurement.zzdq zzdqVarZzc2 = zzcxVarZzb2.zzc();
                                zzaiVarZzi2.zzX();
                                zzaiVarZzi2.zzg();
                                Preconditions.checkNotEmpty(str13);
                                Preconditions.checkNotNull(zzdqVarZzc2);
                                byte[] bArrZzbp2 = zzdqVarZzc2.zzbp();
                                contentValues = new ContentValues();
                                contentValues.put("app_id", str13);
                                String str210 = str6;
                                contentValues.put(str210, numValueOf18);
                                String str211 = str12;
                                contentValues.put(str211, bArrZzbp2);
                                if (zzaiVarZzi2.zze().insertWithOnConflict("audience_filter_values", null, contentValues, 5) == -1) {
                                    zzaiVarZzi2.zzx.zzat().zzb().zzb("Failed to insert filter results (got -1). appId", zzei.zzl(str13));
                                }
                                str12 = str211;
                                str6 = str210;
                            }
                            return arrayList3;
                        } catch (Throwable th7) {
                            th = th7;
                            cursor = cursorQuery;
                            if (cursor != null) {
                                cursor.close();
                            }
                            throw th;
                        }
                    }
                } catch (Throwable th8) {
                    th = th8;
                    if (r5 != 0) {
                        r5.close();
                    }
                    throw th;
                }
            } catch (SQLiteException e22) {
                e = e22;
                cursorQuery4 = null;
            } catch (Throwable th9) {
                th = th9;
                r5 = 0;
                if (r5 != 0) {
                    r5.close();
                }
                throw th;
            }
        } else {
            map = mapEmptyMap3;
        }
        zzai zzaiVarZzi10 = this.zza.zzi();
        String str212 = this.zzb;
        zzaiVarZzi10.zzX();
        zzaiVarZzi10.zzg();
        Preconditions.checkNotEmpty(str212);
        try {
            cursorQuery = zzaiVarZzi10.zze().query("audience_filter_values", new String[]{"audience_id", "current_results"}, "app_id=?", new String[]{str212}, null, null, null);
            if (cursorQuery.moveToFirst()) {
                Map mapEmptyMap6 = Collections.emptyMap();
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                map2 = mapEmptyMap6;
                str19 = "audience_id";
            } else {
                arrayMap8 = new ArrayMap();
                while (true) {
                    i4 = cursorQuery.getInt(0);
                    arrayMap8.put(Integer.valueOf(i4), ((com.google.android.gms.internal.measurement.zzdp) zzkf.zzt(com.google.android.gms.internal.measurement.zzdq.zzk(), cursorQuery.getBlob(1))).zzaA());
                    if (!cursorQuery.moveToNext()) {
                        break;
                        break;
                    }
                    arrayMap8 = arrayMap8;
                    str19 = str19;
                }
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                map2 = arrayMap8;
            }
        } catch (SQLiteException e23) {
            e = e23;
            str19 = "audience_id";
            cursorQuery = null;
        } catch (Throwable th10) {
            th = th10;
            cursor = null;
        }
        if (!map2.isEmpty()) {
            HashSet hashSet2 = new HashSet(map2.keySet());
            if (z) {
                str4 = this.zzb;
                Preconditions.checkNotEmpty(str4);
                Preconditions.checkNotNull(map2);
                arrayMap2 = new ArrayMap();
                if (!map2.isEmpty()) {
                    zzai zzaiVarZzi11 = this.zza.zzi();
                    zzaiVarZzi11.zzX();
                    zzaiVarZzi11.zzg();
                    Preconditions.checkNotEmpty(str4);
                    arrayMap3 = new ArrayMap();
                    Zze = zzaiVarZzi11.zze();
                    cursorRawQuery = Zze.rawQuery("select audience_id, filter_id from event_filters where app_id = ? and session_scoped = 1 UNION select audience_id, filter_id from property_filters where app_id = ? and session_scoped = 1;", new String[]{str4, str4});
                    if (cursorRawQuery.moveToFirst()) {
                        do {
                            numValueOf = Integer.valueOf(cursorRawQuery.getInt(0));
                            arrayList = (List) arrayMap3.get(numValueOf);
                            if (arrayList == null) {
                                arrayList = new ArrayList();
                                arrayMap3.put(numValueOf, arrayList);
                            }
                            arrayList.add(Integer.valueOf(cursorRawQuery.getInt(1)));
                        } while (cursorRawQuery.moveToNext());
                        if (cursorRawQuery != null) {
                            cursorRawQuery.close();
                        }
                    } else {
                        arrayMap3 = Collections.emptyMap();
                        if (cursorRawQuery != null) {
                            cursorRawQuery.close();
                        }
                    }
                    it3 = map2.keySet().iterator();
                    while (it3.hasNext()) {
                        int iIntValue8 = ((Integer) it3.next()).intValue();
                        Integer numValueOf19 = Integer.valueOf(iIntValue8);
                        zzdqVar2 = (com.google.android.gms.internal.measurement.zzdq) map2.get(numValueOf19);
                        list4 = (List) arrayMap3.get(numValueOf19);
                        if (list4 != null || list4.isEmpty()) {
                            map4 = arrayMap3;
                            arrayMap2.put(numValueOf19, zzdqVar2);
                            arrayMap3 = map4;
                            it3 = it3;
                        } else {
                            map4 = arrayMap3;
                            List<Long> listZzo = this.zza.zzn().zzo(zzdqVar2.zzc(), list4);
                            if (listZzo.isEmpty()) {
                                arrayMap3 = map4;
                            } else {
                                com.google.android.gms.internal.measurement.zzdp zzdpVarZzbu = zzdqVar2.zzbu();
                                zzdpVarZzbu.zzd();
                                zzdpVarZzbu.zzc(listZzo);
                                List<Long> listZzo2 = this.zza.zzn().zzo(zzdqVar2.zza(), list4);
                                zzdpVarZzbu.zzb();
                                zzdpVarZzbu.zza(listZzo2);
                                for (int i5 = 0; i5 < zzdqVar2.zzf(); i5++) {
                                    if (list4.contains(Integer.valueOf(zzdqVar2.zzg(i5).zzb()))) {
                                        zzdpVarZzbu.zzf(i5);
                                    }
                                }
                                for (int i6 = 0; i6 < zzdqVar2.zzi(); i6++) {
                                    if (list4.contains(Integer.valueOf(zzdqVar2.zzj(i6).zzb()))) {
                                        zzdpVarZzbu.zzh(i6);
                                    }
                                }
                                arrayMap2.put(Integer.valueOf(iIntValue8), zzdpVarZzbu.zzaA());
                                arrayMap3 = map4;
                                it3 = it3;
                            }
                        }
                    }
                }
                map3 = arrayMap2;
            } else {
                map3 = map2;
            }
            it = hashSet2.iterator();
            while (it.hasNext()) {
                iIntValue = ((Integer) it.next()).intValue();
                zzdqVar = (com.google.android.gms.internal.measurement.zzdq) map3.get(Integer.valueOf(iIntValue));
                bitSet = new BitSet();
                bitSet2 = new BitSet();
                arrayMap = new ArrayMap();
                if (zzdqVar != null && zzdqVar.zzf() != 0) {
                    while (r2.hasNext()) {
                        if (zzczVar.zza()) {
                            Integer numValueOf110 = Integer.valueOf(zzczVar.zzb());
                            if (zzczVar.zzc()) {
                                lValueOf = Long.valueOf(zzczVar.zzd());
                            } else {
                                lValueOf = null;
                            }
                            arrayMap.put(numValueOf110, lValueOf);
                        }
                    }
                }
                ArrayMap arrayMap12 = new ArrayMap();
                if (zzdqVar != null && zzdqVar.zzi() != 0) {
                    it2 = zzdqVar.zzh().iterator();
                    while (it2.hasNext()) {
                        next = it2.next();
                        if (!next.zza() && next.zzd() > 0) {
                            arrayMap12.put(Integer.valueOf(next.zzb()), Long.valueOf(next.zze(next.zzd() - 1)));
                            map3 = map3;
                            it2 = it2;
                        }
                    }
                }
                Map map10 = map3;
                if (zzdqVar != null) {
                    i3 = 0;
                    while (i3 < zzdqVar.zzb() * 64) {
                        if (zzkf.zzm(zzdqVar.zza(), i3)) {
                            str2 = str18;
                            str3 = str17;
                            this.zzx.zzat().zzk().zzc("Filter already evaluated. audience ID, filter ID", Integer.valueOf(iIntValue), Integer.valueOf(i3));
                            bitSet2.set(i3);
                            if (zzkf.zzm(zzdqVar.zzc(), i3)) {
                                bitSet.set(i3);
                            }
                            i3++;
                            str18 = str2;
                            str17 = str3;
                        } else {
                            str2 = str18;
                            str3 = str17;
                        }
                        arrayMap.remove(Integer.valueOf(i3));
                        i3++;
                        str18 = str2;
                        str17 = str3;
                    }
                }
                String str213 = str18;
                String str214 = str17;
                Integer numValueOf111 = Integer.valueOf(iIntValue);
                com.google.android.gms.internal.measurement.zzdq zzdqVar5 = (com.google.android.gms.internal.measurement.zzdq) map2.get(numValueOf111);
                if (!zZzn2 && zZzn && (list3 = (List) map.get(numValueOf111)) != null && this.zzf != null && this.zze != null) {
                    for (com.google.android.gms.internal.measurement.zzbw zzbwVar6 : list3) {
                        int iZzb = zzbwVar6.zzb();
                        long jLongValue = this.zzf.longValue() / 1000;
                        if (zzbwVar6.zzj()) {
                            jLongValue = this.zze.longValue() / 1000;
                        }
                        Integer numValueOf20 = Integer.valueOf(iZzb);
                        if (arrayMap.containsKey(numValueOf20)) {
                            arrayMap.put(numValueOf20, Long.valueOf(jLongValue));
                        }
                        if (arrayMap12.containsKey(numValueOf20)) {
                            arrayMap12.put(numValueOf20, Long.valueOf(jLongValue));
                        }
                    }
                }
                this.zzd.put(Integer.valueOf(iIntValue), new zzt(this, this.zzb, zzdqVar5, bitSet, bitSet2, arrayMap, arrayMap12, null));
                map2 = map2;
                str18 = str213;
                map = map;
                map3 = map10;
                str17 = str214;
            }
        }
        String str215 = str18;
        str5 = str17;
        str6 = str19;
        zzsVar = null;
        if (!list.isEmpty()) {
            zzuVar = new zzu(this, zzsVar);
            arrayMap4 = new ArrayMap();
            it4 = list.iterator();
            while (it4.hasNext()) {
                next2 = it4.next();
                zzdbVarZza = zzuVar.zza(this.zzb, next2);
                if (zzdbVarZza != null) {
                    zzaiVarZzi = this.zza.zzi();
                    str7 = this.zzb;
                    strZzd = zzdbVarZza.zzd();
                    zzaoVarZzf = zzaiVarZzi.zzf(str7, next2.zzd());
                    if (zzaoVarZzf == null) {
                        zzaiVarZzi.zzx.zzat().zze().zzc("Event aggregate wasn't created during raw event logging. appId, event", zzei.zzl(str7), zzaiVarZzi.zzx.zzm().zzc(strZzd));
                        zzaoVar = new zzao(str7, next2.zzd(), 1L, 1L, 1L, next2.zzf(), 0L, null, null, null, null);
                    } else {
                        zzaoVar = new zzao(zzaoVarZzf.zza, zzaoVarZzf.zzb, zzaoVarZzf.zzc + 1, zzaoVarZzf.zzd + 1, zzaoVarZzf.zze + 1, zzaoVarZzf.zzf, zzaoVarZzf.zzg, zzaoVarZzf.zzh, zzaoVarZzf.zzi, zzaoVarZzf.zzj, zzaoVarZzf.zzk);
                    }
                    this.zza.zzi().zzh(zzaoVar);
                    j = zzaoVar.zzc;
                    strZzd2 = zzdbVarZza.zzd();
                    mapEmptyMap = (Map) arrayMap4.get(strZzd2);
                    if (mapEmptyMap == null) {
                        zzai zzaiVarZzi12 = this.zza.zzi();
                        str10 = this.zzb;
                        zzaiVarZzi12.zzX();
                        zzaiVarZzi12.zzg();
                        Preconditions.checkNotEmpty(str10);
                        Preconditions.checkNotEmpty(strZzd2);
                        arrayMap5 = new ArrayMap();
                        SQLiteDatabase sQLiteDatabaseZze3 = zzaiVarZzi12.zze();
                        String[] strArr3 = new String[2];
                        str11 = str6;
                        strArr3[0] = str11;
                        strArr3[1] = "data";
                        it5 = it4;
                        str8 = str15;
                        cursorQuery2 = sQLiteDatabaseZze3.query("event_filters", strArr3, "app_id=? AND event_name=?", new String[]{str10, strZzd2}, null, null, null);
                        if (cursorQuery2.moveToFirst()) {
                            while (true) {
                                com.google.android.gms.internal.measurement.zzbw zzbwVarZzaA4 = ((com.google.android.gms.internal.measurement.zzbv) zzkf.zzt(com.google.android.gms.internal.measurement.zzbw.zzn(), cursorQuery2.getBlob(1))).zzaA();
                                numValueOf3 = Integer.valueOf(cursorQuery2.getInt(0));
                                list5 = (List) arrayMap5.get(numValueOf3);
                                if (list5 == null) {
                                    str6 = str11;
                                    arrayList2 = new ArrayList();
                                    arrayMap5.put(numValueOf3, arrayList2);
                                } else {
                                    str6 = str11;
                                    arrayList2 = list5;
                                }
                                arrayList2.add(zzbwVarZzaA4);
                                str9 = str5;
                                if (!cursorQuery2.moveToNext()) {
                                    break;
                                    break;
                                }
                                str5 = str9;
                                arrayMap5 = arrayMap5;
                                str11 = str6;
                            }
                            if (cursorQuery2 != null) {
                                cursorQuery2.close();
                            }
                            mapEmptyMap = arrayMap5;
                        } else {
                            str6 = str11;
                            str9 = str5;
                            mapEmptyMap = Collections.emptyMap();
                            if (cursorQuery2 != null) {
                                cursorQuery2.close();
                            }
                        }
                        arrayMap4.put(strZzd2, mapEmptyMap);
                    } else {
                        it5 = it4;
                        str8 = str15;
                        str9 = str5;
                    }
                    it6 = mapEmptyMap.keySet().iterator();
                    while (it6.hasNext()) {
                        iIntValue2 = ((Integer) it6.next()).intValue();
                        set = this.zzc;
                        numValueOf2 = Integer.valueOf(iIntValue2);
                        if (set.contains(numValueOf2)) {
                            this.zzx.zzat().zzk().zzb("Skipping failed audience ID", numValueOf2);
                        } else {
                            it7 = ((List) mapEmptyMap.get(numValueOf2)).iterator();
                            zZzd = true;
                            while (true) {
                                if (it7.hasNext()) {
                                    map5 = mapEmptyMap;
                                    break;
                                }
                                com.google.android.gms.internal.measurement.zzbw zzbwVar7 = (com.google.android.gms.internal.measurement.zzbw) it7.next();
                                zzvVar = new zzv(this, this.zzb, iIntValue2, zzbwVar7);
                                map5 = mapEmptyMap;
                                zZzd = zzvVar.zzd(this.zze, this.zzf, zzdbVarZza, j, zzaoVar, zzd(iIntValue2, zzbwVar7.zzb()));
                                if (zZzd) {
                                    this.zzc.add(Integer.valueOf(iIntValue2));
                                    break;
                                }
                                zzc(Integer.valueOf(iIntValue2)).zza(zzvVar);
                                mapEmptyMap = map5;
                            }
                            if (!zZzd) {
                                this.zzc.add(Integer.valueOf(iIntValue2));
                            }
                            mapEmptyMap = map5;
                        }
                    }
                    it4 = it5;
                    str5 = str9;
                    zzuVar = zzuVar;
                    str15 = str8;
                }
            }
        }
        str12 = str15;
        if (!list2.isEmpty()) {
            arrayMap6 = new ArrayMap();
            for (com.google.android.gms.internal.measurement.zzdu zzduVar : list2) {
                strZzc = zzduVar.zzc();
                mapEmptyMap2 = (Map) arrayMap6.get(strZzc);
                if (mapEmptyMap2 == null) {
                    zzaiVarZzi3 = this.zza.zzi();
                    str14 = this.zzb;
                    zzaiVarZzi3.zzX();
                    zzaiVarZzi3.zzg();
                    Preconditions.checkNotEmpty(str14);
                    Preconditions.checkNotEmpty(strZzc);
                    arrayMap7 = new ArrayMap();
                    cursorQuery3 = zzaiVarZzi3.zze().query("property_filters", new String[]{str6, "data"}, "app_id=? AND property_name=?", new String[]{str14, strZzc}, null, null, null);
                    if (cursorQuery3.moveToFirst()) {
                        do {
                            com.google.android.gms.internal.measurement.zzcf zzcfVarZzaA3 = ((com.google.android.gms.internal.measurement.zzce) zzkf.zzt(com.google.android.gms.internal.measurement.zzcf.zzi(), cursorQuery3.getBlob(1))).zzaA();
                            numValueOf7 = Integer.valueOf(cursorQuery3.getInt(0));
                            arrayList4 = (List) arrayMap7.get(numValueOf7);
                            if (arrayList4 == null) {
                                arrayList4 = new ArrayList();
                                arrayMap7.put(numValueOf7, arrayList4);
                            }
                            arrayList4.add(zzcfVarZzaA3);
                        } while (cursorQuery3.moveToNext());
                        if (cursorQuery3 != null) {
                            cursorQuery3.close();
                        }
                        mapEmptyMap2 = arrayMap7;
                    } else {
                        mapEmptyMap2 = Collections.emptyMap();
                        if (cursorQuery3 != null) {
                            cursorQuery3.close();
                        }
                    }
                    arrayMap6.put(strZzc, mapEmptyMap2);
                }
                it9 = mapEmptyMap2.keySet().iterator();
                while (it9.hasNext()) {
                    iIntValue3 = ((Integer) it9.next()).intValue();
                    set2 = this.zzc;
                    numValueOf4 = Integer.valueOf(iIntValue3);
                    if (set2.contains(numValueOf4)) {
                        this.zzx.zzat().zzk().zzb("Skipping failed audience ID", numValueOf4);
                        break;
                        break;
                    }
                    it10 = ((List) mapEmptyMap2.get(numValueOf4)).iterator();
                    zZzd2 = true;
                    while (true) {
                        if (it10.hasNext()) {
                            zzcfVar = (com.google.android.gms.internal.measurement.zzcf) it10.next();
                            if (Log.isLoggable(this.zzx.zzat().zzn(), 2)) {
                                zzeg zzegVarZzk3 = this.zzx.zzat().zzk();
                                Integer numValueOf112 = Integer.valueOf(iIntValue3);
                                if (zzcfVar.zza()) {
                                    numValueOf6 = Integer.valueOf(zzcfVar.zzb());
                                } else {
                                    numValueOf6 = null;
                                }
                                zzegVarZzk3.zzd("Evaluating filter. audience, filter, property", numValueOf112, numValueOf6, this.zzx.zzm().zze(zzcfVar.zzc()));
                                this.zzx.zzat().zzk().zzb("Filter definition", this.zza.zzn().zzj(zzcfVar));
                            }
                            if (zzcfVar.zza() || zzcfVar.zzb() > 256) {
                                zzeg zzegVarZze3 = this.zzx.zzat().zze();
                                Object objZzl3 = zzei.zzl(this.zzb);
                                if (zzcfVar.zza()) {
                                    numValueOf5 = Integer.valueOf(zzcfVar.zzb());
                                } else {
                                    numValueOf5 = null;
                                }
                                zzegVarZze3.zzc("Invalid property filter ID. appId, id", objZzl3, String.valueOf(numValueOf5));
                                this.zzc.add(Integer.valueOf(iIntValue3));
                            } else {
                                zzxVar = new zzx(this, this.zzb, iIntValue3, zzcfVar);
                                zZzd2 = zzxVar.zzd(this.zze, this.zzf, zzduVar, zzd(iIntValue3, zzcfVar.zzb()));
                                if (zZzd2) {
                                    zzc(Integer.valueOf(iIntValue3)).zza(zzxVar);
                                } else {
                                    this.zzc.add(Integer.valueOf(iIntValue3));
                                }
                            }
                        }
                        if (!zZzd2) {
                            this.zzc.add(Integer.valueOf(iIntValue3));
                        }
                    }
                }
            }
        }
        arrayList3 = new ArrayList();
        Set<Integer> setKeySet3 = this.zzd.keySet();
        setKeySet3.removeAll(this.zzc);
        it8 = setKeySet3.iterator();
        while (it8.hasNext()) {
            int iIntValue9 = it8.next().intValue();
            Map<Integer, zzt> map11 = this.zzd;
            Integer numValueOf113 = Integer.valueOf(iIntValue9);
            zzt zztVar3 = map11.get(numValueOf113);
            Preconditions.checkNotNull(zztVar3);
            com.google.android.gms.internal.measurement.zzcx zzcxVarZzb3 = zztVar3.zzb(iIntValue9);
            arrayList3.add(zzcxVarZzb3);
            zzaiVarZzi2 = this.zza.zzi();
            str13 = this.zzb;
            com.google.android.gms.internal.measurement.zzdq zzdqVarZzc3 = zzcxVarZzb3.zzc();
            zzaiVarZzi2.zzX();
            zzaiVarZzi2.zzg();
            Preconditions.checkNotEmpty(str13);
            Preconditions.checkNotNull(zzdqVarZzc3);
            byte[] bArrZzbp3 = zzdqVarZzc3.zzbp();
            contentValues = new ContentValues();
            contentValues.put("app_id", str13);
            String str216 = str6;
            contentValues.put(str216, numValueOf113);
            String str217 = str12;
            contentValues.put(str217, bArrZzbp3);
            if (zzaiVarZzi2.zze().insertWithOnConflict("audience_filter_values", null, contentValues, 5) == -1) {
                zzaiVarZzi2.zzx.zzat().zzb().zzb("Failed to insert filter results (got -1). appId", zzei.zzl(str13));
            }
            str12 = str217;
            str6 = str216;
        }
        return arrayList3;
    }
}
