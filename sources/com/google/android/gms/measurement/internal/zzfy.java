package com.google.android.gms.measurement.internal;

import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Pair;
import com.google.android.gms.common.internal.Preconditions;
import com.google.android.gms.internal.measurement.zzlc;
import com.google.android.gms.internal.measurement.zzmg;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Callable;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzfy implements Callable<byte[]> {
    final /* synthetic */ zzas zza;
    final /* synthetic */ String zzb;
    final /* synthetic */ zzgd zzc;

    zzfy(zzgd zzgdVar, zzas zzasVar, String str) {
        this.zzc = zzgdVar;
        this.zza = zzasVar;
        this.zzb = str;
    }

    @Override // java.util.concurrent.Callable
    public final /* bridge */ /* synthetic */ byte[] call() throws Exception {
        String strZzh;
        String strZzf;
        byte[] bArr;
        zzki next;
        byte[] bArr2;
        zzao zzaoVarZza;
        long j;
        this.zzc.zza.zzK();
        zzhs zzhsVarZzm = this.zzc.zza.zzm();
        zzas zzasVar = this.zza;
        String str = this.zzb;
        zzhsVarZzm.zzg();
        zzfl zzflVar = zzhsVarZzm.zzx;
        zzfl.zzP();
        Preconditions.checkNotNull(zzasVar);
        Preconditions.checkNotEmpty(str);
        if (!zzhsVarZzm.zzx.zzc().zzn(str, zzdw.zzU)) {
            zzhsVarZzm.zzx.zzat().zzj().zzb("Generating ScionPayload disabled. packageName", str);
            return new byte[0];
        }
        if (!"_iap".equals(zzasVar.zza) && !"_iapx".equals(zzasVar.zza)) {
            zzhsVarZzm.zzx.zzat().zzj().zzc("Generating a payload for this event is not available. package_name, event_name", str, zzasVar.zza);
            return null;
        }
        com.google.android.gms.internal.measurement.zzdg zzdgVarZzc = com.google.android.gms.internal.measurement.zzdh.zzc();
        zzhsVarZzm.zza.zzi().zzb();
        try {
            zzg zzgVarZzs = zzhsVarZzm.zza.zzi().zzs(str);
            if (zzgVarZzs == null) {
                zzhsVarZzm.zzx.zzat().zzj().zzb("Log and bundle not available. package_name", str);
            } else if (zzgVarZzs.zzF()) {
                com.google.android.gms.internal.measurement.zzdi zzdiVarZzaj = com.google.android.gms.internal.measurement.zzdj.zzaj();
                zzdiVarZzaj.zza(1);
                zzdiVarZzaj.zzA("android");
                if (!TextUtils.isEmpty(zzgVarZzs.zzc())) {
                    zzdiVarZzaj.zzH(zzgVarZzs.zzc());
                }
                if (!TextUtils.isEmpty(zzgVarZzs.zzx())) {
                    zzdiVarZzaj.zzF(zzgVarZzs.zzx());
                }
                if (!TextUtils.isEmpty(zzgVarZzs.zzt())) {
                    zzdiVarZzaj.zzI(zzgVarZzs.zzt());
                }
                if (zzgVarZzs.zzv() != -2147483648L) {
                    zzdiVarZzaj.zzab((int) zzgVarZzs.zzv());
                }
                zzdiVarZzaj.zzJ(zzgVarZzs.zzz());
                zzdiVarZzaj.zzal(zzgVarZzs.zzD());
                zzmg.zzb();
                if (!zzhsVarZzm.zzx.zzc().zzn(zzgVarZzs.zzc(), zzdw.zzah)) {
                    if (TextUtils.isEmpty(zzgVarZzs.zzf())) {
                        if (!TextUtils.isEmpty(zzgVarZzs.zzh())) {
                            strZzh = zzgVarZzs.zzh();
                            zzdiVarZzaj.zzai(strZzh);
                        }
                        zzhsVarZzm.zza.zzi().zzd();
                        throw th;
                    }
                    strZzf = zzgVarZzs.zzf();
                    zzdiVarZzaj.zzW(strZzf);
                } else if (!TextUtils.isEmpty(zzgVarZzs.zzf())) {
                    strZzf = zzgVarZzs.zzf();
                    zzdiVarZzaj.zzW(strZzf);
                } else {
                    if (TextUtils.isEmpty(zzgVarZzs.zzj())) {
                        if (!TextUtils.isEmpty(zzgVarZzs.zzh())) {
                            strZzh = zzgVarZzs.zzh();
                            zzdiVarZzaj.zzai(strZzh);
                        }
                        zzhsVarZzm.zza.zzi().zzd();
                        throw th;
                    }
                    zzdiVarZzaj.zzao(zzgVarZzs.zzj());
                }
                zzaf zzafVarZzx = zzhsVarZzm.zza.zzx(str);
                zzdiVarZzaj.zzR(zzgVarZzs.zzB());
                if (zzhsVarZzm.zzx.zzF() && zzhsVarZzm.zzx.zzc().zzw(zzdiVarZzaj.zzG())) {
                    zzlc.zzb();
                    if (!zzhsVarZzm.zzx.zzc().zzn(null, zzdw.zzay)) {
                        zzkd zzkdVar = zzhsVarZzm.zza;
                        zzdiVarZzaj.zzG();
                        if (!TextUtils.isEmpty(null)) {
                            zzdiVarZzaj.zzaf(null);
                        }
                        zzhsVarZzm.zza.zzi().zzd();
                        throw th;
                    }
                    if (zzafVarZzx.zzf()) {
                        zzkd zzkdVar2 = zzhsVarZzm.zza;
                        if (!TextUtils.isEmpty(null)) {
                            zzdiVarZzaj.zzaf(null);
                        }
                    }
                }
                zzlc.zzb();
                if (zzhsVarZzm.zzx.zzc().zzn(null, zzdw.zzay)) {
                    zzdiVarZzaj.zzap(zzafVarZzx.zzd());
                }
                zzlc.zzb();
                if (!zzhsVarZzm.zzx.zzc().zzn(null, zzdw.zzay) || zzafVarZzx.zzf()) {
                    Pair<String, Boolean> pairZzc = zzhsVarZzm.zza.zzo().zzc(zzgVarZzs.zzc(), zzafVarZzx);
                    if (zzgVarZzs.zzaf() && !TextUtils.isEmpty((CharSequence) pairZzc.first)) {
                        try {
                            zzdiVarZzaj.zzL(zzhs.zzc((String) pairZzc.first, Long.toString(zzasVar.zzd)));
                            if (pairZzc.second != null) {
                                zzdiVarZzaj.zzN(((Boolean) pairZzc.second).booleanValue());
                            }
                        } catch (SecurityException e) {
                            zzhsVarZzm.zzx.zzat().zzj().zzb("Resettable device id encryption failed", e.getMessage());
                            bArr = new byte[0];
                        }
                    }
                }
                zzhsVarZzm.zzx.zzz().zzv();
                zzdiVarZzaj.zzC(Build.MODEL);
                zzhsVarZzm.zzx.zzz().zzv();
                zzdiVarZzaj.zzB(Build.VERSION.RELEASE);
                zzdiVarZzaj.zzE((int) zzhsVarZzm.zzx.zzz().zzb());
                zzdiVarZzaj.zzD(zzhsVarZzm.zzx.zzz().zzc());
                try {
                    zzlc.zzb();
                    if (!zzhsVarZzm.zzx.zzc().zzn(null, zzdw.zzay) || zzafVarZzx.zzh()) {
                        zzdiVarZzaj.zzP(zzhs.zzc(zzgVarZzs.zzd(), Long.toString(zzasVar.zzd)));
                    }
                    if (!TextUtils.isEmpty(zzgVarZzs.zzn())) {
                        zzdiVarZzaj.zzaa(zzgVarZzs.zzn());
                    }
                    String strZzc = zzgVarZzs.zzc();
                    List<zzki> listZzl = zzhsVarZzm.zza.zzi().zzl(strZzc);
                    Iterator<zzki> it = listZzl.iterator();
                    do {
                        if (!it.hasNext()) {
                            next = null;
                            break;
                        }
                        next = it.next();
                    } while (!"_lte".equals(next.zzc));
                    if (next == null || next.zze == null) {
                        zzki zzkiVar = new zzki(strZzc, "auto", "_lte", zzhsVarZzm.zzx.zzax().currentTimeMillis(), 0L);
                        listZzl.add(zzkiVar);
                        zzhsVarZzm.zza.zzi().zzj(zzkiVar);
                    }
                    zzkf zzkfVarZzn = zzhsVarZzm.zza.zzn();
                    zzkfVarZzn.zzx.zzat().zzk().zza("Checking account type status for ad personalization signals");
                    if (zzkfVarZzn.zzx.zzz().zzf()) {
                        String strZzc2 = zzgVarZzs.zzc();
                        Preconditions.checkNotNull(strZzc2);
                        if (zzgVarZzs.zzaf() && zzkfVarZzn.zza.zzf().zzf(strZzc2)) {
                            zzkfVarZzn.zzx.zzat().zzj().zza("Turning off ad personalization due to account type");
                            Iterator<zzki> it2 = listZzl.iterator();
                            while (it2.hasNext()) {
                                if ("_npa".equals(it2.next().zzc)) {
                                    it2.remove();
                                    break;
                                }
                            }
                            listZzl.add(new zzki(strZzc2, "auto", "_npa", zzkfVarZzn.zzx.zzax().currentTimeMillis(), 1L));
                        }
                    }
                    com.google.android.gms.internal.measurement.zzdu[] zzduVarArr = new com.google.android.gms.internal.measurement.zzdu[listZzl.size()];
                    for (int i = 0; i < listZzl.size(); i++) {
                        com.google.android.gms.internal.measurement.zzdt zzdtVarZzj = com.google.android.gms.internal.measurement.zzdu.zzj();
                        zzdtVarZzj.zzb(listZzl.get(i).zzc);
                        zzdtVarZzj.zza(listZzl.get(i).zzd);
                        zzhsVarZzm.zza.zzn().zzc(zzdtVarZzj, listZzl.get(i).zze);
                        zzduVarArr[i] = zzdtVarZzj.zzaA();
                    }
                    zzdiVarZzaj.zzp(Arrays.asList(zzduVarArr));
                    zzej zzejVarZza = zzej.zza(zzasVar);
                    zzhsVarZzm.zzx.zzl().zzH(zzejVarZza.zzd, zzhsVarZzm.zza.zzi().zzI(str));
                    zzhsVarZzm.zzx.zzl().zzG(zzejVarZza, zzhsVarZzm.zzx.zzc().zzd(str));
                    Bundle bundle = zzejVarZza.zzd;
                    bundle.putLong("_c", 1L);
                    zzhsVarZzm.zzx.zzat().zzj().zza("Marking in-app purchase as real-time");
                    bundle.putLong("_r", 1L);
                    bundle.putString("_o", zzasVar.zzc);
                    if (zzhsVarZzm.zzx.zzl().zzT(zzdiVarZzaj.zzG())) {
                        zzhsVarZzm.zzx.zzl().zzL(bundle, "_dbg", 1L);
                        zzhsVarZzm.zzx.zzl().zzL(bundle, "_r", 1L);
                    }
                    zzao zzaoVarZzf = zzhsVarZzm.zza.zzi().zzf(str, zzasVar.zza);
                    if (zzaoVarZzf == null) {
                        bArr2 = null;
                        zzaoVarZza = new zzao(str, zzasVar.zza, 0L, 0L, 0L, zzasVar.zzd, 0L, null, null, null, null);
                        j = 0;
                    } else {
                        bArr2 = null;
                        long j2 = zzaoVarZzf.zzf;
                        zzaoVarZza = zzaoVarZzf.zza(zzasVar.zzd);
                        j = j2;
                    }
                    zzhsVarZzm.zza.zzi().zzh(zzaoVarZza);
                    zzan zzanVar = new zzan(zzhsVarZzm.zzx, zzasVar.zzc, str, zzasVar.zza, zzasVar.zzd, j, bundle);
                    com.google.android.gms.internal.measurement.zzda zzdaVarZzk = com.google.android.gms.internal.measurement.zzdb.zzk();
                    zzdaVarZzk.zzo(zzanVar.zzd);
                    zzdaVarZzk.zzl(zzanVar.zzb);
                    zzdaVarZzk.zzq(zzanVar.zze);
                    zzap zzapVar = new zzap(zzanVar.zzf);
                    while (zzapVar.hasNext()) {
                        String next2 = zzapVar.next();
                        com.google.android.gms.internal.measurement.zzde zzdeVarZzn = com.google.android.gms.internal.measurement.zzdf.zzn();
                        zzdeVarZzn.zza(next2);
                        zzhsVarZzm.zza.zzn().zzd(zzdeVarZzn, zzanVar.zzf.zza(next2));
                        zzdaVarZzk.zzg(zzdeVarZzn);
                    }
                    zzdiVarZzaj.zzf(zzdaVarZzk);
                    com.google.android.gms.internal.measurement.zzdk zzdkVarZza = com.google.android.gms.internal.measurement.zzdo.zza();
                    com.google.android.gms.internal.measurement.zzdc zzdcVarZza = com.google.android.gms.internal.measurement.zzdd.zza();
                    zzdcVarZza.zzb(zzaoVarZza.zzc);
                    zzdcVarZza.zza(zzasVar.zza);
                    zzdkVarZza.zza(zzdcVarZza);
                    zzdiVarZzaj.zzaj(zzdkVarZza);
                    zzdiVarZzaj.zzY(zzhsVarZzm.zza.zzl().zzb(zzgVarZzs.zzc(), Collections.emptyList(), zzdiVarZzaj.zzj(), Long.valueOf(zzdaVarZzk.zzn()), Long.valueOf(zzdaVarZzk.zzn())));
                    if (zzdaVarZzk.zzm()) {
                        zzdiVarZzaj.zzt(zzdaVarZzk.zzn());
                        zzdiVarZzaj.zzv(zzdaVarZzk.zzn());
                    }
                    long jZzr = zzgVarZzs.zzr();
                    if (jZzr != 0) {
                        zzdiVarZzaj.zzy(jZzr);
                    }
                    long jZzp = zzgVarZzs.zzp();
                    if (jZzp != 0) {
                        zzdiVarZzaj.zzw(jZzp);
                    } else if (jZzr != 0) {
                        zzdiVarZzaj.zzw(jZzr);
                    }
                    zzgVarZzs.zzN();
                    zzdiVarZzaj.zzS((int) zzgVarZzs.zzI());
                    zzhsVarZzm.zzx.zzc().zzf();
                    zzdiVarZzaj.zzK(39000L);
                    zzdiVarZzaj.zzr(zzhsVarZzm.zzx.zzax().currentTimeMillis());
                    zzdiVarZzaj.zzX(Boolean.TRUE.booleanValue());
                    zzdgVarZzc.zzb(zzdiVarZzaj);
                    zzgVarZzs.zzq(zzdiVarZzaj.zzs());
                    zzgVarZzs.zzs(zzdiVarZzaj.zzu());
                    zzhsVarZzm.zza.zzi().zzt(zzgVarZzs);
                    zzhsVarZzm.zza.zzi().zzc();
                    zzhsVarZzm.zza.zzi().zzd();
                    try {
                        return zzhsVarZzm.zza.zzn().zzs(zzdgVarZzc.zzaA().zzbp());
                    } catch (IOException e2) {
                        zzhsVarZzm.zzx.zzat().zzb().zzc("Data loss. Failed to bundle and serialize. appId", zzei.zzl(str), e2);
                        return bArr2;
                    }
                } catch (SecurityException e3) {
                    zzhsVarZzm.zzx.zzat().zzj().zzb("app instance id encryption failed", e3.getMessage());
                    bArr = new byte[0];
                }
            } else {
                zzhsVarZzm.zzx.zzat().zzj().zzb("Log and bundle disabled. package_name", str);
            }
            bArr = new byte[0];
            zzhsVarZzm.zza.zzi().zzd();
            return bArr;
        } catch (Throwable th) {
            zzhsVarZzm.zza.zzi().zzd();
            throw th;
        }
    }
}
