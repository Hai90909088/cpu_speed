package com.google.android.gms.measurement.internal;

import android.database.Cursor;
import android.database.sqlite.SQLiteException;
import android.text.TextUtils;
import android.util.Pair;
import com.google.android.gms.common.internal.Preconditions;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzu {
    final /* synthetic */ zzy zza;
    private com.google.android.gms.internal.measurement.zzdb zzb;
    private Long zzc;
    private long zzd;

    /* synthetic */ zzu(zzy zzyVar, zzs zzsVar) {
        this.zza = zzyVar;
    }

    /* JADX WARN: Code duplicated, block: B:41:0x0102 A[PHI: r14
      0x0102: PHI (r14v3 android.database.Cursor) = (r14v2 android.database.Cursor), (r14v6 android.database.Cursor) binds: [B:40:0x0100, B:31:0x00e6] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:72:0x01ea  */
    /* JADX WARN: Not initialized variable reg: 14, insn: 0x01e7: MOVE (r5 I:??[OBJECT, ARRAY]) = (r14 I:??[OBJECT, ARRAY]), block:B:70:0x01e7 */
    final com.google.android.gms.internal.measurement.zzdb zza(String str, com.google.android.gms.internal.measurement.zzdb zzdbVar) {
        Cursor cursor;
        Cursor cursorRawQuery;
        Cursor cursor2;
        Pair pairCreate;
        String strZzd = zzdbVar.zzd();
        List<com.google.android.gms.internal.measurement.zzdf> listZza = zzdbVar.zza();
        this.zza.zza.zzn();
        Long l = (Long) zzkf.zzA(zzdbVar, "_eid");
        if (l != null) {
            if (strZzd.equals("_ep")) {
                Preconditions.checkNotNull(l);
                this.zza.zza.zzn();
                String str2 = (String) zzkf.zzA(zzdbVar, "_en");
                if (TextUtils.isEmpty(str2)) {
                    this.zza.zzx.zzat().zzc().zzb("Extra parameter without an event name. eventId", l);
                    return null;
                }
                if (this.zzb == null || this.zzc == null || l.longValue() != this.zzc.longValue()) {
                    zzai zzaiVarZzi = this.zza.zza.zzi();
                    zzaiVarZzi.zzg();
                    zzaiVarZzi.zzX();
                    try {
                        try {
                            cursorRawQuery = zzaiVarZzi.zze().rawQuery("select main_event, children_to_process from main_event_params where app_id=? and event_id=?", new String[]{str, String.valueOf(l)});
                            try {
                                if (cursorRawQuery.moveToFirst()) {
                                    try {
                                        pairCreate = Pair.create(((com.google.android.gms.internal.measurement.zzda) zzkf.zzt(com.google.android.gms.internal.measurement.zzdb.zzk(), cursorRawQuery.getBlob(0))).zzaA(), Long.valueOf(cursorRawQuery.getLong(1)));
                                        if (cursorRawQuery != null) {
                                            cursorRawQuery.close();
                                        }
                                    } catch (IOException e) {
                                        zzaiVarZzi.zzx.zzat().zzb().zzd("Failed to merge main event. appId, eventId", zzei.zzl(str), l, e);
                                        if (cursorRawQuery != null) {
                                            cursorRawQuery.close();
                                        }
                                        pairCreate = null;
                                    }
                                } else {
                                    zzaiVarZzi.zzx.zzat().zzk().zza("Main event not found");
                                    if (cursorRawQuery != null) {
                                        cursorRawQuery.close();
                                    }
                                    pairCreate = null;
                                }
                            } catch (SQLiteException e2) {
                                e = e2;
                                zzaiVarZzi.zzx.zzat().zzb().zzb("Error selecting main event", e);
                                if (cursorRawQuery != null) {
                                    cursorRawQuery.close();
                                }
                                pairCreate = null;
                                if (pairCreate != null) {
                                }
                                this.zza.zzx.zzat().zzc().zzc("Extra parameter without existing main event. eventName, eventId", str2, l);
                                return null;
                            }
                        } catch (Throwable th) {
                            th = th;
                            cursor = cursor2;
                            if (cursor != null) {
                                cursor.close();
                            }
                            throw th;
                        }
                    } catch (SQLiteException e3) {
                        e = e3;
                        cursorRawQuery = null;
                    } catch (Throwable th2) {
                        th = th2;
                        cursor = null;
                        if (cursor != null) {
                            cursor.close();
                        }
                        throw th;
                    }
                    if (pairCreate != null || pairCreate.first == null) {
                        this.zza.zzx.zzat().zzc().zzc("Extra parameter without existing main event. eventName, eventId", str2, l);
                        return null;
                    }
                    this.zzb = (com.google.android.gms.internal.measurement.zzdb) pairCreate.first;
                    this.zzd = ((Long) pairCreate.second).longValue();
                    this.zza.zza.zzn();
                    this.zzc = (Long) zzkf.zzA(this.zzb, "_eid");
                }
                long j = this.zzd - 1;
                this.zzd = j;
                if (j <= 0) {
                    zzai zzaiVarZzi2 = this.zza.zza.zzi();
                    zzaiVarZzi2.zzg();
                    zzaiVarZzi2.zzx.zzat().zzk().zzb("Clearing complex main event info. appId", str);
                    try {
                        zzaiVarZzi2.zze().execSQL("delete from main_event_params where app_id=?", new String[]{str});
                    } catch (SQLiteException e4) {
                        zzaiVarZzi2.zzx.zzat().zzb().zzb("Error clearing complex main event", e4);
                    }
                } else {
                    this.zza.zza.zzi().zzH(str, l, this.zzd, this.zzb);
                }
                ArrayList arrayList = new ArrayList();
                for (com.google.android.gms.internal.measurement.zzdf zzdfVar : this.zzb.zza()) {
                    this.zza.zza.zzn();
                    if (zzkf.zzz(zzdbVar, zzdfVar.zzb()) == null) {
                        arrayList.add(zzdfVar);
                    }
                }
                if (arrayList.isEmpty()) {
                    this.zza.zzx.zzat().zzc().zzb("No unique parameters in main event. eventName", str2);
                } else {
                    arrayList.addAll(listZza);
                    listZza = arrayList;
                }
                strZzd = str2;
            } else {
                this.zzc = l;
                this.zzb = zzdbVar;
                this.zza.zza.zzn();
                Object objZzA = zzkf.zzA(zzdbVar, "_epc");
                long jLongValue = ((Long) (objZzA != null ? objZzA : 0L)).longValue();
                this.zzd = jLongValue;
                if (jLongValue <= 0) {
                    this.zza.zzx.zzat().zzc().zzb("Complex event with zero extra param count. eventName", strZzd);
                } else {
                    this.zza.zza.zzi().zzH(str, (Long) Preconditions.checkNotNull(l), this.zzd, zzdbVar);
                }
            }
        }
        com.google.android.gms.internal.measurement.zzda zzdaVarZzbu = zzdbVar.zzbu();
        zzdaVarZzbu.zzl(strZzd);
        zzdaVarZzbu.zzi();
        zzdaVarZzbu.zzh(listZza);
        return zzdaVarZzbu.zzaA();
    }
}
