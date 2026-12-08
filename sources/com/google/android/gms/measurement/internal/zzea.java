package com.google.android.gms.measurement.internal;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.text.TextUtils;
import androidx.core.os.EnvironmentCompat;
import com.google.android.gms.common.internal.Preconditions;
import com.google.android.gms.common.internal.StringResourceValueReader;
import com.google.android.gms.common.wrappers.InstantApps;
import com.google.android.gms.common.wrappers.Wrappers;
import com.google.android.gms.internal.measurement.zzlc;
import com.google.android.gms.internal.measurement.zzmg;
import com.google.android.gms.internal.measurement.zznb;
import com.google.android.gms.internal.measurement.zznk;
import java.security.MessageDigest;
import java.util.Iterator;
import java.util.List;
import org.checkerframework.checker.nullness.qual.EnsuresNonNull;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
public final class zzea extends zzf {
    private String zza;
    private String zzb;
    private int zzc;
    private String zzd;
    private String zze;
    private long zzf;
    private final long zzg;
    private List<String> zzh;
    private int zzi;
    private String zzj;
    private String zzk;
    private String zzl;

    zzea(zzfl zzflVar, long j) {
        super(zzflVar);
        this.zzg = j;
    }

    @Override // com.google.android.gms.measurement.internal.zzf
    protected final boolean zze() {
        return true;
    }

