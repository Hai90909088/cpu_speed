package com.google.android.gms.measurement.internal;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteException;
import android.text.TextUtils;
import androidx.collection.ArrayMap;
import com.google.android.gms.common.internal.Preconditions;
import com.google.firebase.analytics.FirebaseAnalytics;
import java.util.ArrayList;
import java.util.Map;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
public final class zzfc extends zzjv implements zzad {
    private final Map<String, Map<String, String>> zzb;
    private final Map<String, Map<String, Boolean>> zzc;
    private final Map<String, Map<String, Boolean>> zzd;
    private final Map<String, com.google.android.gms.internal.measurement.zzcp> zze;
    private final Map<String, Map<String, Integer>> zzf;
    private final Map<String, String> zzg;

    zzfc(zzkd zzkdVar) {
        super(zzkdVar);
        this.zzb = new ArrayMap();
        this.zzc = new ArrayMap();
        this.zzd = new ArrayMap();
        this.zze = new ArrayMap();
        this.zzg = new ArrayMap();
        this.zzf = new ArrayMap();
    }

    /* JADX WARN: Code duplicated, block: B:26:0x008a  */
    /* JADX WARN: Code duplicated, block: B:28:0x00a9  */
    /* JADX WARN: Code duplicated, block: B:33:0x00da  */
    private final void zzn(String str) throws Throwable {
        SQLiteException e;
        Cursor cursorQuery;
        byte[] blob;
        zzX();
        zzg();
        Preconditions.checkNotEmpty(str);
        if (this.zze.get(str) == null) {
            zzai zzaiVarZzi = this.zza.zzi();
            Preconditions.checkNotEmpty(str);
            zzaiVarZzi.zzg();
            zzaiVarZzi.zzX();
            Cursor cursor = null;
            try {
                cursorQuery = zzaiVarZzi.zze().query("apps", new String[]{"remote_config"}, "app_id=?", new String[]{str}, null, null, null);
                try {
                    try {
                        if (cursorQuery.moveToFirst()) {
                            blob = cursorQuery.getBlob(0);
                            if (cursorQuery.moveToNext()) {
                                zzaiVarZzi.zzx.zzat().zzb().zzb("Got multiple records for app config, expected one. appId", zzei.zzl(str));
                            }
                            if (cursorQuery != null) {
                                cursorQuery.close();
                            }
                        } else {
                            if (cursorQuery != null) {
                                cursorQuery.close();
                            }
                            blob = null;
                        }
                    } catch (SQLiteException e2) {
                        e = e2;
                        zzaiVarZzi.zzx.zzat().zzb().zzc("Error querying remote config. appId", zzei.zzl(str), e);
                        if (cursorQuery != null) {
                        }
                        blob = null;
                        if (blob == null) {
                            com.google.android.gms.internal.measurement.zzco zzcoVarZzbu = zzq(str, blob).zzbu();
                            zzo(str, zzcoVarZzbu);
                            this.zzb.put(str, zzr(zzcoVarZzbu.zzaA()));
                            this.zze.put(str, zzcoVarZzbu.zzaA());
                            this.zzg.put(str, null);
                            return;
                        }
                        this.zzb.put(str, null);
                        this.zzc.put(str, null);
                        this.zzd.put(str, null);
                        this.zze.put(str, null);
                        this.zzg.put(str, null);
                        this.zzf.put(str, null);
                    }
                } catch (Throwable th) {
                    th = th;
                    cursor = cursorQuery;
                    if (cursor != null) {
                        cursor.close();
                    }
                    throw th;
                }
            } catch (SQLiteException e3) {
                e = e3;
                cursorQuery = null;
            } catch (Throwable th2) {
                th = th2;
                if (cursor != null) {
                    cursor.close();
                }
                throw th;
            }
            if (blob == null) {
                com.google.android.gms.internal.measurement.zzco zzcoVarZzbu2 = zzq(str, blob).zzbu();
                zzo(str, zzcoVarZzbu2);
                this.zzb.put(str, zzr(zzcoVarZzbu2.zzaA()));
                this.zze.put(str, zzcoVarZzbu2.zzaA());
                this.zzg.put(str, null);
                return;
            }
            this.zzb.put(str, null);
            this.zzc.put(str, null);
            this.zzd.put(str, null);
            this.zze.put(str, null);
            this.zzg.put(str, null);
            this.zzf.put(str, null);
        }
    }

