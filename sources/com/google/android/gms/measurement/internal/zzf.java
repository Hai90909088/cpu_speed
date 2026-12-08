package com.google.android.gms.measurement.internal;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
abstract class zzf extends zze {
    private boolean zza;

    zzf(zzfl zzflVar) {
        super(zzflVar);
        this.zzx.zzJ();
    }

    final boolean zza() {
        return this.zza;
    }

    protected final void zzb() {
        if (!zza()) {
            throw new IllegalStateException("Not initialized");
        }
    }

    public final void zzc() {
        if (this.zza) {
            throw new IllegalStateException("Can't initialize twice");
        }
        if (zze()) {
            return;
        }
        this.zzx.zzK();
        this.zza = true;
    }

    protected abstract boolean zze();

    protected void zzf() {
    }

    public final void zzd() {
        if (this.zza) {
            throw new IllegalStateException("Can't initialize twice");
        }
        zzf();
        this.zzx.zzK();
        this.zza = true;
    }
}