    /* JADX WARN: Code duplicated, block: B:104:0x02d7  */
    /* JADX WARN: Code duplicated, block: B:106:0x02dd  */
    /* JADX WARN: Code duplicated, block: B:107:0x02ed  */
    /* JADX WARN: Code duplicated, block: B:110:0x02f7  */
    /* JADX WARN: Code duplicated, block: B:113:0x030c  */
    /* JADX WARN: Code duplicated, block: B:115:0x0310  */
    /* JADX WARN: Code duplicated, block: B:117:0x031d  */
    /* JADX WARN: Code duplicated, block: B:127:0x030c A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:31:0x00c6  */
    /* JADX WARN: Code duplicated, block: B:34:0x00d0  */
    /* JADX WARN: Code duplicated, block: B:35:0x00e1  */
    /* JADX WARN: Code duplicated, block: B:36:0x00f1  */
    /* JADX WARN: Code duplicated, block: B:37:0x0101  */
    /* JADX WARN: Code duplicated, block: B:38:0x0111  */
    /* JADX WARN: Code duplicated, block: B:39:0x0121  */
    /* JADX WARN: Code duplicated, block: B:40:0x0131  */
    /* JADX WARN: Code duplicated, block: B:41:0x0141  */
    /* JADX WARN: Code duplicated, block: B:42:0x0151  */
    /* JADX WARN: Code duplicated, block: B:45:0x016d  */
    /* JADX WARN: Code duplicated, block: B:50:0x0189 A[Catch: IllegalStateException -> 0x02ad, TRY_ENTER, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:51:0x019a A[Catch: IllegalStateException -> 0x02ad, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:54:0x01aa  */
    /* JADX WARN: Code duplicated, block: B:55:0x01ac  */
    /* JADX WARN: Code duplicated, block: B:59:0x01c2 A[Catch: IllegalStateException -> 0x02ad, TRY_ENTER, TRY_LEAVE, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:62:0x01d5 A[Catch: IllegalStateException -> 0x02ad, TRY_ENTER, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:64:0x01ee  */
    /* JADX WARN: Code duplicated, block: B:65:0x01ef A[Catch: IllegalStateException -> 0x02ad, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:68:0x01fd  */
    /* JADX WARN: Code duplicated, block: B:73:0x020c A[Catch: IllegalStateException -> 0x02ad, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:74:0x0214 A[Catch: IllegalStateException -> 0x02ad, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:76:0x0229  */
    /* JADX WARN: Code duplicated, block: B:81:0x0238 A[Catch: IllegalStateException -> 0x02ad, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:82:0x023f A[Catch: IllegalStateException -> 0x02ad, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:84:0x0245 A[Catch: IllegalStateException -> 0x02ad, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:86:0x0256 A[Catch: IllegalStateException -> 0x02ad, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:88:0x026f  */
    /* JADX WARN: Code duplicated, block: B:89:0x0270 A[Catch: IllegalStateException -> 0x02ad, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:91:0x027b A[Catch: IllegalStateException -> 0x02ad, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:93:0x028e A[Catch: IllegalStateException -> 0x02ad, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:95:0x02a4 A[Catch: IllegalStateException -> 0x02ad, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    /* JADX WARN: Code duplicated, block: B:96:0x02a7 A[Catch: IllegalStateException -> 0x02ad, TryCatch #3 {IllegalStateException -> 0x02ad, blocks: (B:47:0x0176, B:50:0x0189, B:52:0x01a4, B:56:0x01ad, B:59:0x01c2, B:62:0x01d5, B:66:0x01f3, B:69:0x01fe, B:71:0x0206, B:93:0x028e, B:95:0x02a4, B:97:0x02a9, B:96:0x02a7, B:73:0x020c, B:65:0x01ef, B:74:0x0214, B:77:0x022a, B:79:0x0232, B:81:0x0238, B:82:0x023f, B:84:0x0245, B:86:0x0256, B:90:0x0274, B:89:0x0270, B:91:0x027b, B:51:0x019a), top: B:125:0x0176 }] */
    @Override // com.google.android.gms.measurement.internal.zzf
    @EnsuresNonNull({"appId", "appStore", "appName", "gmpAppId", "gaAppId"})
    protected final void zzf() {
        String str;
        String string;
        boolean z;
        int iZzG;
        List<String> listZzq;
        Iterator<String> it;
        String strZza;
        String str2;
        Context contextZzaw;
        String strZzv;
        String str3;
        StringResourceValueReader stringResourceValueReader;
        Context contextZzaw2;
        String strZzv2;
        Resources resources;
        String packageName = this.zzx.zzaw().getPackageName();
        PackageManager packageManager = this.zzx.zzaw().getPackageManager();
        String str4 = "Unknown";
        int i = Integer.MIN_VALUE;
        String installerPackageName = EnvironmentCompat.MEDIA_UNKNOWN;
        try {
            if (packageManager != null) {
                try {
                    installerPackageName = packageManager.getInstallerPackageName(packageName);
                } catch (IllegalArgumentException unused) {
                    this.zzx.zzat().zzb().zzb("Error retrieving app installer package name. appId", zzei.zzl(packageName));
                }
                if (installerPackageName == null) {
                    installerPackageName = "manual_install";
                } else if ("com.android.vending".equals(installerPackageName)) {
                    installerPackageName = "";
                }
                try {
                    PackageInfo packageInfo = packageManager.getPackageInfo(this.zzx.zzaw().getPackageName(), 0);
                    if (packageInfo != null) {
                        CharSequence applicationLabel = packageManager.getApplicationLabel(packageInfo.applicationInfo);
                        string = !TextUtils.isEmpty(applicationLabel) ? applicationLabel.toString() : "Unknown";
                        try {
                            str4 = packageInfo.versionName;
                            i = packageInfo.versionCode;
                        } catch (PackageManager.NameNotFoundException unused2) {
                            str = str4;
                            str4 = string;
                            this.zzx.zzat().zzb().zzc("Error retrieving package info. appId, appName", zzei.zzl(packageName), str4);
                            string = str4;
                            str4 = str;
                        }
                    }
                } catch (PackageManager.NameNotFoundException unused3) {
                    str = "Unknown";
                }
                this.zza = packageName;
                this.zzd = installerPackageName;
                this.zzb = str4;
                this.zzc = i;
                this.zze = string;
                this.zzf = 0L;
                if (TextUtils.isEmpty(this.zzx.zzr()) && "am".equals(this.zzx.zzs())) {
                    z = true;
                } else {
                    z = false;
                }
                iZzG = this.zzx.zzG();
                switch (iZzG) {
                    case 0:
                        this.zzx.zzat().zzk().zza("App measurement collection enabled");
                        break;
                    case 1:
                        this.zzx.zzat().zzi().zza("App measurement deactivated via the manifest");
                        break;
                    case 2:
                        this.zzx.zzat().zzk().zza("App measurement deactivated via the init parameters");
                        break;
                    case 3:
                        this.zzx.zzat().zzi().zza("App measurement disabled by setAnalyticsCollectionEnabled(false)");
                        break;
                    case 4:
                        this.zzx.zzat().zzi().zza("App measurement disabled via the manifest");
                        break;
                    case 5:
                        this.zzx.zzat().zzk().zza("App measurement disabled via the init parameters");
                        break;
                    case 6:
                        this.zzx.zzat().zzh().zza("App measurement deactivated via resources. This method is being deprecated. Please refer to https://firebase.google.com/support/guides/disable-analytics");
                        break;
                    case 7:
                        this.zzx.zzat().zzi().zza("App measurement disabled via the global data collection setting");
                        break;
                    default:
                        this.zzx.zzat().zzi().zza("App measurement disabled due to denied storage consent");
                        break;
                }
                this.zzj = "";
                this.zzk = "";
                this.zzl = "";
                this.zzx.zzas();
                if (z) {
                    this.zzk = this.zzx.zzr();
                }
                zznb.zzb();
                if (this.zzx.zzc().zzn(null, zzdw.zzaB)) {
                    strZza = zzht.zzb(this.zzx.zzaw(), "google_app_id", this.zzx.zzv());
                } else {
                    strZza = zzht.zza(this.zzx.zzaw(), "google_app_id");
                }
                if (true != TextUtils.isEmpty(strZza)) {
                    str2 = strZza;
                } else {
                    str2 = "";
                }
                this.zzj = str2;
                zzmg.zzb();
                if (this.zzx.zzc().zzn(null, zzdw.zzah)) {
                    zznb.zzb();
                    if (this.zzx.zzc().zzn(null, zzdw.zzaB)) {
                        contextZzaw2 = this.zzx.zzaw();
                        strZzv2 = this.zzx.zzv();
                        Preconditions.checkNotNull(contextZzaw2);
                        resources = contextZzaw2.getResources();
                        if (!TextUtils.isEmpty(strZzv2)) {
                            strZzv2 = zzfd.zza(contextZzaw2);
                        }
                        String strZzb = zzfd.zzb("ga_app_id", resources, strZzv2);
                        this.zzl = true != TextUtils.isEmpty(strZzb) ? strZzb : "";
                        if (TextUtils.isEmpty(strZza) || !TextUtils.isEmpty(strZzb)) {
                            this.zzk = zzfd.zzb("admob_app_id", resources, strZzv2);
                        }
                    } else {
                        stringResourceValueReader = new StringResourceValueReader(this.zzx.zzaw());
                        String string2 = stringResourceValueReader.getString("ga_app_id");
                        this.zzl = true != TextUtils.isEmpty(string2) ? string2 : "";
                        if (TextUtils.isEmpty(strZza) || !TextUtils.isEmpty(string2)) {
                            this.zzk = stringResourceValueReader.getString("admob_app_id");
                        }
                    }
                } else if (!TextUtils.isEmpty(strZza)) {
                    zznb.zzb();
                    if (this.zzx.zzc().zzn(null, zzdw.zzaB)) {
                        contextZzaw = this.zzx.zzaw();
                        strZzv = this.zzx.zzv();
                        Preconditions.checkNotNull(contextZzaw);
                        Resources resources2 = contextZzaw.getResources();
                        if (!TextUtils.isEmpty(strZzv)) {
                            strZzv = zzfd.zza(contextZzaw);
                        }
                        this.zzk = zzfd.zzb("admob_app_id", resources2, strZzv);
                    } else {
                        this.zzk = new StringResourceValueReader(this.zzx.zzaw()).getString("admob_app_id");
                    }
                }
                if (iZzG == 0) {
                    zzeg zzegVarZzk = this.zzx.zzat().zzk();
                    String str5 = this.zza;
                    if (TextUtils.isEmpty(this.zzj)) {
                        str3 = this.zzk;
                    } else {
                        str3 = this.zzj;
                    }
                    zzegVarZzk.zzc("App measurement enabled for app package, google app id", str5, str3);
                }
                this.zzh = null;
                this.zzx.zzas();
                listZzq = this.zzx.zzc().zzq("analytics.safelisted_events");
                if (listZzq != null) {
                    this.zzh = listZzq;
                } else if (listZzq.size() == 0) {
                    this.zzx.zzat().zzh().zza("Safelisted event list is empty. Ignoring");
                } else {
                    it = listZzq.iterator();
                    do {
                        if (it.hasNext()) {
                            this.zzh = listZzq;
                        }
                    } while (this.zzx.zzl().zzk("safelisted event", it.next()));
                }
                if (packageManager != null) {
                    this.zzi = InstantApps.isInstantApp(this.zzx.zzaw()) ? 1 : 0;
                } else {
                    this.zzi = 0;
                }
            }
            this.zzx.zzat().zzb().zzb("PackageManager is null, app identity information might be inaccurate. appId", zzei.zzl(packageName));
            zznb.zzb();
            if (this.zzx.zzc().zzn(null, zzdw.zzaB)) {
                strZza = zzht.zzb(this.zzx.zzaw(), "google_app_id", this.zzx.zzv());
            } else {
                strZza = zzht.zza(this.zzx.zzaw(), "google_app_id");
            }
            if (true != TextUtils.isEmpty(strZza)) {
                str2 = strZza;
            } else {
                str2 = "";
            }
            this.zzj = str2;
            zzmg.zzb();
            if (this.zzx.zzc().zzn(null, zzdw.zzah)) {
                zznb.zzb();
                if (this.zzx.zzc().zzn(null, zzdw.zzaB)) {
                    contextZzaw2 = this.zzx.zzaw();
                    strZzv2 = this.zzx.zzv();
                    Preconditions.checkNotNull(contextZzaw2);
                    resources = contextZzaw2.getResources();
                    if (!TextUtils.isEmpty(strZzv2)) {
                        strZzv2 = zzfd.zza(contextZzaw2);
                    }
                    String strZzb2 = zzfd.zzb("ga_app_id", resources, strZzv2);
                    this.zzl = true != TextUtils.isEmpty(strZzb2) ? strZzb2 : "";
                    if (TextUtils.isEmpty(strZza)) {
                        this.zzk = zzfd.zzb("admob_app_id", resources, strZzv2);
                    } else {
                        this.zzk = zzfd.zzb("admob_app_id", resources, strZzv2);
                    }
                } else {
                    stringResourceValueReader = new StringResourceValueReader(this.zzx.zzaw());
                    String string3 = stringResourceValueReader.getString("ga_app_id");
                    this.zzl = true != TextUtils.isEmpty(string3) ? string3 : "";
                    if (TextUtils.isEmpty(strZza)) {
                        this.zzk = stringResourceValueReader.getString("admob_app_id");
                    } else {
                        this.zzk = stringResourceValueReader.getString("admob_app_id");
                    }
                }
            } else if (!TextUtils.isEmpty(strZza)) {
                zznb.zzb();
                if (this.zzx.zzc().zzn(null, zzdw.zzaB)) {
                    contextZzaw = this.zzx.zzaw();
                    strZzv = this.zzx.zzv();
                    Preconditions.checkNotNull(contextZzaw);
                    Resources resources3 = contextZzaw.getResources();
                    if (!TextUtils.isEmpty(strZzv)) {
                        strZzv = zzfd.zza(contextZzaw);
                    }
                    this.zzk = zzfd.zzb("admob_app_id", resources3, strZzv);
                } else {
                    this.zzk = new StringResourceValueReader(this.zzx.zzaw()).getString("admob_app_id");
                }
            }
            if (iZzG == 0) {
                zzeg zzegVarZzk2 = this.zzx.zzat().zzk();
                String str6 = this.zza;
                if (TextUtils.isEmpty(this.zzj)) {
                    str3 = this.zzk;
                } else {
                    str3 = this.zzj;
                }
                zzegVarZzk2.zzc("App measurement enabled for app package, google app id", str6, str3);
            }
        } catch (IllegalStateException e) {
            this.zzx.zzat().zzb().zzc("Fetching Google App Id failed with exception. appId", zzei.zzl(packageName), e);
        }
        string = "Unknown";
        this.zza = packageName;
        this.zzd = installerPackageName;
        this.zzb = str4;
        this.zzc = i;
        this.zze = string;
        this.zzf = 0L;
        if (TextUtils.isEmpty(this.zzx.zzr())) {
            z = false;
        } else {
            z = false;
        }
        iZzG = this.zzx.zzG();
        switch (iZzG) {
            case 0:
                this.zzx.zzat().zzk().zza("App measurement collection enabled");
                break;
            case 1:
                this.zzx.zzat().zzi().zza("App measurement deactivated via the manifest");
                break;
            case 2:
                this.zzx.zzat().zzk().zza("App measurement deactivated via the init parameters");
                break;
            case 3:
                this.zzx.zzat().zzi().zza("App measurement disabled by setAnalyticsCollectionEnabled(false)");
                break;
            case 4:
                this.zzx.zzat().zzi().zza("App measurement disabled via the manifest");
                break;
            case 5:
                this.zzx.zzat().zzk().zza("App measurement disabled via the init parameters");
                break;
            case 6:
                this.zzx.zzat().zzh().zza("App measurement deactivated via resources. This method is being deprecated. Please refer to https://firebase.google.com/support/guides/disable-analytics");
                break;
            case 7:
                this.zzx.zzat().zzi().zza("App measurement disabled via the global data collection setting");
                break;
            default:
                this.zzx.zzat().zzi().zza("App measurement disabled due to denied storage consent");
                break;
        }
        this.zzj = "";
        this.zzk = "";
        this.zzl = "";
        this.zzx.zzas();
        if (z) {
            this.zzk = this.zzx.zzr();
        }
        this.zzh = null;
        this.zzx.zzas();
        listZzq = this.zzx.zzc().zzq("analytics.safelisted_events");
        if (listZzq != null) {
            this.zzh = listZzq;
        } else if (listZzq.size() == 0) {
            this.zzx.zzat().zzh().zza("Safelisted event list is empty. Ignoring");
        } else {
            it = listZzq.iterator();
            do {
                if (it.hasNext()) {
                    this.zzh = listZzq;
                }
            } while (this.zzx.zzl().zzk("safelisted event", it.next()));
        }
        if (packageManager != null) {
            this.zzi = InstantApps.isInstantApp(this.zzx.zzaw()) ? 1 : 0;
        } else {
            this.zzi = 0;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r9v42, types: [com.google.android.gms.measurement.internal.zzge, com.google.android.gms.measurement.internal.zzkk] */
    /* JADX WARN: Type inference failed for: r9v43, types: [com.google.android.gms.measurement.internal.zzge] */
    /* JADX WARN: Type inference failed for: r9v47 */
    /* JADX WARN: Type inference failed for: r9v52 */
    /* JADX WARN: Type inference failed for: r9v53 */
    /* JADX WARN: Type inference failed for: r9v54 */
    final zzp zzh(String str) {
        String str2;
        long j;
        zzg();
        String strZzi = zzi();
        String strZzj = zzj();
        zzb();
        String str3 = this.zzb;
        zzb();
        long j2 = this.zzc;
        zzb();
        Preconditions.checkNotNull(this.zzd);
        String str4 = this.zzd;
        this.zzx.zzc().zzf();
        zzb();
        zzg();
        long j3 = this.zzf;
        long j4 = j3;
        if (j3 == 0) {
            ?? Zzl = this.zzx.zzl();
            Context contextZzaw = this.zzx.zzaw();
            String packageName = this.zzx.zzaw().getPackageName();
            Zzl.zzg();
            Preconditions.checkNotNull(contextZzaw);
            Preconditions.checkNotEmpty(packageName);
            PackageManager packageManager = contextZzaw.getPackageManager();
            MessageDigest messageDigestZzN = zzkk.zzN();
            long j5 = -1;
            j5 = -1;
            if (messageDigestZzN == null) {
                Zzl.zzx.zzat().zzb().zza("Could not get MD5 instance");
            } else {
                if (packageManager != null) {
                    try {
                        if (Zzl.zzW(contextZzaw, packageName)) {
                            j5 = 0;
                            Zzl = Zzl;
                        } else {
                            PackageInfo packageInfo = Wrappers.packageManager(contextZzaw).getPackageInfo(Zzl.zzx.zzaw().getPackageName(), 64);
                            if (packageInfo.signatures == null || packageInfo.signatures.length <= 0) {
                                Zzl.zzx.zzat().zze().zza("Could not get signatures");
                                Zzl = Zzl;
                            } else {
                                long jZzO = zzkk.zzO(messageDigestZzN.digest(packageInfo.signatures[0].toByteArray()));
                                j5 = jZzO;
                                Zzl = jZzO;
                            }
                        }
                    } catch (PackageManager.NameNotFoundException e) {
                        Zzl.zzx.zzat().zzb().zzb("Package name not found", e);
                        j = 0;
                    }
                }
                j = 0;
                this.zzf = j;
                j4 = j;
            }
            j = j5;
            this.zzf = j;
            j4 = j;
        }
        long j6 = j4;
        boolean zZzF = this.zzx.zzF();
        boolean z = !this.zzx.zzd().zzp;
        zzg();
        if (this.zzx.zzF()) {
            zznk.zzb();
            if (this.zzx.zzc().zzn(null, zzdw.zzaj)) {
                this.zzx.zzat().zzk().zza("Disabled IID for tests.");
            } else {
                try {
                    Class<?> clsLoadClass = this.zzx.zzaw().getClassLoader().loadClass("com.google.firebase.analytics.FirebaseAnalytics");
                    if (clsLoadClass != null) {
                        try {
                            Object objInvoke = clsLoadClass.getDeclaredMethod("getInstance", Context.class).invoke(null, this.zzx.zzaw());
                            if (objInvoke == null) {
                                str2 = null;
                            } else {
                                try {
                                    str2 = (String) clsLoadClass.getDeclaredMethod("getFirebaseInstanceId", new Class[0]).invoke(objInvoke, new Object[0]);
                                } catch (Exception unused) {
                                    this.zzx.zzat().zzh().zza("Failed to retrieve Firebase Instance Id");
                                    str2 = null;
                                }
                            }
                        } catch (Exception unused2) {
                            this.zzx.zzat().zzf().zza("Failed to obtain Firebase Analytics instance");
                        }
                    }
                } catch (ClassNotFoundException unused3) {
                }
            }
            str2 = null;
        } else {
            str2 = null;
        }
        zzfl zzflVar = this.zzx;
        Long lValueOf = Long.valueOf(zzflVar.zzd().zzh.zza());
        long jMin = lValueOf.longValue() == 0 ? zzflVar.zzc : Math.min(zzflVar.zzc, lValueOf.longValue());
        zzb();
        int i = this.zzi;
        boolean zZzs = this.zzx.zzc().zzs();
        zzex zzexVarZzd = this.zzx.zzd();
        zzexVarZzd.zzg();
        boolean z2 = zzexVarZzd.zzd().getBoolean("deferred_analytics_collection", false);
        zzb();
        String str5 = this.zzk;
        Boolean boolZzp = this.zzx.zzc().zzp("google_analytics_default_allow_ad_personalization_signals");
        Boolean boolValueOf = boolZzp == null ? null : Boolean.valueOf(!boolZzp.booleanValue());
        long j7 = this.zzg;
        List<String> list = this.zzh;
        zzmg.zzb();
        String strZzl = this.zzx.zzc().zzn(null, zzdw.zzah) ? zzl() : null;
        zzlc.zzb();
        return new zzp(strZzi, strZzj, str3, j2, str4, 39000L, j6, str, zZzF, z, str2, 0L, jMin, i, zZzs, z2, str5, boolValueOf, j7, list, strZzl, this.zzx.zzc().zzn(null, zzdw.zzaw) ? this.zzx.zzd().zzi().zzd() : "");
    }

    final String zzi() {
        zzb();
        Preconditions.checkNotNull(this.zza);
        return this.zza;
    }

    final String zzj() {
        zzb();
        Preconditions.checkNotNull(this.zzj);
        return this.zzj;
    }

    final String zzk() {
        zzb();
        return this.zzk;
    }

    final String zzl() {
        zzb();
        Preconditions.checkNotNull(this.zzl);
        return this.zzl;
    }

    final int zzm() {
        zzb();
        return this.zzc;
    }

    final int zzn() {
        zzb();
        return this.zzi;
    }

    final List<String> zzo() {
        return this.zzh;
    }
}