    private final void zzo(String str, com.google.android.gms.internal.measurement.zzco zzcoVar) {
        ArrayMap arrayMap = new ArrayMap();
        ArrayMap arrayMap2 = new ArrayMap();
        ArrayMap arrayMap3 = new ArrayMap();
        if (zzcoVar != null) {
            for (int i = 0; i < zzcoVar.zza(); i++) {
                com.google.android.gms.internal.measurement.zzcm zzcmVarZzbu = zzcoVar.zzb(i).zzbu();
                if (TextUtils.isEmpty(zzcmVarZzbu.zza())) {
                    this.zzx.zzat().zze().zza("EventConfig contained null event name");
                } else {
                    String strZza = zzcmVarZzbu.zza();
                    String strZzb = zzgi.zzb(zzcmVarZzbu.zza());
                    if (!TextUtils.isEmpty(strZzb)) {
                        zzcmVarZzbu.zzb(strZzb);
                        zzcoVar.zzc(i, zzcmVarZzbu);
                    }
                    arrayMap.put(strZza, Boolean.valueOf(zzcmVarZzbu.zzc()));
                    arrayMap2.put(zzcmVarZzbu.zza(), Boolean.valueOf(zzcmVarZzbu.zzd()));
                    if (zzcmVarZzbu.zze()) {
                        if (zzcmVarZzbu.zzf() < 2 || zzcmVarZzbu.zzf() > 65535) {
                            this.zzx.zzat().zze().zzc("Invalid sampling rate. Event name, sample rate", zzcmVarZzbu.zza(), Integer.valueOf(zzcmVarZzbu.zzf()));
                        } else {
                            arrayMap3.put(zzcmVarZzbu.zza(), Integer.valueOf(zzcmVarZzbu.zzf()));
                        }
                    }
                }
            }
        }
        this.zzc.put(str, arrayMap);
        this.zzd.put(str, arrayMap2);
        this.zzf.put(str, arrayMap3);
    }

    private final com.google.android.gms.internal.measurement.zzcp zzq(String str, byte[] bArr) {
        if (bArr == null) {
            return com.google.android.gms.internal.measurement.zzcp.zzk();
        }
        try {
            com.google.android.gms.internal.measurement.zzcp zzcpVarZzaA = ((com.google.android.gms.internal.measurement.zzco) zzkf.zzt(com.google.android.gms.internal.measurement.zzcp.zzj(), bArr)).zzaA();
            this.zzx.zzat().zzk().zzc("Parsed config. version, gmp_app_id", zzcpVarZzaA.zza() ? Long.valueOf(zzcpVarZzaA.zzb()) : null, zzcpVarZzaA.zzc() ? zzcpVarZzaA.zzd() : null);
            return zzcpVarZzaA;
        } catch (com.google.android.gms.internal.measurement.zzic e) {
            this.zzx.zzat().zze().zzc("Unable to merge remote config. appId", zzei.zzl(str), e);
            return com.google.android.gms.internal.measurement.zzcp.zzk();
        } catch (RuntimeException e2) {
            this.zzx.zzat().zze().zzc("Unable to merge remote config. appId", zzei.zzl(str), e2);
            return com.google.android.gms.internal.measurement.zzcp.zzk();
        }
    }

    private static final Map<String, String> zzr(com.google.android.gms.internal.measurement.zzcp zzcpVar) {
        ArrayMap arrayMap = new ArrayMap();
        if (zzcpVar != null) {
            for (com.google.android.gms.internal.measurement.zzcr zzcrVar : zzcpVar.zze()) {
                arrayMap.put(zzcrVar.zza(), zzcrVar.zzb());
            }
        }
        return arrayMap;
    }

    @Override // com.google.android.gms.measurement.internal.zzad
    public final String zza(String str, String str2) throws Throwable {
        zzg();
        zzn(str);
        Map<String, String> map = this.zzb.get(str);
        if (map != null) {
            return map.get(str2);
        }
        return null;
    }

