package com.google.android.gms.internal.measurement;

import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.StrictMode;
import android.util.Log;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nullable;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
public abstract class zzfg<T> {
    public static final /* synthetic */ int zzc = 0;
    private static final Object zzd = new Object();

    @Nullable
    private static volatile zzff zze = null;
    private static volatile boolean zzf = false;
    private static final AtomicReference<Collection<zzfg<?>>> zzg = new AtomicReference<>();
    private static final zzfi zzh = new zzfi(zzez.zza);
    private static final AtomicInteger zzj = new AtomicInteger();
    final zzfe zza;
    final String zzb;
    private final T zzi;
    private volatile int zzk = -1;
    private volatile T zzl;
    private final boolean zzm;

    /* JADX WARN: Multi-variable type inference failed */
    /* synthetic */ zzfg(zzfe zzfeVar, String str, Object obj, boolean z, zzfa zzfaVar) {
        if (zzfeVar.zzb == null) {
            throw new IllegalArgumentException("Must pass a valid SharedPreferences file name or ContentProvider URI");
        }
        this.zza = zzfeVar;
        this.zzb = str;
        this.zzi = obj;
        this.zzm = true;
    }

    @Deprecated
    public static void zzb(final Context context) {
        synchronized (zzd) {
            zzff zzffVar = zze;
            Context applicationContext = context.getApplicationContext();
            if (applicationContext != null) {
                context = applicationContext;
            }
            if (zzffVar == null || zzffVar.zza() != context) {
                zzen.zzd();
                zzfh.zzb();
                zzeu.zzc();
                zze = new zzek(context, zzfs.zza(new zzfo(context) { // from class: com.google.android.gms.internal.measurement.zzey
                    private final Context zza;

                    {
                        this.zza = context;
                    }

                    @Override // com.google.android.gms.internal.measurement.zzfo
                    public final Object zza() {
                        zzfm zzfmVarZzc;
                        Context contextCreateDeviceProtectedStorageContext = this.zza;
                        int i = zzfg.zzc;
                        String str = Build.TYPE;
                        String str2 = Build.TAGS;
                        if ((!str.equals("eng") && !str.equals("userdebug")) || (!str2.contains("dev-keys") && !str2.contains("test-keys"))) {
                            return zzfm.zzc();
                        }
                        if (zzej.zza() && !contextCreateDeviceProtectedStorageContext.isDeviceProtectedStorage()) {
                            contextCreateDeviceProtectedStorageContext = contextCreateDeviceProtectedStorageContext.createDeviceProtectedStorageContext();
                        }
                        StrictMode.ThreadPolicy threadPolicyAllowThreadDiskReads = StrictMode.allowThreadDiskReads();
                        try {
                            StrictMode.allowThreadDiskWrites();
                            try {
                                File file = new File(contextCreateDeviceProtectedStorageContext.getDir("phenotype_hermetic", 0), "overrides.txt");
                                zzfmVarZzc = file.exists() ? zzfm.zzd(file) : zzfm.zzc();
                            } catch (RuntimeException e) {
                                Log.e("HermeticFileOverrides", "no data dir", e);
                                zzfmVarZzc = zzfm.zzc();
                            }
                            StrictMode.setThreadPolicy(threadPolicyAllowThreadDiskReads);
                            if (!zzfmVarZzc.zza()) {
                                return zzfm.zzc();
                            }
                            File file2 = (File) zzfmVarZzc.zzb();
                            try {
                                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file2)));
                                try {
                                    HashMap map = new HashMap();
                                    HashMap map2 = new HashMap();
                                    while (true) {
                                        String line = bufferedReader.readLine();
                                        if (line == null) {
                                            String strValueOf = String.valueOf(file2);
                                            StringBuilder sb = new StringBuilder(String.valueOf(strValueOf).length() + 7);
                                            sb.append("Parsed ");
                                            sb.append(strValueOf);
                                            Log.i("HermeticFileOverrides", sb.toString());
                                            zzev zzevVar = new zzev(map);
                                            bufferedReader.close();
                                            return zzfm.zzd(zzevVar);
                                        }
                                        String[] strArrSplit = line.split(" ", 3);
                                        if (strArrSplit.length != 3) {
                                            Log.e("HermeticFileOverrides", line.length() != 0 ? "Invalid: ".concat(line) : new String("Invalid: "));
                                        } else {
                                            String str3 = new String(strArrSplit[0]);
                                            String strDecode = Uri.decode(new String(strArrSplit[1]));
                                            String strDecode2 = (String) map2.get(strArrSplit[2]);
                                            if (strDecode2 == null) {
                                                String str4 = new String(strArrSplit[2]);
                                                strDecode2 = Uri.decode(str4);
                                                if (strDecode2.length() < 1024 || strDecode2 == str4) {
                                                    map2.put(str4, strDecode2);
                                                }
                                            }
                                            if (!map.containsKey(str3)) {
                                                map.put(str3, new HashMap());
                                            }
                                            ((Map) map.get(str3)).put(strDecode, strDecode2);
                                        }
                                        throw new RuntimeException(e);
                                    }
                                } catch (Throwable th) {
                                    try {
                                        bufferedReader.close();
                                    } catch (Throwable th2) {
                                        zzfz.zza(th, th2);
                                    }
                                    throw th;
                                }
                            } catch (IOException e2) {
                                throw new RuntimeException(e2);
                            }
                        } catch (Throwable th3) {
                            StrictMode.setThreadPolicy(threadPolicyAllowThreadDiskReads);
                            throw th3;
                        }
                    }
                }));
                zzj.incrementAndGet();
            }
        }
    }

    static void zzc() {
        zzj.incrementAndGet();
    }

    abstract T zza(Object obj);

    public final String zzd() {
        String str = this.zza.zzd;
        return this.zzb;
    }

    /* JADX WARN: Code duplicated, block: B:40:0x00bd  */
    /* JADX WARN: Code duplicated, block: B:41:0x00be A[Catch: all -> 0x011e, TryCatch #0 {, blocks: (B:12:0x001c, B:14:0x0020, B:16:0x0026, B:18:0x003d, B:20:0x0049, B:22:0x0052, B:24:0x0064, B:26:0x006f, B:25:0x0069, B:47:0x00e4, B:49:0x00f4, B:51:0x010a, B:52:0x010d, B:53:0x0111, B:41:0x00be, B:43:0x00da, B:46:0x00e2, B:28:0x0074, B:30:0x007a, B:32:0x0088, B:36:0x00ad, B:38:0x00b7, B:34:0x009f, B:54:0x0116, B:55:0x011b, B:56:0x011c), top: B:63:0x001c }] */
    /* JADX WARN: Code duplicated, block: B:43:0x00da A[Catch: all -> 0x011e, TryCatch #0 {, blocks: (B:12:0x001c, B:14:0x0020, B:16:0x0026, B:18:0x003d, B:20:0x0049, B:22:0x0052, B:24:0x0064, B:26:0x006f, B:25:0x0069, B:47:0x00e4, B:49:0x00f4, B:51:0x010a, B:52:0x010d, B:53:0x0111, B:41:0x00be, B:43:0x00da, B:46:0x00e2, B:28:0x0074, B:30:0x007a, B:32:0x0088, B:36:0x00ad, B:38:0x00b7, B:34:0x009f, B:54:0x0116, B:55:0x011b, B:56:0x011c), top: B:63:0x001c }] */
    /* JADX WARN: Code duplicated, block: B:44:0x00df  */
    /* JADX WARN: Code duplicated, block: B:46:0x00e2 A[Catch: all -> 0x011e, TryCatch #0 {, blocks: (B:12:0x001c, B:14:0x0020, B:16:0x0026, B:18:0x003d, B:20:0x0049, B:22:0x0052, B:24:0x0064, B:26:0x006f, B:25:0x0069, B:47:0x00e4, B:49:0x00f4, B:51:0x010a, B:52:0x010d, B:53:0x0111, B:41:0x00be, B:43:0x00da, B:46:0x00e2, B:28:0x0074, B:30:0x007a, B:32:0x0088, B:36:0x00ad, B:38:0x00b7, B:34:0x009f, B:54:0x0116, B:55:0x011b, B:56:0x011c), top: B:63:0x001c }] */
    /* JADX WARN: Code duplicated, block: B:49:0x00f4 A[Catch: all -> 0x011e, TryCatch #0 {, blocks: (B:12:0x001c, B:14:0x0020, B:16:0x0026, B:18:0x003d, B:20:0x0049, B:22:0x0052, B:24:0x0064, B:26:0x006f, B:25:0x0069, B:47:0x00e4, B:49:0x00f4, B:51:0x010a, B:52:0x010d, B:53:0x0111, B:41:0x00be, B:43:0x00da, B:46:0x00e2, B:28:0x0074, B:30:0x007a, B:32:0x0088, B:36:0x00ad, B:38:0x00b7, B:34:0x009f, B:54:0x0116, B:55:0x011b, B:56:0x011c), top: B:63:0x001c }] */
    /* JADX WARN: Code duplicated, block: B:51:0x010a A[Catch: all -> 0x011e, TryCatch #0 {, blocks: (B:12:0x001c, B:14:0x0020, B:16:0x0026, B:18:0x003d, B:20:0x0049, B:22:0x0052, B:24:0x0064, B:26:0x006f, B:25:0x0069, B:47:0x00e4, B:49:0x00f4, B:51:0x010a, B:52:0x010d, B:53:0x0111, B:41:0x00be, B:43:0x00da, B:46:0x00e2, B:28:0x0074, B:30:0x007a, B:32:0x0088, B:36:0x00ad, B:38:0x00b7, B:34:0x009f, B:54:0x0116, B:55:0x011b, B:56:0x011c), top: B:63:0x001c }] */
    /* JADX WARN: Code duplicated, block: B:52:0x010d A[Catch: all -> 0x011e, TryCatch #0 {, blocks: (B:12:0x001c, B:14:0x0020, B:16:0x0026, B:18:0x003d, B:20:0x0049, B:22:0x0052, B:24:0x0064, B:26:0x006f, B:25:0x0069, B:47:0x00e4, B:49:0x00f4, B:51:0x010a, B:52:0x010d, B:53:0x0111, B:41:0x00be, B:43:0x00da, B:46:0x00e2, B:28:0x0074, B:30:0x007a, B:32:0x0088, B:36:0x00ad, B:38:0x00b7, B:34:0x009f, B:54:0x0116, B:55:0x011b, B:56:0x011c), top: B:63:0x001c }] */
    public final T zze() {
        zzer zzerVarZza;
        Object objZze;
        T tZza;
        String strZzb;
        zzfm<zzev> zzfmVarZza;
        String strZza;
        if (!this.zzm && this.zzb == null) {
            throw new NullPointerException("flagName must not be null");
        }
        int i = zzj.get();
        if (this.zzk < i) {
            synchronized (this) {
                if (this.zzk < i) {
                    zzff zzffVar = zze;
                    if (zzffVar == null) {
                        throw new IllegalStateException("Must call PhenotypeFlag.init() first");
                    }
                    zzfe zzfeVar = this.zza;
                    boolean z = zzfeVar.zzf;
                    boolean z2 = zzfeVar.zzg;
                    String strZzb2 = zzeu.zza(zzffVar.zza()).zze("gms:phenotype:phenotype_flag:debug_bypass_phenotype");
                    if (strZzb2 == null || !zzei.zzc.matcher(strZzb2).matches()) {
                        if (this.zza.zzb == null) {
                            Context contextZza = zzffVar.zza();
                            String str = this.zza.zza;
                            zzerVarZza = zzfh.zza(contextZza, null);
                        } else if (zzew.zza(zzffVar.zza(), this.zza.zzb)) {
                            boolean z3 = this.zza.zzh;
                            zzerVarZza = zzen.zza(zzffVar.zza().getContentResolver(), this.zza.zzb);
                        } else {
                            zzerVarZza = null;
                        }
                        if (zzerVarZza != null && (objZze = zzerVarZza.zze(zzd())) != null) {
                            tZza = zza(objZze);
                        }
                        if (tZza != null) {
                            zzfe zzfeVar2 = this.zza;
                            boolean z4 = zzfeVar2.zze;
                            zzfl<Context, Boolean> zzflVar = zzfeVar2.zzi;
                            zzeu zzeuVarZza = zzeu.zza(zzffVar.zza());
                            zzfe zzfeVar3 = this.zza;
                            boolean z5 = zzfeVar3.zze;
                            String str2 = zzfeVar3.zzc;
                            strZzb = zzeuVarZza.zze(this.zzb);
                            if (strZzb != null) {
                                tZza = zza(strZzb);
                            } else {
                                tZza = null;
                            }
                            if (tZza == null) {
                                tZza = this.zzi;
                            }
                        }
                        zzfmVarZza = zzffVar.zzb().zza();
                        if (zzfmVarZza.zza()) {
                            zzev zzevVarZzb = zzfmVarZza.zzb();
                            zzfe zzfeVar4 = this.zza;
                            Uri uri = zzfeVar4.zzb;
                            String str3 = zzfeVar4.zza;
                            strZza = zzevVarZzb.zza(uri, null, zzfeVar4.zzd, this.zzb);
                            if (strZza == null) {
                                tZza = this.zzi;
                            } else {
                                tZza = zza(strZza);
                            }
                        }
                        this.zzl = tZza;
                        this.zzk = i;
                    } else if (Log.isLoggable("PhenotypeFlag", 3)) {
                        String strValueOf = String.valueOf(zzd());
                        Log.d("PhenotypeFlag", strValueOf.length() != 0 ? "Bypass reading Phenotype values for flag: ".concat(strValueOf) : new String("Bypass reading Phenotype values for flag: "));
                    }
                    tZza = null;
                    if (tZza != null) {
                        zzfe zzfeVar5 = this.zza;
                        boolean z6 = zzfeVar5.zze;
                        zzfl<Context, Boolean> zzflVar2 = zzfeVar5.zzi;
                        zzeu zzeuVarZza2 = zzeu.zza(zzffVar.zza());
                        zzfe zzfeVar6 = this.zza;
                        boolean z7 = zzfeVar6.zze;
                        String str4 = zzfeVar6.zzc;
                        strZzb = zzeuVarZza2.zze(this.zzb);
                        if (strZzb != null) {
                            tZza = zza(strZzb);
                        } else {
                            tZza = null;
                        }
                        if (tZza == null) {
                            tZza = this.zzi;
                        }
                    }
                    zzfmVarZza = zzffVar.zzb().zza();
                    if (zzfmVarZza.zza()) {
                        zzev zzevVarZzb2 = zzfmVarZza.zzb();
                        zzfe zzfeVar7 = this.zza;
                        Uri uri2 = zzfeVar7.zzb;
                        String str5 = zzfeVar7.zza;
                        strZza = zzevVarZzb2.zza(uri2, null, zzfeVar7.zzd, this.zzb);
                        if (strZza == null) {
                            tZza = this.zzi;
                        } else {
                            tZza = zza(strZza);
                        }
                    }
                    this.zzl = tZza;
                    this.zzk = i;
                }
            }
        }
        return this.zzl;
    }
}
