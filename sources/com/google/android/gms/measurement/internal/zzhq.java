package com.google.android.gms.measurement.internal;

import com.google.android.gms.common.internal.Preconditions;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement-impl@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzhq implements Runnable {
    final /* synthetic */ zzhr zza;
    private final URL zzb;
    private final String zzc;
    private final zzfj zzd;

    public zzhq(zzhr zzhrVar, String str, URL url, byte[] bArr, Map map, zzfj zzfjVar, byte[] bArr2) {
        this.zza = zzhrVar;
        Preconditions.checkNotEmpty(str);
        Preconditions.checkNotNull(url);
        Preconditions.checkNotNull(zzfjVar);
        this.zzb = url;
        this.zzd = zzfjVar;
        this.zzc = str;
    }

    private final void zzb(final int i, final Exception exc, final byte[] bArr, final Map<String, List<String>> map) {
        this.zza.zzx.zzau().zzh(new Runnable(this, i, exc, bArr, map) { // from class: com.google.android.gms.measurement.internal.zzhp
            private final zzhq zza;
            private final int zzb;
            private final Exception zzc;
            private final byte[] zzd;
            private final Map zze;

            {
                this.zza = this;
                this.zzb = i;
                this.zzc = exc;
                this.zzd = bArr;
                this.zze = map;
            }

            @Override // java.lang.Runnable
            public final void run() {
                this.zza.zza(this.zzb, this.zzc, this.zzd, this.zze);
            }
        });
    }

    /* JADX WARN: Code duplicated, block: B:41:0x0065  */
    /* JADX WARN: Code duplicated, block: B:47:0x0073  */
    @Override // java.lang.Runnable
    public final void run() throws Throwable {
        Map<String, List<String>> map;
        Throwable th;
        int responseCode;
        HttpURLConnection httpURLConnectionZzd;
        Map<String, List<String>> map2;
        IOException e;
        InputStream inputStream;
        this.zza.zzav();
        try {
            httpURLConnectionZzd = this.zza.zzd(this.zzb);
            try {
                responseCode = httpURLConnectionZzd.getResponseCode();
                try {
                    try {
                        Map<String, List<String>> headerFields = httpURLConnectionZzd.getHeaderFields();
                        try {
                            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                            inputStream = httpURLConnectionZzd.getInputStream();
                            try {
                                byte[] bArr = new byte[1024];
                                while (true) {
                                    int i = inputStream.read(bArr);
                                    if (i <= 0) {
                                        break;
                                    } else {
                                        byteArrayOutputStream.write(bArr, 0, i);
                                    }
                                }
                                byte[] byteArray = byteArrayOutputStream.toByteArray();
                                if (inputStream != null) {
                                    inputStream.close();
                                }
                                if (httpURLConnectionZzd != null) {
                                    httpURLConnectionZzd.disconnect();
                                }
                                zzb(responseCode, null, byteArray, headerFields);
                            } catch (Throwable th2) {
                                th = th2;
                                if (inputStream != null) {
                                    inputStream.close();
                                }
                                throw th;
                            }
                        } catch (Throwable th3) {
                            th = th3;
                            inputStream = null;
                        }
                    } catch (IOException e2) {
                        e = e2;
                        map2 = null;
                        if (httpURLConnectionZzd != null) {
                            httpURLConnectionZzd.disconnect();
                        }
                        zzb(responseCode, e, null, map2);
                    } catch (Throwable th4) {
                        th = th4;
                        map = null;
                        if (httpURLConnectionZzd != null) {
                            httpURLConnectionZzd.disconnect();
                        }
                        zzb(responseCode, null, null, map);
                        throw th;
                    }
                } catch (IOException e3) {
                    e = e3;
                    if (httpURLConnectionZzd != null) {
                        httpURLConnectionZzd.disconnect();
                    }
                    zzb(responseCode, e, null, map2);
                } catch (Throwable th5) {
                    th = th5;
                    if (httpURLConnectionZzd != null) {
                        httpURLConnectionZzd.disconnect();
                    }
                    zzb(responseCode, null, null, map);
                    throw th;
                }
            } catch (IOException e4) {
                map2 = null;
                e = e4;
                responseCode = 0;
            } catch (Throwable th6) {
                map = null;
                th = th6;
                responseCode = 0;
            }
        } catch (IOException e5) {
            map2 = null;
            e = e5;
            responseCode = 0;
            httpURLConnectionZzd = null;
        } catch (Throwable th7) {
            map = null;
            th = th7;
            responseCode = 0;
            httpURLConnectionZzd = null;
        }
    }

    final /* synthetic */ void zza(int i, Exception exc, byte[] bArr, Map map) {
        this.zzd.zza(this.zzc, i, exc, bArr, map);
    }
}
