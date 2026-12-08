package com.google.android.gms.internal.measurement;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-base@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzip implements zzjj {
    private static final zziv zzb = new zzin();
    private final zziv zza;

    public zzip() {
        zziv zzivVar;
        zziv[] zzivVarArr = new zziv[2];
        zzivVarArr[0] = zzhn.zza();
        try {
            zzivVar = (zziv) Class.forName("com.google.protobuf.DescriptorMessageInfoFactory").getDeclaredMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
        } catch (Exception unused) {
            zzivVar = zzb;
        }
        zzivVarArr[1] = zzivVar;
        zzio zzioVar = new zzio(zzivVarArr);
        zzia.zzb(zzioVar, "messageInfoFactory");
        this.zza = zzioVar;
    }

    private static boolean zzb(zziu zziuVar) {
        return zziuVar.zzc() == 1;
    }

    @Override // com.google.android.gms.internal.measurement.zzjj
    public final <T> zzji<T> zza(Class<T> cls) {
        zzjk.zza(cls);
        zziu zziuVarZzc = this.zza.zzc(cls);
        if (zziuVarZzc.zza()) {
            return zzhs.class.isAssignableFrom(cls) ? zzjb.zzf(zzjk.zzC(), zzhh.zza(), zziuVarZzc.zzb()) : zzjb.zzf(zzjk.zzA(), zzhh.zzb(), zziuVarZzc.zzb());
        }
        if (zzhs.class.isAssignableFrom(cls)) {
            return zzb(zziuVarZzc) ? zzja.zzk(cls, zziuVarZzc, zzjd.zzb(), zzil.zzd(), zzjk.zzC(), zzhh.zza(), zzit.zzb()) : zzja.zzk(cls, zziuVarZzc, zzjd.zzb(), zzil.zzd(), zzjk.zzC(), null, zzit.zzb());
        }
        return zzb(zziuVarZzc) ? zzja.zzk(cls, zziuVarZzc, zzjd.zza(), zzil.zzc(), zzjk.zzA(), zzhh.zzb(), zzit.zza()) : zzja.zzk(cls, zziuVarZzc, zzjd.zza(), zzil.zzc(), zzjk.zzB(), null, zzit.zza());
    }
}