    @Override // com.google.android.gms.measurement.internal.zzjv
    protected final boolean zzaz() {
        return false;
    }

    protected final com.google.android.gms.internal.measurement.zzcp zzb(String str) throws Throwable {
        zzX();
        zzg();
        Preconditions.checkNotEmpty(str);
        zzn(str);
        return this.zze.get(str);
    }

    protected final String zzc(String str) {
        zzg();
        return this.zzg.get(str);
    }

    protected final void zzd(String str) {
        zzg();
        this.zzg.put(str, null);
    }

    final void zze(String str) {
        zzg();
        this.zze.remove(str);
    }

    final boolean zzf(String str) throws Throwable {
        zzg();
        com.google.android.gms.internal.measurement.zzcp zzcpVarZzb = zzb(str);
        if (zzcpVarZzb == null) {
            return false;
        }
        return zzcpVarZzb.zzi();
    }

    protected final boolean zzh(String str, byte[] bArr, String str2) throws Throwable {
        zzX();
        zzg();
        Preconditions.checkNotEmpty(str);
        com.google.android.gms.internal.measurement.zzco zzcoVarZzbu = zzq(str, bArr).zzbu();
        if (zzcoVarZzbu == null) {
            return false;
        }
        zzo(str, zzcoVarZzbu);
        this.zze.put(str, zzcoVarZzbu.zzaA());
        this.zzg.put(str, str2);
        this.zzb.put(str, zzr(zzcoVarZzbu.zzaA()));
        this.zza.zzi().zzJ(str, new ArrayList(zzcoVarZzbu.zzd()));
        try {
            zzcoVarZzbu.zze();
            bArr = zzcoVarZzbu.zzaA().zzbp();
        } catch (RuntimeException e) {
            this.zzx.zzat().zze().zzc("Unable to serialize reduced-size config. Storing full config instead. appId", zzei.zzl(str), e);
        }
        zzai zzaiVarZzi = this.zza.zzi();
        Preconditions.checkNotEmpty(str);
        zzaiVarZzi.zzg();
        zzaiVarZzi.zzX();
        ContentValues contentValues = new ContentValues();
        contentValues.put("remote_config", bArr);
        try {
            if (zzaiVarZzi.zze().update("apps", contentValues, "app_id = ?", new String[]{str}) == 0) {
                zzaiVarZzi.zzx.zzat().zzb().zzb("Failed to update remote config (got 0). appId", zzei.zzl(str));
            }
        } catch (SQLiteException e2) {
            zzaiVarZzi.zzx.zzat().zzb().zzc("Error storing remote config. appId", zzei.zzl(str), e2);
        }
        this.zze.put(str, zzcoVarZzbu.zzaA());
        return true;
    }

    final boolean zzi(String str, String str2) throws Throwable {
        Boolean bool;
        zzg();
        zzn(str);
        if (zzl(str) && zzkk.zzR(str2)) {
            return true;
        }
        if (zzm(str) && zzkk.zzh(str2)) {
            return true;
        }
        Map<String, Boolean> map = this.zzc.get(str);
        if (map == null || (bool = map.get(str2)) == null) {
            return false;
        }
        return bool.booleanValue();
    }

    final boolean zzj(String str, String str2) throws Throwable {
        Boolean bool;
        zzg();
        zzn(str);
        if (FirebaseAnalytics.Event.ECOMMERCE_PURCHASE.equals(str2) || FirebaseAnalytics.Event.PURCHASE.equals(str2) || FirebaseAnalytics.Event.REFUND.equals(str2)) {
            return true;
        }
        Map<String, Boolean> map = this.zzd.get(str);
        if (map == null || (bool = map.get(str2)) == null) {
            return false;
        }
        return bool.booleanValue();
    }

    final int zzk(String str, String str2) throws Throwable {
        Integer num;
        zzg();
        zzn(str);
        Map<String, Integer> map = this.zzf.get(str);
        if (map == null || (num = map.get(str2)) == null) {
            return 1;
        }
        return num.intValue();
    }

    final boolean zzl(String str) {
        return "1".equals(zza(str, "measurement.upload.blacklist_internal"));
    }

    final boolean zzm(String str) {
        return "1".equals(zza(str, "measurement.upload.blacklist_public"));
    }
}
