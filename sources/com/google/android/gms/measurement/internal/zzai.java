package com.google.android.gms.measurement.internal;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.text.TextUtils;
import com.google.android.gms.common.internal.Preconditions;
import com.google.android.gms.internal.measurement.zzmg;
import com.google.android.gms.measurement.api.AppMeasurementSdk;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzai extends zzjv {
    private static final String[] zzb = {"last_bundled_timestamp", "ALTER TABLE events ADD COLUMN last_bundled_timestamp INTEGER;", "last_bundled_day", "ALTER TABLE events ADD COLUMN last_bundled_day INTEGER;", "last_sampled_complex_event_id", "ALTER TABLE events ADD COLUMN last_sampled_complex_event_id INTEGER;", "last_sampling_rate", "ALTER TABLE events ADD COLUMN last_sampling_rate INTEGER;", "last_exempt_from_sampling", "ALTER TABLE events ADD COLUMN last_exempt_from_sampling INTEGER;", "current_session_count", "ALTER TABLE events ADD COLUMN current_session_count INTEGER;"};
    private static final String[] zzc = {"origin", "ALTER TABLE user_attributes ADD COLUMN origin TEXT;"};
    private static final String[] zzd = {"app_version", "ALTER TABLE apps ADD COLUMN app_version TEXT;", "app_store", "ALTER TABLE apps ADD COLUMN app_store TEXT;", "gmp_version", "ALTER TABLE apps ADD COLUMN gmp_version INTEGER;", "dev_cert_hash", "ALTER TABLE apps ADD COLUMN dev_cert_hash INTEGER;", "measurement_enabled", "ALTER TABLE apps ADD COLUMN measurement_enabled INTEGER;", "last_bundle_start_timestamp", "ALTER TABLE apps ADD COLUMN last_bundle_start_timestamp INTEGER;", "day", "ALTER TABLE apps ADD COLUMN day INTEGER;", "daily_public_events_count", "ALTER TABLE apps ADD COLUMN daily_public_events_count INTEGER;", "daily_events_count", "ALTER TABLE apps ADD COLUMN daily_events_count INTEGER;", "daily_conversions_count", "ALTER TABLE apps ADD COLUMN daily_conversions_count INTEGER;", "remote_config", "ALTER TABLE apps ADD COLUMN remote_config BLOB;", "config_fetched_time", "ALTER TABLE apps ADD COLUMN config_fetched_time INTEGER;", "failed_config_fetch_time", "ALTER TABLE apps ADD COLUMN failed_config_fetch_time INTEGER;", "app_version_int", "ALTER TABLE apps ADD COLUMN app_version_int INTEGER;", "firebase_instance_id", "ALTER TABLE apps ADD COLUMN firebase_instance_id TEXT;", "daily_error_events_count", "ALTER TABLE apps ADD COLUMN daily_error_events_count INTEGER;", "daily_realtime_events_count", "ALTER TABLE apps ADD COLUMN daily_realtime_events_count INTEGER;", "health_monitor_sample", "ALTER TABLE apps ADD COLUMN health_monitor_sample TEXT;", "android_id", "ALTER TABLE apps ADD COLUMN android_id INTEGER;", "adid_reporting_enabled", "ALTER TABLE apps ADD COLUMN adid_reporting_enabled INTEGER;", "ssaid_reporting_enabled", "ALTER TABLE apps ADD COLUMN ssaid_reporting_enabled INTEGER;", "admob_app_id", "ALTER TABLE apps ADD COLUMN admob_app_id TEXT;", "linked_admob_app_id", "ALTER TABLE apps ADD COLUMN linked_admob_app_id TEXT;", "dynamite_version", "ALTER TABLE apps ADD COLUMN dynamite_version INTEGER;", "safelisted_events", "ALTER TABLE apps ADD COLUMN safelisted_events TEXT;", "ga_app_id", "ALTER TABLE apps ADD COLUMN ga_app_id TEXT;"};
    private static final String[] zze = {"realtime", "ALTER TABLE raw_events ADD COLUMN realtime INTEGER;"};
    private static final String[] zzf = {"has_realtime", "ALTER TABLE queue ADD COLUMN has_realtime INTEGER;", "retry_count", "ALTER TABLE queue ADD COLUMN retry_count INTEGER;"};
    private static final String[] zzg = {"session_scoped", "ALTER TABLE event_filters ADD COLUMN session_scoped BOOLEAN;"};
    private static final String[] zzh = {"session_scoped", "ALTER TABLE property_filters ADD COLUMN session_scoped BOOLEAN;"};
    private static final String[] zzi = {"previous_install_count", "ALTER TABLE app2 ADD COLUMN previous_install_count INTEGER;"};
    private final zzah zzj;
    private final zzjr zzk;

    zzai(zzkd zzkdVar) {
        super(zzkdVar);
        this.zzk = new zzjr(this.zzx.zzax());
        this.zzx.zzc();
        this.zzj = new zzah(this, this.zzx.zzaw(), "google_app_measurement.db");
    }

    static final void zzV(ContentValues contentValues, String str, Object obj) {
        Preconditions.checkNotEmpty("value");
        Preconditions.checkNotNull(obj);
        if (obj instanceof String) {
            contentValues.put("value", (String) obj);
        } else if (obj instanceof Long) {
            contentValues.put("value", (Long) obj);
        } else {
            if (!(obj instanceof Double)) {
                throw new IllegalArgumentException("Invalid value type");
            }
            contentValues.put("value", (Double) obj);
        }
    }

    private final long zzZ(String str, String[] strArr) {
        Cursor cursor = null;
        try {
            try {
                Cursor cursorRawQuery = zze().rawQuery(str, strArr);
                if (!cursorRawQuery.moveToFirst()) {
                    throw new SQLiteException("Database returned empty set");
                }
                long j = cursorRawQuery.getLong(0);
                if (cursorRawQuery != null) {
                    cursorRawQuery.close();
                }
                return j;
            } catch (SQLiteException e) {
                this.zzx.zzat().zzb().zzc("Database error", str, e);
                throw e;
            }
        } catch (Throwable th) {
            if (0 != 0) {
                cursor.close();
            }
            throw th;
        }
    }

    private final long zzaa(String str, String[] strArr, long j) {
        Cursor cursorRawQuery = null;
        try {
            try {
                cursorRawQuery = zze().rawQuery(str, strArr);
                if (!cursorRawQuery.moveToFirst()) {
                    if (cursorRawQuery != null) {
                        cursorRawQuery.close();
                    }
                    return j;
                }
                long j2 = cursorRawQuery.getLong(0);
                if (cursorRawQuery != null) {
                    cursorRawQuery.close();
                }
                return j2;
            } catch (SQLiteException e) {
                this.zzx.zzat().zzb().zzc("Database error", str, e);
                throw e;
            }
        } catch (Throwable th) {
            if (cursorRawQuery != null) {
                cursorRawQuery.close();
            }
            throw th;
        }
    }

    final Object zzA(Cursor cursor, int i) {
        int type = cursor.getType(i);
        if (type == 0) {
            this.zzx.zzat().zzb().zza("Loaded invalid null value from database");
            return null;
        }
        if (type == 1) {
            return Long.valueOf(cursor.getLong(i));
        }
        if (type == 2) {
            return Double.valueOf(cursor.getDouble(i));
        }
        if (type == 3) {
            return cursor.getString(i);
        }
        if (type != 4) {
            this.zzx.zzat().zzb().zzb("Loaded invalid unknown value type, ignoring it", Integer.valueOf(type));
            return null;
        }
        this.zzx.zzat().zzb().zza("Loaded invalid blob type value, ignoring it");
        return null;
    }

    public final long zzB() {
        return zzaa("select max(bundle_end_timestamp) from queue", null, 0L);
    }

    protected final long zzC(String str, String str2) {
        Preconditions.checkNotEmpty(str);
        Preconditions.checkNotEmpty("first_open_count");
        zzg();
        zzX();
        SQLiteDatabase sQLiteDatabaseZze = zze();
        sQLiteDatabaseZze.beginTransaction();
        long j = 0;
        try {
            try {
                StringBuilder sb = new StringBuilder(48);
                sb.append("select ");
                sb.append("first_open_count");
                sb.append(" from app2 where app_id=?");
                long jZzaa = zzaa(sb.toString(), new String[]{str}, -1L);
                if (jZzaa == -1) {
                    ContentValues contentValues = new ContentValues();
                    contentValues.put("app_id", str);
                    contentValues.put("first_open_count", (Integer) 0);
                    contentValues.put("previous_install_count", (Integer) 0);
                    if (sQLiteDatabaseZze.insertWithOnConflict("app2", null, contentValues, 5) == -1) {
                        this.zzx.zzat().zzb().zzc("Failed to insert column (got -1). appId", zzei.zzl(str), "first_open_count");
                        return -1L;
                    }
                    jZzaa = 0;
                    this.zzx.zzat().zzb().zzd("Error inserting column. appId", zzei.zzl(str), "first_open_count", e);
                    return j;
                }
                try {
                    ContentValues contentValues2 = new ContentValues();
                    contentValues2.put("app_id", str);
                    contentValues2.put("first_open_count", Long.valueOf(1 + jZzaa));
                    if (sQLiteDatabaseZze.update("app2", contentValues2, "app_id = ?", new String[]{str}) == 0) {
                        this.zzx.zzat().zzb().zzc("Failed to update column (got 0). appId", zzei.zzl(str), "first_open_count");
                        return -1L;
                    }
                    sQLiteDatabaseZze.setTransactionSuccessful();
                    return jZzaa;
                } catch (SQLiteException e) {
                    e = e;
                    j = jZzaa;
                }
            } catch (SQLiteException e2) {
                e = e2;
            }
        } finally {
            sQLiteDatabaseZze.endTransaction();
        }
    }

    public final long zzD() {
        return zzaa("select max(timestamp) from raw_events", null, 0L);
    }

    public final boolean zzE() {
        return zzZ("select count(1) > 0 from raw_events", null) != 0;
    }

    public final boolean zzF() {
        return zzZ("select count(1) > 0 from raw_events where realtime = 1", null) != 0;
    }

    public final long zzG(String str) {
        Preconditions.checkNotEmpty(str);
        return zzaa("select count(1) from events where app_id=? and name not like '!_%' escape '!'", new String[]{str}, 0L);
    }

    public final boolean zzH(String str, Long l, long j, com.google.android.gms.internal.measurement.zzdb zzdbVar) {
        zzg();
        zzX();
        Preconditions.checkNotNull(zzdbVar);
        Preconditions.checkNotEmpty(str);
        Preconditions.checkNotNull(l);
        byte[] bArrZzbp = zzdbVar.zzbp();
        this.zzx.zzat().zzk().zzc("Saving complex main event, appId, data size", this.zzx.zzm().zzc(str), Integer.valueOf(bArrZzbp.length));
        ContentValues contentValues = new ContentValues();
        contentValues.put("app_id", str);
        contentValues.put("event_id", l);
        contentValues.put("children_to_process", Long.valueOf(j));
        contentValues.put("main_event", bArrZzbp);
        try {
            if (zze().insertWithOnConflict("main_event_params", null, contentValues, 5) != -1) {
                return true;
            }
            this.zzx.zzat().zzb().zzb("Failed to insert complex main event (got -1). appId", zzei.zzl(str));
            return false;
        } catch (SQLiteException e) {
            this.zzx.zzat().zzb().zzc("Error storing complex main event. appId", zzei.zzl(str), e);
            return false;
        }
    }

    /* JADX WARN: Code duplicated, block: B:49:0x00df  */
    /* JADX WARN: Not initialized variable reg: 1, insn: 0x00dc: MOVE (r0 I:??[OBJECT, ARRAY]) = (r1 I:??[OBJECT, ARRAY]), block:B:47:0x00dc */
    public final Bundle zzI(String str) throws Throwable {
        Cursor cursorRawQuery;
        Cursor cursor;
        zzg();
        zzX();
        Cursor cursor2 = null;
        try {
            try {
                cursorRawQuery = zze().rawQuery("select parameters from default_event_params where app_id=?", new String[]{str});
                try {
                    if (!cursorRawQuery.moveToFirst()) {
                        this.zzx.zzat().zzk().zza("Default event parameters not found");
                        if (cursorRawQuery != null) {
                            cursorRawQuery.close();
                        }
                        return null;
                    }
                    try {
                        com.google.android.gms.internal.measurement.zzdb zzdbVarZzaA = ((com.google.android.gms.internal.measurement.zzda) zzkf.zzt(com.google.android.gms.internal.measurement.zzdb.zzk(), cursorRawQuery.getBlob(0))).zzaA();
                        this.zza.zzn();
                        List<com.google.android.gms.internal.measurement.zzdf> listZza = zzdbVarZzaA.zza();
                        Bundle bundle = new Bundle();
                        for (com.google.android.gms.internal.measurement.zzdf zzdfVar : listZza) {
                            String strZzb = zzdfVar.zzb();
                            if (zzdfVar.zzi()) {
                                bundle.putDouble(strZzb, zzdfVar.zzj());
                            } else if (zzdfVar.zzg()) {
                                bundle.putFloat(strZzb, zzdfVar.zzh());
                            } else if (zzdfVar.zzc()) {
                                bundle.putString(strZzb, zzdfVar.zzd());
                            } else if (zzdfVar.zze()) {
                                bundle.putLong(strZzb, zzdfVar.zzf());
                            }
                        }
                        if (cursorRawQuery != null) {
                            cursorRawQuery.close();
                        }
                        return bundle;
                    } catch (IOException e) {
                        this.zzx.zzat().zzb().zzc("Failed to retrieve default event parameters. appId", zzei.zzl(str), e);
                        if (cursorRawQuery != null) {
                            cursorRawQuery.close();
                        }
                        return null;
                    }
                } catch (SQLiteException e2) {
                    e = e2;
                    this.zzx.zzat().zzb().zzb("Error selecting default event parameters", e);
                    if (cursorRawQuery != null) {
                        cursorRawQuery.close();
                    }
                    return null;
                }
            } catch (Throwable th) {
                th = th;
                cursor2 = cursor;
                if (cursor2 != null) {
                    cursor2.close();
                }
                throw th;
            }
        } catch (SQLiteException e3) {
            e = e3;
            cursorRawQuery = null;
        } catch (Throwable th2) {
            th = th2;
            if (cursor2 != null) {
                cursor2.close();
            }
            throw th;
        }
    }

    final void zzJ(String str, List<com.google.android.gms.internal.measurement.zzbu> list) throws Throwable {
        Iterator<com.google.android.gms.internal.measurement.zzbu> it;
        String str2;
        com.google.android.gms.internal.measurement.zzbt zzbtVar;
        boolean z;
        String str3 = "app_id=? and audience_id=?";
        Preconditions.checkNotNull(list);
        int i = 0;
        while (i < list.size()) {
            com.google.android.gms.internal.measurement.zzbt zzbtVarZzbu = list.get(i).zzbu();
            if (zzbtVarZzbu.zzd() != 0) {
                zzbtVar = zzbtVarZzbu;
                int i2 = 0;
                while (i2 < zzbtVar.zzd()) {
                    com.google.android.gms.internal.measurement.zzbv zzbvVarZzbu = zzbtVar.zze(i2).zzbu();
                    com.google.android.gms.internal.measurement.zzbv zzbvVarClone = zzbvVarZzbu.clone();
                    String strZzb = zzgi.zzb(zzbvVarZzbu.zza());
                    if (strZzb != null) {
                        zzbvVarClone.zzb(strZzb);
                        z = true;
                    } else {
                        z = false;
                    }
                    int i3 = 0;
                    while (i3 < zzbvVarZzbu.zzc()) {
                        com.google.android.gms.internal.measurement.zzby zzbyVarZzd = zzbvVarZzbu.zzd(i3);
                        com.google.android.gms.internal.measurement.zzbv zzbvVar = zzbvVarZzbu;
                        String str4 = str3;
                        String strZzd = zzht.zzd(zzbyVarZzd.zzh(), zzgj.zza, zzgj.zzb);
                        if (strZzd != null) {
                            com.google.android.gms.internal.measurement.zzbx zzbxVarZzbu = zzbyVarZzd.zzbu();
                            zzbxVarZzbu.zza(strZzd);
                            zzbvVarClone.zze(i3, zzbxVarZzbu.zzaA());
                            z = true;
                        }
                        i3++;
                        zzbvVarZzbu = zzbvVar;
                        str3 = str4;
                    }
                    String str5 = str3;
                    if (z) {
                        zzbtVar.zzf(i2, zzbvVarClone);
                        list.set(i, zzbtVarZzbu.zzaA());
                        zzbtVar = zzbtVarZzbu;
                    }
                    i2++;
                    str3 = str5;
                }
                str2 = str3;
            } else {
                str2 = str3;
                zzbtVar = zzbtVarZzbu;
            }
            if (zzbtVar.zza() != 0) {
                for (int i4 = 0; i4 < zzbtVar.zza(); i4++) {
                    com.google.android.gms.internal.measurement.zzcf zzcfVarZzb = zzbtVar.zzb(i4);
                    String strZzd2 = zzht.zzd(zzcfVarZzb.zzc(), zzgk.zza, zzgk.zzb);
                    if (strZzd2 != null) {
                        com.google.android.gms.internal.measurement.zzce zzceVarZzbu = zzcfVarZzb.zzbu();
                        zzceVarZzbu.zza(strZzd2);
                        zzbtVar.zzc(i4, zzceVarZzbu);
                        list.set(i, zzbtVarZzbu.zzaA());
                        zzbtVar = zzbtVarZzbu;
                    }
                }
            }
            i++;
            str3 = str2;
        }
        String str6 = str3;
        zzX();
        zzg();
        Preconditions.checkNotEmpty(str);
        Preconditions.checkNotNull(list);
        SQLiteDatabase sQLiteDatabaseZze = zze();
        sQLiteDatabaseZze.beginTransaction();
        try {
            zzX();
            zzg();
            Preconditions.checkNotEmpty(str);
            SQLiteDatabase sQLiteDatabaseZze2 = zze();
            sQLiteDatabaseZze2.delete("property_filters", "app_id=?", new String[]{str});
            sQLiteDatabaseZze2.delete("event_filters", "app_id=?", new String[]{str});
            Iterator<com.google.android.gms.internal.measurement.zzbu> it2 = list.iterator();
            while (it2.hasNext()) {
                com.google.android.gms.internal.measurement.zzbu next = it2.next();
                zzX();
                zzg();
                Preconditions.checkNotEmpty(str);
                Preconditions.checkNotNull(next);
                if (next.zza()) {
                    int iZzb = next.zzb();
                    Iterator<com.google.android.gms.internal.measurement.zzbw> it3 = next.zzf().iterator();
                    while (true) {
                        if (it3.hasNext()) {
                            if (!it3.next().zza()) {
                                this.zzx.zzat().zze().zzc("Event filter with no ID. Audience definition ignored. appId, audienceId", zzei.zzl(str), Integer.valueOf(iZzb));
                                break;
                            }
                        } else {
                            Iterator<com.google.android.gms.internal.measurement.zzcf> it4 = next.zzc().iterator();
                            while (true) {
                                if (!it4.hasNext()) {
                                    Iterator<com.google.android.gms.internal.measurement.zzbw> it5 = next.zzf().iterator();
                                    while (true) {
                                        if (!it5.hasNext()) {
                                            it = it2;
                                            Iterator<com.google.android.gms.internal.measurement.zzcf> it6 = next.zzc().iterator();
                                            while (true) {
                                                if (!it6.hasNext()) {
                                                    it2 = it;
                                                    break;
                                                }
                                                com.google.android.gms.internal.measurement.zzcf next2 = it6.next();
                                                zzX();
                                                zzg();
                                                Preconditions.checkNotEmpty(str);
                                                Preconditions.checkNotNull(next2);
                                                if (TextUtils.isEmpty(next2.zzc())) {
                                                    this.zzx.zzat().zze().zzd("Property filter had no property name. Audience definition ignored. appId, audienceId, filterId", zzei.zzl(str), Integer.valueOf(iZzb), String.valueOf(next2.zza() ? Integer.valueOf(next2.zzb()) : null));
                                                } else {
                                                    byte[] bArrZzbp = next2.zzbp();
                                                    ContentValues contentValues = new ContentValues();
                                                    contentValues.put("app_id", str);
                                                    contentValues.put("audience_id", Integer.valueOf(iZzb));
                                                    contentValues.put("filter_id", next2.zza() ? Integer.valueOf(next2.zzb()) : null);
                                                    Iterator<com.google.android.gms.internal.measurement.zzcf> it7 = it6;
                                                    contentValues.put("property_name", next2.zzc());
                                                    contentValues.put("session_scoped", next2.zzg() ? Boolean.valueOf(next2.zzh()) : null);
                                                    contentValues.put("data", bArrZzbp);
                                                    try {
                                                        if (zze().insertWithOnConflict("property_filters", null, contentValues, 5) == -1) {
                                                            this.zzx.zzat().zzb().zzb("Failed to insert property filter (got -1). appId", zzei.zzl(str));
                                                        } else {
                                                            it6 = it7;
                                                        }
                                                    } catch (SQLiteException e) {
                                                        this.zzx.zzat().zzb().zzc("Error storing property filter. appId", zzei.zzl(str), e);
                                                    }
                                                }
                                            }
                                        } else {
                                            com.google.android.gms.internal.measurement.zzbw next3 = it5.next();
                                            zzX();
                                            zzg();
                                            Preconditions.checkNotEmpty(str);
                                            Preconditions.checkNotNull(next3);
                                            if (TextUtils.isEmpty(next3.zzc())) {
                                                this.zzx.zzat().zze().zzd("Event filter had no event name. Audience definition ignored. appId, audienceId, filterId", zzei.zzl(str), Integer.valueOf(iZzb), String.valueOf(next3.zza() ? Integer.valueOf(next3.zzb()) : null));
                                                it = it2;
                                            } else {
                                                byte[] bArrZzbp2 = next3.zzbp();
                                                it = it2;
                                                ContentValues contentValues2 = new ContentValues();
                                                contentValues2.put("app_id", str);
                                                contentValues2.put("audience_id", Integer.valueOf(iZzb));
                                                contentValues2.put("filter_id", next3.zza() ? Integer.valueOf(next3.zzb()) : null);
                                                contentValues2.put("event_name", next3.zzc());
                                                contentValues2.put("session_scoped", next3.zzk() ? Boolean.valueOf(next3.zzm()) : null);
                                                contentValues2.put("data", bArrZzbp2);
                                                try {
                                                    if (zze().insertWithOnConflict("event_filters", null, contentValues2, 5) == -1) {
                                                        this.zzx.zzat().zzb().zzb("Failed to insert event filter (got -1). appId", zzei.zzl(str));
                                                    }
                                                    it2 = it;
                                                } catch (SQLiteException e2) {
                                                    this.zzx.zzat().zzb().zzc("Error storing event filter. appId", zzei.zzl(str), e2);
                                                }
                                            }
                                        }
                                        zzX();
                                        zzg();
                                        Preconditions.checkNotEmpty(str);
                                        SQLiteDatabase sQLiteDatabaseZze3 = zze();
                                        String str7 = str6;
                                        sQLiteDatabaseZze3.delete("property_filters", str7, new String[]{str, String.valueOf(iZzb)});
                                        sQLiteDatabaseZze3.delete("event_filters", str7, new String[]{str, String.valueOf(iZzb)});
                                        str6 = str7;
                                        it2 = it;
                                        break;
                                    }
                                }
                                if (!it4.next().zza()) {
                                    this.zzx.zzat().zze().zzc("Property filter with no ID. Audience definition ignored. appId, audienceId", zzei.zzl(str), Integer.valueOf(iZzb));
                                    break;
                                }
                            }
                        }
                    }
                } else {
                    try {
                        this.zzx.zzat().zze().zzb("Audience with no ID. appId", zzei.zzl(str));
                    } catch (Throwable th) {
                        th = th;
                        sQLiteDatabaseZze.endTransaction();
                        throw th;
                    }
                }
            }
            ArrayList arrayList = new ArrayList();
            for (com.google.android.gms.internal.measurement.zzbu zzbuVar : list) {
                arrayList.add(zzbuVar.zza() ? Integer.valueOf(zzbuVar.zzb()) : null);
            }
            Preconditions.checkNotEmpty(str);
            zzX();
            zzg();
            SQLiteDatabase sQLiteDatabaseZze4 = zze();
            try {
                long jZzZ = zzZ("select count(1) from audience_filter_values where app_id=?", new String[]{str});
                int iMax = Math.max(0, Math.min(2000, this.zzx.zzc().zzk(str, zzdw.zzE)));
                if (jZzZ > iMax) {
                    ArrayList arrayList2 = new ArrayList();
                    int i5 = 0;
                    while (true) {
                        if (i5 >= arrayList.size()) {
                            String strJoin = TextUtils.join(",", arrayList2);
                            StringBuilder sb = new StringBuilder(String.valueOf(strJoin).length() + 2);
                            sb.append("(");
                            sb.append(strJoin);
                            sb.append(")");
                            String string = sb.toString();
                            StringBuilder sb2 = new StringBuilder(String.valueOf(string).length() + 140);
                            sb2.append("audience_id in (select audience_id from audience_filter_values where app_id=? and audience_id not in ");
                            sb2.append(string);
                            sb2.append(" order by rowid desc limit -1 offset ?)");
                            sQLiteDatabaseZze4.delete("audience_filter_values", sb2.toString(), new String[]{str, Integer.toString(iMax)});
                            break;
                        }
                        Integer num = (Integer) arrayList.get(i5);
                        if (num == null) {
                            break;
                        }
                        arrayList2.add(Integer.toString(num.intValue()));
                        i5++;
                    }
                }
            } catch (SQLiteException e3) {
                this.zzx.zzat().zzb().zzc("Database error querying filters. appId", zzei.zzl(str), e3);
            }
            sQLiteDatabaseZze.setTransactionSuccessful();
            sQLiteDatabaseZze.endTransaction();
        } catch (Throwable th2) {
            th = th2;
        }
    }

    protected final boolean zzK() {
        Context contextZzaw = this.zzx.zzaw();
        this.zzx.zzc();
        return contextZzaw.getDatabasePath("google_app_measurement.db").exists();
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Not initialized variable reg: 4, insn: 0x024b: MOVE (r3 I:??[OBJECT, ARRAY]) = (r4 I:??[OBJECT, ARRAY]), block:B:108:0x024b */
    /* JADX WARN: Type inference failed for: r4v0 */
    /* JADX WARN: Type inference failed for: r4v10 */
    /* JADX WARN: Type inference failed for: r4v13 */
    /* JADX WARN: Type inference failed for: r4v2, types: [android.database.Cursor] */
    /* JADX WARN: Type inference failed for: r4v3, types: [boolean] */
    public final void zzU(String str, long j, long j2, zzkc zzkcVar) throws Throwable {
        ?? IsEmpty;
        Cursor cursor;
        String str2;
        Cursor cursorRawQuery;
        String string;
        char c;
        String str3;
        String[] strArr;
        Preconditions.checkNotNull(zzkcVar);
        zzg();
        zzX();
        Cursor cursor2 = null;
        string = null;
        string = null;
        String string2 = null;
        try {
            try {
                SQLiteDatabase sQLiteDatabaseZze = zze();
                IsEmpty = TextUtils.isEmpty(null);
                try {
                    if (IsEmpty != 0) {
                        String[] strArr2 = j2 != -1 ? new String[]{String.valueOf(j2), String.valueOf(j)} : new String[]{String.valueOf(j)};
                        str2 = j2 != -1 ? "rowid <= ? and " : "";
                        StringBuilder sb = new StringBuilder(str2.length() + 148);
                        sb.append("select app_id, metadata_fingerprint from raw_events where ");
                        sb.append(str2);
                        sb.append("app_id in (select app_id from apps where config_fetched_time >= ?) order by rowid limit 1;");
                        cursorRawQuery = sQLiteDatabaseZze.rawQuery(sb.toString(), strArr2);
                        if (!cursorRawQuery.moveToFirst()) {
                            if (cursorRawQuery != null) {
                                cursorRawQuery.close();
                                return;
                            }
                            return;
                        } else {
                            string2 = cursorRawQuery.getString(0);
                            string = cursorRawQuery.getString(1);
                            cursorRawQuery.close();
                        }
                    } else {
                        String[] strArr3 = j2 != -1 ? new String[]{null, String.valueOf(j2)} : new String[]{null};
                        str2 = j2 != -1 ? " and rowid <= ?" : "";
                        StringBuilder sb2 = new StringBuilder(str2.length() + 84);
                        sb2.append("select metadata_fingerprint from raw_events where app_id = ?");
                        sb2.append(str2);
                        sb2.append(" order by rowid limit 1;");
                        cursorRawQuery = sQLiteDatabaseZze.rawQuery(sb2.toString(), strArr3);
                        if (!cursorRawQuery.moveToFirst()) {
                            if (cursorRawQuery != null) {
                                cursorRawQuery.close();
                                return;
                            }
                            return;
                        }
                        string = cursorRawQuery.getString(0);
                        cursorRawQuery.close();
                    }
                    Cursor cursor3 = cursorRawQuery;
                    String str4 = string;
                    try {
                        Cursor cursorQuery = sQLiteDatabaseZze.query("raw_events_metadata", new String[]{"metadata"}, "app_id = ? and metadata_fingerprint = ?", new String[]{string2, str4}, null, null, "rowid", "2");
                        try {
                            if (!cursorQuery.moveToFirst()) {
                                this.zzx.zzat().zzb().zzb("Raw event metadata record is missing. appId", zzei.zzl(string2));
                                if (cursorQuery != null) {
                                    cursorQuery.close();
                                    return;
                                }
                                return;
                            }
                            try {
                                try {
                                    com.google.android.gms.internal.measurement.zzdj zzdjVarZzaA = ((com.google.android.gms.internal.measurement.zzdi) zzkf.zzt(com.google.android.gms.internal.measurement.zzdj.zzaj(), cursorQuery.getBlob(0))).zzaA();
                                    if (cursorQuery.moveToNext()) {
                                        this.zzx.zzat().zze().zzb("Get multiple raw event metadata records, expected one. appId", zzei.zzl(string2));
                                    }
                                    cursorQuery.close();
                                    Preconditions.checkNotNull(zzdjVarZzaA);
                                    zzkcVar.zza = zzdjVarZzaA;
                                    if (j2 != -1) {
                                        c = 1;
                                        str3 = "app_id = ? and metadata_fingerprint = ? and rowid <= ?";
                                        strArr = new String[]{string2, str4, String.valueOf(j2)};
                                    } else {
                                        c = 1;
                                        str3 = "app_id = ? and metadata_fingerprint = ?";
                                        strArr = new String[]{string2, str4};
                                    }
                                    String[] strArr4 = new String[4];
                                    strArr4[0] = "rowid";
                                    strArr4[c] = AppMeasurementSdk.ConditionalUserProperty.NAME;
                                    strArr4[2] = "timestamp";
                                    strArr4[3] = "data";
                                    Cursor cursorQuery2 = sQLiteDatabaseZze.query("raw_events", strArr4, str3, strArr, null, null, "rowid", null);
                                    if (!cursorQuery2.moveToFirst()) {
                                        this.zzx.zzat().zze().zzb("Raw event data disappeared while in transaction. appId", zzei.zzl(string2));
                                        if (cursorQuery2 != null) {
                                            cursorQuery2.close();
                                            return;
                                        }
                                        return;
                                    }
                                    do {
                                        long j3 = cursorQuery2.getLong(0);
                                        try {
                                            com.google.android.gms.internal.measurement.zzda zzdaVar = (com.google.android.gms.internal.measurement.zzda) zzkf.zzt(com.google.android.gms.internal.measurement.zzdb.zzk(), cursorQuery2.getBlob(3));
                                            zzdaVar.zzl(cursorQuery2.getString(1));
                                            zzdaVar.zzo(cursorQuery2.getLong(2));
                                            if (!zzkcVar.zza(j3, zzdaVar.zzaA())) {
                                                if (cursorQuery2 != null) {
                                                    cursorQuery2.close();
                                                    return;
                                                }
                                                return;
                                            }
                                        } catch (IOException e) {
                                            this.zzx.zzat().zzb().zzc("Data loss. Failed to merge raw event. appId", zzei.zzl(string2), e);
                                        }
                                    } while (cursorQuery2.moveToNext());
                                    if (cursorQuery2 != null) {
                                        cursorQuery2.close();
                                    }
                                } catch (IOException e2) {
                                    this.zzx.zzat().zzb().zzc("Data loss. Failed to merge raw event metadata. appId", zzei.zzl(string2), e2);
                                    if (cursorQuery != null) {
                                        cursorQuery.close();
                                    }
                                }
                            } catch (SQLiteException e3) {
                                e = e3;
                                IsEmpty = cursorQuery;
                                this.zzx.zzat().zzb().zzc("Data loss. Error selecting raw event. appId", zzei.zzl(string2), e);
                                if (IsEmpty != 0) {
                                    IsEmpty.close();
                                }
                            } catch (Throwable th) {
                                th = th;
                                cursor2 = cursorQuery;
                                if (cursor2 != null) {
                                    cursor2.close();
                                }
                                throw th;
                            }
                        } catch (SQLiteException e4) {
                            e = e4;
                        } catch (Throwable th2) {
                            th = th2;
                        }
                    } catch (SQLiteException e5) {
                        e = e5;
                        IsEmpty = cursor3;
                    } catch (Throwable th3) {
                        th = th3;
                        cursor2 = cursor3;
                    }
                } catch (SQLiteException e6) {
                    e = e6;
                }
            } catch (Throwable th4) {
                th = th4;
                cursor2 = cursor;
            }
        } catch (SQLiteException e7) {
            e = e7;
            IsEmpty = 0;
        } catch (Throwable th5) {
            th = th5;
        }
    }

    @Override // com.google.android.gms.measurement.internal.zzjv
    protected final boolean zzaz() {
        return false;
    }

    public final void zzb() {
        zzX();
        zze().beginTransaction();
    }

    public final void zzc() {
        zzX();
        zze().setTransactionSuccessful();
    }

    public final void zzd() {
        zzX();
        zze().endTransaction();
    }

    final SQLiteDatabase zze() {
        zzg();
        try {
            return this.zzj.getWritableDatabase();
        } catch (SQLiteException e) {
            this.zzx.zzat().zze().zzb("Error opening database", e);
            throw e;
        }
    }

    /* JADX WARN: Code duplicated, block: B:65:0x0172  */
    public final zzao zzf(String str, String str2) throws Throwable {
        Cursor cursor;
        Cursor cursor2;
        Boolean boolValueOf;
        Preconditions.checkNotEmpty(str);
        Preconditions.checkNotEmpty(str2);
        zzg();
        zzX();
        Cursor cursor3 = null;
        try {
            Cursor cursorQuery = zze().query("events", (String[]) new ArrayList(Arrays.asList("lifetime_count", "current_bundle_count", "last_fire_timestamp", "last_bundled_timestamp", "last_bundled_day", "last_sampled_complex_event_id", "last_sampling_rate", "last_exempt_from_sampling", "current_session_count")).toArray(new String[0]), "app_id=? and name=?", new String[]{str, str2}, null, null, null);
            try {
                if (!cursorQuery.moveToFirst()) {
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    return null;
                }
                long j = cursorQuery.getLong(0);
                long j2 = cursorQuery.getLong(1);
                long j3 = cursorQuery.getLong(2);
                long j4 = cursorQuery.isNull(3) ? 0L : cursorQuery.getLong(3);
                Long lValueOf = cursorQuery.isNull(4) ? null : Long.valueOf(cursorQuery.getLong(4));
                Long lValueOf2 = cursorQuery.isNull(5) ? null : Long.valueOf(cursorQuery.getLong(5));
                Long lValueOf3 = cursorQuery.isNull(6) ? null : Long.valueOf(cursorQuery.getLong(6));
                if (cursorQuery.isNull(7)) {
                    boolValueOf = null;
                } else {
                    boolValueOf = Boolean.valueOf(cursorQuery.getLong(7) == 1);
                }
                cursor2 = cursorQuery;
                try {
                    zzao zzaoVar = new zzao(str, str2, j, j2, cursorQuery.isNull(8) ? 0L : cursorQuery.getLong(8), j3, j4, lValueOf, lValueOf2, lValueOf3, boolValueOf);
                    if (cursor2.moveToNext()) {
                        this.zzx.zzat().zzb().zzb("Got multiple records for event aggregates, expected one. appId", zzei.zzl(str));
                    }
                    if (cursor2 != null) {
                        cursor2.close();
                    }
                    return zzaoVar;
                } catch (SQLiteException e) {
                    e = e;
                } catch (Throwable th) {
                    th = th;
                    cursor3 = cursor2;
                    if (cursor3 != null) {
                        cursor3.close();
                    }
                    throw th;
                }
            } catch (SQLiteException e2) {
                e = e2;
                cursor2 = cursorQuery;
            } catch (Throwable th2) {
                th = th2;
                cursor2 = cursorQuery;
            }
            cursor = cursor2;
        } catch (SQLiteException e3) {
            e = e3;
            cursor = null;
        } catch (Throwable th3) {
            th = th3;
        }
        try {
            this.zzx.zzat().zzb().zzd("Error querying events. appId", zzei.zzl(str), this.zzx.zzm().zzc(str2), e);
            if (cursor != null) {
                cursor.close();
            }
            return null;
        } catch (Throwable th4) {
            th = th4;
            cursor3 = cursor;
            if (cursor3 != null) {
                cursor3.close();
            }
            throw th;
        }
    }

    public final void zzh(zzao zzaoVar) {
        Preconditions.checkNotNull(zzaoVar);
        zzg();
        zzX();
        ContentValues contentValues = new ContentValues();
        contentValues.put("app_id", zzaoVar.zza);
        contentValues.put(AppMeasurementSdk.ConditionalUserProperty.NAME, zzaoVar.zzb);
        contentValues.put("lifetime_count", Long.valueOf(zzaoVar.zzc));
        contentValues.put("current_bundle_count", Long.valueOf(zzaoVar.zzd));
        contentValues.put("last_fire_timestamp", Long.valueOf(zzaoVar.zzf));
        contentValues.put("last_bundled_timestamp", Long.valueOf(zzaoVar.zzg));
        contentValues.put("last_bundled_day", zzaoVar.zzh);
        contentValues.put("last_sampled_complex_event_id", zzaoVar.zzi);
        contentValues.put("last_sampling_rate", zzaoVar.zzj);
        contentValues.put("current_session_count", Long.valueOf(zzaoVar.zze));
        Boolean bool = zzaoVar.zzk;
        contentValues.put("last_exempt_from_sampling", (bool == null || !bool.booleanValue()) ? null : 1L);
        try {
            if (zze().insertWithOnConflict("events", null, contentValues, 5) == -1) {
                this.zzx.zzat().zzb().zzb("Failed to insert/update event aggregates (got -1). appId", zzei.zzl(zzaoVar.zza));
            }
        } catch (SQLiteException e) {
            this.zzx.zzat().zzb().zzc("Error storing event aggregates. appId", zzei.zzl(zzaoVar.zza), e);
        }
    }

    public final void zzi(String str, String str2) {
        Preconditions.checkNotEmpty(str);
        Preconditions.checkNotEmpty(str2);
        zzg();
        zzX();
        try {
            zze().delete("user_attributes", "app_id=? and name=?", new String[]{str, str2});
        } catch (SQLiteException e) {
            this.zzx.zzat().zzb().zzd("Error deleting user property. appId", zzei.zzl(str), this.zzx.zzm().zze(str2), e);
        }
    }

    public final boolean zzj(zzki zzkiVar) {
        Preconditions.checkNotNull(zzkiVar);
        zzg();
        zzX();
        if (zzk(zzkiVar.zza, zzkiVar.zzc) == null) {
            if (zzkk.zzh(zzkiVar.zzc)) {
                if (zzZ("select count(1) from user_attributes where app_id=? and name not like '!_%' escape '!'", new String[]{zzkiVar.zza}) >= this.zzx.zzc().zzl(zzkiVar.zza, zzdw.zzF, 25, 100)) {
                    return false;
                }
            } else if (!"_npa".equals(zzkiVar.zzc)) {
                long jZzZ = zzZ("select count(1) from user_attributes where app_id=? and origin=? AND name like '!_%' escape '!'", new String[]{zzkiVar.zza, zzkiVar.zzb});
                this.zzx.zzc();
                if (jZzZ >= 25) {
                    return false;
                }
            }
        }
        ContentValues contentValues = new ContentValues();
        contentValues.put("app_id", zzkiVar.zza);
        contentValues.put("origin", zzkiVar.zzb);
        contentValues.put(AppMeasurementSdk.ConditionalUserProperty.NAME, zzkiVar.zzc);
        contentValues.put("set_timestamp", Long.valueOf(zzkiVar.zzd));
        zzV(contentValues, "value", zzkiVar.zze);
        try {
            if (zze().insertWithOnConflict("user_attributes", null, contentValues, 5) == -1) {
                this.zzx.zzat().zzb().zzb("Failed to insert/update user property (got -1). appId", zzei.zzl(zzkiVar.zza));
            }
        } catch (SQLiteException e) {
            this.zzx.zzat().zzb().zzc("Error storing user property. appId", zzei.zzl(zzkiVar.zza), e);
        }
        return true;
    }

    public final zzki zzk(String str, String str2) throws Throwable {
        Cursor cursorQuery;
        Preconditions.checkNotEmpty(str);
        Preconditions.checkNotEmpty(str2);
        zzg();
        zzX();
        Cursor cursor = null;
        try {
            cursorQuery = zze().query("user_attributes", new String[]{"set_timestamp", "value", "origin"}, "app_id=? and name=?", new String[]{str, str2}, null, null, null);
            try {
                try {
                    if (!cursorQuery.moveToFirst()) {
                        if (cursorQuery != null) {
                            cursorQuery.close();
                        }
                        return null;
                    }
                    long j = cursorQuery.getLong(0);
                    Object objZzA = zzA(cursorQuery, 1);
                    if (objZzA == null) {
                        if (cursorQuery != null) {
                            cursorQuery.close();
                        }
                        return null;
                    }
                    zzki zzkiVar = new zzki(str, cursorQuery.getString(2), str2, j, objZzA);
                    if (cursorQuery.moveToNext()) {
                        this.zzx.zzat().zzb().zzb("Got multiple records for user property, expected one. appId", zzei.zzl(str));
                    }
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    return zzkiVar;
                } catch (SQLiteException e) {
                    e = e;
                    this.zzx.zzat().zzb().zzd("Error querying user property. appId", zzei.zzl(str), this.zzx.zzm().zze(str2), e);
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    return null;
                }
            } catch (Throwable th) {
                th = th;
                cursor = cursorQuery;
            }
        } catch (SQLiteException e2) {
            e = e2;
            cursorQuery = null;
        } catch (Throwable th2) {
            th = th2;
        }
        th = th;
        cursor = cursorQuery;
        if (cursor != null) {
            cursor.close();
        }
        throw th;
    }

    public final List<zzki> zzl(String str) {
        Preconditions.checkNotEmpty(str);
        zzg();
        zzX();
        ArrayList arrayList = new ArrayList();
        Cursor cursorQuery = null;
        try {
            this.zzx.zzc();
            cursorQuery = zze().query("user_attributes", new String[]{AppMeasurementSdk.ConditionalUserProperty.NAME, "origin", "set_timestamp", "value"}, "app_id=?", new String[]{str}, null, null, "rowid", "1000");
            if (!cursorQuery.moveToFirst()) {
                return arrayList;
            }
            do {
                String string = cursorQuery.getString(0);
                String string2 = cursorQuery.getString(1);
                if (string2 == null) {
                    string2 = "";
                }
                String str2 = string2;
                long j = cursorQuery.getLong(2);
                Object objZzA = zzA(cursorQuery, 3);
                if (objZzA == null) {
                    this.zzx.zzat().zzb().zzb("Read invalid user property value, ignoring it. appId", zzei.zzl(str));
                } else {
                    arrayList.add(new zzki(str, str2, string, j, objZzA));
                }
            } while (cursorQuery.moveToNext());
            return arrayList;
        } catch (SQLiteException e) {
            this.zzx.zzat().zzb().zzc("Error querying user properties. appId", zzei.zzl(str), e);
            return Collections.emptyList();
        } finally {
            if (cursorQuery != null) {
                cursorQuery.close();
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:48:0x0137  */
    /* JADX WARN: Code duplicated, block: B:52:0x013e  */
    public final List<zzki> zzm(String str, String str2, String str3) throws Throwable {
        Cursor cursor;
        String string;
        Preconditions.checkNotEmpty(str);
        zzg();
        zzX();
        ArrayList arrayList = new ArrayList();
        try {
            try {
                ArrayList arrayList2 = new ArrayList(3);
                try {
                    arrayList2.add(str);
                    StringBuilder sb = new StringBuilder("app_id=?");
                    if (TextUtils.isEmpty(str2)) {
                        string = str2;
                    } else {
                        string = str2;
                        try {
                            arrayList2.add(string);
                            sb.append(" and origin=?");
                        } catch (SQLiteException e) {
                            e = e;
                            cursor = null;
                            try {
                                this.zzx.zzat().zzb().zzd("(2)Error querying user properties", zzei.zzl(str), string, e);
                                List<zzki> listEmptyList = Collections.emptyList();
                                if (cursor != null) {
                                    cursor.close();
                                }
                                return listEmptyList;
                            } catch (Throwable th) {
                                th = th;
                                if (cursor != null) {
                                    cursor.close();
                                }
                                throw th;
                            }
                        }
                    }
                    if (!TextUtils.isEmpty(str3)) {
                        arrayList2.add(String.valueOf(str3).concat("*"));
                        sb.append(" and name glob ?");
                    }
                    String[] strArr = (String[]) arrayList2.toArray(new String[arrayList2.size()]);
                    SQLiteDatabase sQLiteDatabaseZze = zze();
                    String[] strArr2 = {AppMeasurementSdk.ConditionalUserProperty.NAME, "set_timestamp", "value", "origin"};
                    String string2 = sb.toString();
                    this.zzx.zzc();
                    Cursor cursorQuery = sQLiteDatabaseZze.query("user_attributes", strArr2, string2, strArr, null, null, "rowid", "1001");
                    try {
                        if (!cursorQuery.moveToFirst()) {
                            if (cursorQuery != null) {
                                cursorQuery.close();
                            }
                            return arrayList;
                        }
                        do {
                            int size = arrayList.size();
                            this.zzx.zzc();
                            if (size >= 1000) {
                                zzeg zzegVarZzb = this.zzx.zzat().zzb();
                                this.zzx.zzc();
                                zzegVarZzb.zzb("Read more than the max allowed user properties, ignoring excess", 1000);
                                break;
                            }
                            String string3 = cursorQuery.getString(0);
                            long j = cursorQuery.getLong(1);
                            Object objZzA = zzA(cursorQuery, 2);
                            string = cursorQuery.getString(3);
                            if (objZzA == null) {
                                this.zzx.zzat().zzb().zzd("(2)Read invalid user property value, ignoring it", zzei.zzl(str), string, str3);
                            } else {
                                arrayList.add(new zzki(str, string, string3, j, objZzA));
                            }
                        } while (cursorQuery.moveToNext());
                        if (cursorQuery != null) {
                            cursorQuery.close();
                        }
                        return arrayList;
                    } catch (SQLiteException e2) {
                        e = e2;
                        cursor = cursorQuery;
                        this.zzx.zzat().zzb().zzd("(2)Error querying user properties", zzei.zzl(str), string, e);
                        List<zzki> listEmptyList2 = Collections.emptyList();
                        if (cursor != null) {
                            cursor.close();
                        }
                        return listEmptyList2;
                    } catch (Throwable th2) {
                        th = th2;
                        cursor = cursorQuery;
                        if (cursor != null) {
                            cursor.close();
                        }
                        throw th;
                    }
                } catch (SQLiteException e3) {
                    e = e3;
                    string = str2;
                    cursor = null;
                    this.zzx.zzat().zzb().zzd("(2)Error querying user properties", zzei.zzl(str), string, e);
                    List<zzki> listEmptyList3 = Collections.emptyList();
                    if (cursor != null) {
                        cursor.close();
                    }
                    return listEmptyList3;
                }
            } catch (SQLiteException e4) {
                e = e4;
            }
        } catch (Throwable th3) {
            th = th3;
            cursor = null;
        }
    }

    public final boolean zzn(zzaa zzaaVar) {
        Preconditions.checkNotNull(zzaaVar);
        zzg();
        zzX();
        String str = zzaaVar.zza;
        Preconditions.checkNotNull(str);
        if (zzk(str, zzaaVar.zzc.zzb) == null) {
            long jZzZ = zzZ("SELECT COUNT(1) FROM conditional_properties WHERE app_id=?", new String[]{str});
            this.zzx.zzc();
            if (jZzZ >= 1000) {
                return false;
            }
        }
        ContentValues contentValues = new ContentValues();
        contentValues.put("app_id", str);
        contentValues.put("origin", zzaaVar.zzb);
        contentValues.put(AppMeasurementSdk.ConditionalUserProperty.NAME, zzaaVar.zzc.zzb);
        zzV(contentValues, "value", Preconditions.checkNotNull(zzaaVar.zzc.zza()));
        contentValues.put(AppMeasurementSdk.ConditionalUserProperty.ACTIVE, Boolean.valueOf(zzaaVar.zze));
        contentValues.put(AppMeasurementSdk.ConditionalUserProperty.TRIGGER_EVENT_NAME, zzaaVar.zzf);
        contentValues.put(AppMeasurementSdk.ConditionalUserProperty.TRIGGER_TIMEOUT, Long.valueOf(zzaaVar.zzh));
        contentValues.put("timed_out_event", this.zzx.zzl().zzX(zzaaVar.zzg));
        contentValues.put(AppMeasurementSdk.ConditionalUserProperty.CREATION_TIMESTAMP, Long.valueOf(zzaaVar.zzd));
        contentValues.put("triggered_event", this.zzx.zzl().zzX(zzaaVar.zzi));
        contentValues.put(AppMeasurementSdk.ConditionalUserProperty.TRIGGERED_TIMESTAMP, Long.valueOf(zzaaVar.zzc.zzc));
        contentValues.put(AppMeasurementSdk.ConditionalUserProperty.TIME_TO_LIVE, Long.valueOf(zzaaVar.zzj));
        contentValues.put("expired_event", this.zzx.zzl().zzX(zzaaVar.zzk));
        try {
            if (zze().insertWithOnConflict("conditional_properties", null, contentValues, 5) == -1) {
                this.zzx.zzat().zzb().zzb("Failed to insert/update conditional user property (got -1)", zzei.zzl(str));
            }
        } catch (SQLiteException e) {
            this.zzx.zzat().zzb().zzc("Error storing conditional user property", zzei.zzl(str), e);
        }
        return true;
    }

    /* JADX WARN: Code duplicated, block: B:32:0x015b  */
    /* JADX WARN: Not initialized variable reg: 10, insn: 0x0158: MOVE (r9 I:??[OBJECT, ARRAY]) = (r10 I:??[OBJECT, ARRAY]), block:B:30:0x0158 */
    public final zzaa zzo(String str, String str2) throws Throwable {
        Cursor cursorQuery;
        Cursor cursor;
        Preconditions.checkNotEmpty(str);
        Preconditions.checkNotEmpty(str2);
        zzg();
        zzX();
        Cursor cursor2 = null;
        try {
            try {
                cursorQuery = zze().query("conditional_properties", new String[]{"origin", "value", AppMeasurementSdk.ConditionalUserProperty.ACTIVE, AppMeasurementSdk.ConditionalUserProperty.TRIGGER_EVENT_NAME, AppMeasurementSdk.ConditionalUserProperty.TRIGGER_TIMEOUT, "timed_out_event", AppMeasurementSdk.ConditionalUserProperty.CREATION_TIMESTAMP, "triggered_event", AppMeasurementSdk.ConditionalUserProperty.TRIGGERED_TIMESTAMP, AppMeasurementSdk.ConditionalUserProperty.TIME_TO_LIVE, "expired_event"}, "app_id=? and name=?", new String[]{str, str2}, null, null, null);
                try {
                    if (!cursorQuery.moveToFirst()) {
                        if (cursorQuery != null) {
                            cursorQuery.close();
                        }
                        return null;
                    }
                    String string = cursorQuery.getString(0);
                    Object objZzA = zzA(cursorQuery, 1);
                    boolean z = cursorQuery.getInt(2) != 0;
                    zzaa zzaaVar = new zzaa(str, string, new zzkg(str2, cursorQuery.getLong(8), objZzA, string), cursorQuery.getLong(6), z, cursorQuery.getString(3), (zzas) this.zza.zzn().zzk(cursorQuery.getBlob(5), zzas.CREATOR), cursorQuery.getLong(4), (zzas) this.zza.zzn().zzk(cursorQuery.getBlob(7), zzas.CREATOR), cursorQuery.getLong(9), (zzas) this.zza.zzn().zzk(cursorQuery.getBlob(10), zzas.CREATOR));
                    if (cursorQuery.moveToNext()) {
                        this.zzx.zzat().zzb().zzc("Got multiple records for conditional property, expected one", zzei.zzl(str), this.zzx.zzm().zze(str2));
                    }
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    return zzaaVar;
                } catch (SQLiteException e) {
                    e = e;
                    this.zzx.zzat().zzb().zzd("Error querying conditional property", zzei.zzl(str), this.zzx.zzm().zze(str2), e);
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    return null;
                }
            } catch (Throwable th) {
                th = th;
                cursor2 = cursor;
                if (cursor2 != null) {
                    cursor2.close();
                }
                throw th;
            }
        } catch (SQLiteException e2) {
            e = e2;
            cursorQuery = null;
        } catch (Throwable th2) {
            th = th2;
            if (cursor2 != null) {
                cursor2.close();
            }
            throw th;
        }
    }

    public final int zzp(String str, String str2) {
        Preconditions.checkNotEmpty(str);
        Preconditions.checkNotEmpty(str2);
        zzg();
        zzX();
        try {
            return zze().delete("conditional_properties", "app_id=? and name=?", new String[]{str, str2});
        } catch (SQLiteException e) {
            this.zzx.zzat().zzb().zzd("Error deleting conditional property", zzei.zzl(str), this.zzx.zzm().zze(str2), e);
            return 0;
        }
    }

    public final List<zzaa> zzq(String str, String str2, String str3) {
        Preconditions.checkNotEmpty(str);
        zzg();
        zzX();
        ArrayList arrayList = new ArrayList(3);
        arrayList.add(str);
        StringBuilder sb = new StringBuilder("app_id=?");
        if (!TextUtils.isEmpty(str2)) {
            arrayList.add(str2);
            sb.append(" and origin=?");
        }
        if (!TextUtils.isEmpty(str3)) {
            arrayList.add(String.valueOf(str3).concat("*"));
            sb.append(" and name glob ?");
        }
        return zzr(sb.toString(), (String[]) arrayList.toArray(new String[arrayList.size()]));
    }

    /* JADX WARN: Code duplicated, block: B:36:0x0196  */
    public final List<zzaa> zzr(String str, String[] strArr) throws Throwable {
        Cursor cursor;
        int i;
        boolean z;
        zzg();
        zzX();
        ArrayList arrayList = new ArrayList();
        try {
            SQLiteDatabase sQLiteDatabaseZze = zze();
            String[] strArr2 = {"app_id", "origin", AppMeasurementSdk.ConditionalUserProperty.NAME, "value", AppMeasurementSdk.ConditionalUserProperty.ACTIVE, AppMeasurementSdk.ConditionalUserProperty.TRIGGER_EVENT_NAME, AppMeasurementSdk.ConditionalUserProperty.TRIGGER_TIMEOUT, "timed_out_event", AppMeasurementSdk.ConditionalUserProperty.CREATION_TIMESTAMP, "triggered_event", AppMeasurementSdk.ConditionalUserProperty.TRIGGERED_TIMESTAMP, AppMeasurementSdk.ConditionalUserProperty.TIME_TO_LIVE, "expired_event"};
            this.zzx.zzc();
            int i2 = 4;
            Cursor cursorQuery = sQLiteDatabaseZze.query("conditional_properties", strArr2, str, strArr, null, null, "rowid", "1001");
            try {
                if (!cursorQuery.moveToFirst()) {
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    return arrayList;
                }
                while (true) {
                    int size = arrayList.size();
                    this.zzx.zzc();
                    if (size >= 1000) {
                        zzeg zzegVarZzb = this.zzx.zzat().zzb();
                        this.zzx.zzc();
                        zzegVarZzb.zzb("Read more than the max allowed conditional properties, ignoring extra", 1000);
                        break;
                    }
                    String string = cursorQuery.getString(0);
                    String string2 = cursorQuery.getString(1);
                    String string3 = cursorQuery.getString(2);
                    Object objZzA = zzA(cursorQuery, 3);
                    if (cursorQuery.getInt(i2) != 0) {
                        i = 5;
                        z = true;
                    } else {
                        i = 5;
                        z = false;
                    }
                    String string4 = cursorQuery.getString(i);
                    long j = cursorQuery.getLong(6);
                    zzas zzasVar = (zzas) this.zza.zzn().zzk(cursorQuery.getBlob(7), zzas.CREATOR);
                    arrayList.add(new zzaa(string, string2, new zzkg(string3, cursorQuery.getLong(10), objZzA, string2), cursorQuery.getLong(8), z, string4, zzasVar, j, (zzas) this.zza.zzn().zzk(cursorQuery.getBlob(9), zzas.CREATOR), cursorQuery.getLong(11), (zzas) this.zza.zzn().zzk(cursorQuery.getBlob(12), zzas.CREATOR)));
                    if (!cursorQuery.moveToNext()) {
                        break;
                    }
                    i2 = 4;
                }
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                return arrayList;
            } catch (SQLiteException e) {
                e = e;
                cursor = cursorQuery;
                try {
                    this.zzx.zzat().zzb().zzb("Error querying conditional user property value", e);
                    List<zzaa> listEmptyList = Collections.emptyList();
                    if (cursor != null) {
                        cursor.close();
                    }
                    return listEmptyList;
                } catch (Throwable th) {
                    th = th;
                    if (cursor != null) {
                        cursor.close();
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
                cursor = cursorQuery;
                if (cursor != null) {
                    cursor.close();
                }
                throw th;
            }
        } catch (SQLiteException e2) {
            e = e2;
            cursor = null;
        } catch (Throwable th3) {
            th = th3;
            cursor = null;
        }
    }

    /* JADX WARN: Code duplicated, block: B:61:0x0288  */
    /* JADX WARN: Not initialized variable reg: 4, insn: 0x0285: MOVE (r3 I:??[OBJECT, ARRAY]) = (r4 I:??[OBJECT, ARRAY]), block:B:59:0x0285 */
    public final zzg zzs(String str) throws Throwable {
        Cursor cursorQuery;
        Cursor cursor;
        Preconditions.checkNotEmpty(str);
        zzg();
        zzX();
        Cursor cursor2 = null;
        try {
            try {
                cursorQuery = zze().query("apps", new String[]{"app_instance_id", "gmp_app_id", "resettable_device_id_hash", "last_bundle_index", "last_bundle_start_timestamp", "last_bundle_end_timestamp", "app_version", "app_store", "gmp_version", "dev_cert_hash", "measurement_enabled", "day", "daily_public_events_count", "daily_events_count", "daily_conversions_count", "config_fetched_time", "failed_config_fetch_time", "app_version_int", "firebase_instance_id", "daily_error_events_count", "daily_realtime_events_count", "health_monitor_sample", "android_id", "adid_reporting_enabled", "admob_app_id", "dynamite_version", "safelisted_events", "ga_app_id"}, "app_id=?", new String[]{str}, null, null, null);
                try {
                    if (!cursorQuery.moveToFirst()) {
                        if (cursorQuery != null) {
                            cursorQuery.close();
                        }
                        return null;
                    }
                    zzg zzgVar = new zzg(this.zza.zzR(), str);
                    zzgVar.zze(cursorQuery.getString(0));
                    zzgVar.zzg(cursorQuery.getString(1));
                    zzgVar.zzm(cursorQuery.getString(2));
                    zzgVar.zzH(cursorQuery.getLong(3));
                    zzgVar.zzq(cursorQuery.getLong(4));
                    zzgVar.zzs(cursorQuery.getLong(5));
                    zzgVar.zzu(cursorQuery.getString(6));
                    zzgVar.zzy(cursorQuery.getString(7));
                    zzgVar.zzA(cursorQuery.getLong(8));
                    zzgVar.zzC(cursorQuery.getLong(9));
                    zzgVar.zzG(cursorQuery.isNull(10) || cursorQuery.getInt(10) != 0);
                    zzgVar.zzP(cursorQuery.getLong(11));
                    zzgVar.zzR(cursorQuery.getLong(12));
                    zzgVar.zzT(cursorQuery.getLong(13));
                    zzgVar.zzV(cursorQuery.getLong(14));
                    zzgVar.zzK(cursorQuery.getLong(15));
                    zzgVar.zzM(cursorQuery.getLong(16));
                    zzgVar.zzw(cursorQuery.isNull(17) ? -2147483648L : cursorQuery.getInt(17));
                    zzgVar.zzo(cursorQuery.getString(18));
                    zzgVar.zzZ(cursorQuery.getLong(19));
                    zzgVar.zzX(cursorQuery.getLong(20));
                    zzgVar.zzac(cursorQuery.getString(21));
                    if (!this.zzx.zzc().zzn(null, zzdw.zzav)) {
                        zzgVar.zzae(cursorQuery.isNull(22) ? 0L : cursorQuery.getLong(22));
                    }
                    zzgVar.zzag(cursorQuery.isNull(23) || cursorQuery.getInt(23) != 0);
                    zzgVar.zzi(cursorQuery.getString(24));
                    zzgVar.zzE(cursorQuery.isNull(25) ? 0L : cursorQuery.getLong(25));
                    if (!cursorQuery.isNull(26)) {
                        zzgVar.zzak(Arrays.asList(cursorQuery.getString(26).split(",", -1)));
                    }
                    zzmg.zzb();
                    if (this.zzx.zzc().zzn(str, zzdw.zzah)) {
                        zzgVar.zzk(cursorQuery.getString(27));
                    }
                    zzgVar.zzb();
                    if (cursorQuery.moveToNext()) {
                        this.zzx.zzat().zzb().zzb("Got multiple records for app, expected one. appId", zzei.zzl(str));
                    }
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    return zzgVar;
                } catch (SQLiteException e) {
                    e = e;
                    this.zzx.zzat().zzb().zzc("Error querying app. appId", zzei.zzl(str), e);
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    return null;
                }
            } catch (Throwable th) {
                th = th;
                cursor2 = cursor;
                if (cursor2 != null) {
                    cursor2.close();
                }
                throw th;
            }
        } catch (SQLiteException e2) {
            e = e2;
            cursorQuery = null;
        } catch (Throwable th2) {
            th = th2;
            if (cursor2 != null) {
                cursor2.close();
            }
            throw th;
        }
    }

    public final void zzt(zzg zzgVar) {
        Preconditions.checkNotNull(zzgVar);
        zzg();
        zzX();
        String strZzc = zzgVar.zzc();
        Preconditions.checkNotNull(strZzc);
        ContentValues contentValues = new ContentValues();
        contentValues.put("app_id", strZzc);
        contentValues.put("app_instance_id", zzgVar.zzd());
        contentValues.put("gmp_app_id", zzgVar.zzf());
        contentValues.put("resettable_device_id_hash", zzgVar.zzl());
        contentValues.put("last_bundle_index", Long.valueOf(zzgVar.zzI()));
        contentValues.put("last_bundle_start_timestamp", Long.valueOf(zzgVar.zzp()));
        contentValues.put("last_bundle_end_timestamp", Long.valueOf(zzgVar.zzr()));
        contentValues.put("app_version", zzgVar.zzt());
        contentValues.put("app_store", zzgVar.zzx());
        contentValues.put("gmp_version", Long.valueOf(zzgVar.zzz()));
        contentValues.put("dev_cert_hash", Long.valueOf(zzgVar.zzB()));
        contentValues.put("measurement_enabled", Boolean.valueOf(zzgVar.zzF()));
        contentValues.put("day", Long.valueOf(zzgVar.zzO()));
        contentValues.put("daily_public_events_count", Long.valueOf(zzgVar.zzQ()));
        contentValues.put("daily_events_count", Long.valueOf(zzgVar.zzS()));
        contentValues.put("daily_conversions_count", Long.valueOf(zzgVar.zzU()));
        contentValues.put("config_fetched_time", Long.valueOf(zzgVar.zzJ()));
        contentValues.put("failed_config_fetch_time", Long.valueOf(zzgVar.zzL()));
        contentValues.put("app_version_int", Long.valueOf(zzgVar.zzv()));
        contentValues.put("firebase_instance_id", zzgVar.zzn());
        contentValues.put("daily_error_events_count", Long.valueOf(zzgVar.zzY()));
        contentValues.put("daily_realtime_events_count", Long.valueOf(zzgVar.zzW()));
        contentValues.put("health_monitor_sample", zzgVar.zzaa());
        contentValues.put("android_id", Long.valueOf(zzgVar.zzad()));
        contentValues.put("adid_reporting_enabled", Boolean.valueOf(zzgVar.zzaf()));
        contentValues.put("admob_app_id", zzgVar.zzh());
        contentValues.put("dynamite_version", Long.valueOf(zzgVar.zzD()));
        List<String> listZzaj = zzgVar.zzaj();
        if (listZzaj != null) {
            if (listZzaj.size() == 0) {
                this.zzx.zzat().zze().zzb("Safelisted events should not be an empty list. appId", strZzc);
            } else {
                contentValues.put("safelisted_events", TextUtils.join(",", listZzaj));
            }
        }
        zzmg.zzb();
        if (this.zzx.zzc().zzn(strZzc, zzdw.zzah)) {
            contentValues.put("ga_app_id", zzgVar.zzj());
        }
        try {
            SQLiteDatabase sQLiteDatabaseZze = zze();
            if (sQLiteDatabaseZze.update("apps", contentValues, "app_id = ?", new String[]{strZzc}) == 0 && sQLiteDatabaseZze.insertWithOnConflict("apps", null, contentValues, 5) == -1) {
                this.zzx.zzat().zzb().zzb("Failed to insert/update app (got -1). appId", zzei.zzl(strZzc));
            }
        } catch (SQLiteException e) {
            this.zzx.zzat().zzb().zzc("Error storing app. appId", zzei.zzl(strZzc), e);
        }
    }

    public final zzag zzu(long j, String str, boolean z, boolean z2, boolean z3, boolean z4, boolean z5) {
        return zzv(j, str, 1L, false, false, z3, false, z5);
    }

    /* JADX WARN: Code duplicated, block: B:40:0x0137  */
    public final zzag zzv(long j, String str, long j2, boolean z, boolean z2, boolean z3, boolean z4, boolean z5) throws Throwable {
        Cursor cursor;
        Cursor cursorQuery;
        Preconditions.checkNotEmpty(str);
        zzg();
        zzX();
        String[] strArr = {str};
        zzag zzagVar = new zzag();
        try {
            try {
                SQLiteDatabase sQLiteDatabaseZze = zze();
                cursorQuery = sQLiteDatabaseZze.query("apps", new String[]{"day", "daily_events_count", "daily_public_events_count", "daily_conversions_count", "daily_error_events_count", "daily_realtime_events_count"}, "app_id=?", new String[]{str}, null, null, null);
                try {
                    if (!cursorQuery.moveToFirst()) {
                        this.zzx.zzat().zze().zzb("Not updating daily counts, app is not known. appId", zzei.zzl(str));
                        if (cursorQuery != null) {
                            cursorQuery.close();
                        }
                        return zzagVar;
                    }
                    if (cursorQuery.getLong(0) == j) {
                        zzagVar.zzb = cursorQuery.getLong(1);
                        zzagVar.zza = cursorQuery.getLong(2);
                        zzagVar.zzc = cursorQuery.getLong(3);
                        zzagVar.zzd = cursorQuery.getLong(4);
                        zzagVar.zze = cursorQuery.getLong(5);
                    }
                    if (z) {
                        zzagVar.zzb += j2;
                    }
                    if (z2) {
                        zzagVar.zza += j2;
                    }
                    if (z3) {
                        zzagVar.zzc += j2;
                    }
                    if (z4) {
                        zzagVar.zzd += j2;
                    }
                    if (z5) {
                        zzagVar.zze += j2;
                    }
                    ContentValues contentValues = new ContentValues();
                    contentValues.put("day", Long.valueOf(j));
                    contentValues.put("daily_public_events_count", Long.valueOf(zzagVar.zza));
                    contentValues.put("daily_events_count", Long.valueOf(zzagVar.zzb));
                    contentValues.put("daily_conversions_count", Long.valueOf(zzagVar.zzc));
                    contentValues.put("daily_error_events_count", Long.valueOf(zzagVar.zzd));
                    contentValues.put("daily_realtime_events_count", Long.valueOf(zzagVar.zze));
                    sQLiteDatabaseZze.update("apps", contentValues, "app_id=?", strArr);
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    return zzagVar;
                } catch (SQLiteException e) {
                    e = e;
                    this.zzx.zzat().zzb().zzc("Error updating daily counts. appId", zzei.zzl(str), e);
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    return zzagVar;
                }
            } catch (Throwable th) {
                th = th;
                if (0 != 0) {
                    cursor.close();
                }
                throw th;
            }
        } catch (SQLiteException e2) {
            e = e2;
            cursorQuery = null;
        } catch (Throwable th2) {
            th = th2;
            cursor = null;
            if (0 != 0) {
                cursor.close();
            }
            throw th;
        }
    }

    public final String zzw() throws Throwable {
        SQLiteException e;
        Cursor cursorRawQuery;
        Cursor cursor = null;
        try {
            cursorRawQuery = zze().rawQuery("select app_id from queue order by has_realtime desc, rowid asc limit 1;", null);
            try {
                try {
                    if (!cursorRawQuery.moveToFirst()) {
                        if (cursorRawQuery != null) {
                            cursorRawQuery.close();
                        }
                        return null;
                    }
                    String string = cursorRawQuery.getString(0);
                    if (cursorRawQuery != null) {
                        cursorRawQuery.close();
                    }
                    return string;
                } catch (SQLiteException e2) {
                    e = e2;
                    this.zzx.zzat().zzb().zzb("Database error getting next bundle app id", e);
                    if (cursorRawQuery != null) {
                        cursorRawQuery.close();
                    }
                    return null;
                }
            } catch (Throwable th) {
                cursor = cursorRawQuery;
                th = th;
            }
        } catch (SQLiteException e3) {
            e = e3;
            cursorRawQuery = null;
        } catch (Throwable th2) {
            th = th2;
        }
        cursor = cursorRawQuery;
        th = th;
        if (cursor != null) {
            cursor.close();
        }
        throw th;
    }

    public final boolean zzx() {
        return zzZ("select count(1) > 0 from queue where has_realtime = 1", null) != 0;
    }

    final void zzy() {
        zzg();
        zzX();
        if (zzK()) {
            long jZza = this.zzx.zzd().zzf.zza();
            long jElapsedRealtime = this.zzx.zzax().elapsedRealtime();
            long jAbs = Math.abs(jElapsedRealtime - jZza);
            this.zzx.zzc();
            if (jAbs > zzdw.zzx.zzb(null).longValue()) {
                this.zzx.zzd().zzf.zzb(jElapsedRealtime);
                zzg();
                zzX();
                if (zzK()) {
                    SQLiteDatabase sQLiteDatabaseZze = zze();
                    this.zzx.zzc();
                    int iDelete = sQLiteDatabaseZze.delete("queue", "abs(bundle_end_timestamp - ?) > cast(? as integer)", new String[]{String.valueOf(this.zzx.zzax().currentTimeMillis()), String.valueOf(zzae.zzA())});
                    if (iDelete > 0) {
                        this.zzx.zzat().zzk().zzb("Deleted stale rows. rowsDeleted", Integer.valueOf(iDelete));
                    }
                }
            }
        }
    }

    final void zzz(List<Long> list) {
        zzg();
        zzX();
        Preconditions.checkNotNull(list);
        Preconditions.checkNotZero(list.size());
        if (zzK()) {
            String strJoin = TextUtils.join(",", list);
            StringBuilder sb = new StringBuilder(String.valueOf(strJoin).length() + 2);
            sb.append("(");
            sb.append(strJoin);
            sb.append(")");
            String string = sb.toString();
            StringBuilder sb2 = new StringBuilder(String.valueOf(string).length() + 80);
            sb2.append("SELECT COUNT(1) FROM queue WHERE rowid IN ");
            sb2.append(string);
            sb2.append(" AND retry_count =  2147483647 LIMIT 1");
            if (zzZ(sb2.toString(), null) > 0) {
                this.zzx.zzat().zze().zza("The number of upload retries exceeds the limit. Will remain unchanged.");
            }
            try {
                SQLiteDatabase sQLiteDatabaseZze = zze();
                StringBuilder sb3 = new StringBuilder(String.valueOf(string).length() + 127);
                sb3.append("UPDATE queue SET retry_count = IFNULL(retry_count, 0) + 1 WHERE rowid IN ");
                sb3.append(string);
                sb3.append(" AND (retry_count IS NULL OR retry_count < ");
                sb3.append(Integer.MAX_VALUE);
                sb3.append(")");
                sQLiteDatabaseZze.execSQL(sb3.toString());
            } catch (SQLiteException e) {
                this.zzx.zzat().zzb().zzb("Error incrementing retry count. error", e);
            }
        }
    }
}
