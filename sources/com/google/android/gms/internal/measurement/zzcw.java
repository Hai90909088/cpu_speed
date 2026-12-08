package com.google.android.gms.internal.measurement;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
public final class zzcw extends zzho<zzcx, zzcw> implements zziy {
    private zzcw() {
        super(zzcx.zzi);
    }

    /* synthetic */ zzcw(zzcs zzcsVar) {
        super(zzcx.zzi);
    }

    public final zzcw zza(int i) {
        if (this.zzb) {
            zzax();
            this.zzb = false;
        }
        zzcx.zzj((zzcx) this.zza, i);
        return this;
    }

    public final zzcw zzb(zzdp zzdpVar) {
        if (this.zzb) {
            zzax();
            this.zzb = false;
        }
        zzcx.zzk((zzcx) this.zza, zzdpVar.zzaA());
        return this;
    }

    public final zzcw zzc(zzdq zzdqVar) {
        if (this.zzb) {
            zzax();
            this.zzb = false;
        }
        zzcx.zzm((zzcx) this.zza, zzdqVar);
        return this;
    }

    public final zzcw zzd(boolean z) {
        if (this.zzb) {
            zzax();
            this.zzb = false;
        }
        zzcx.zzn((zzcx) this.zza, z);
        return this;
    }
}
