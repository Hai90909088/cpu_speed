package com.google.android.gms.measurement.internal;

import com.google.android.gms.common.internal.Preconditions;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;

/* JADX INFO: compiled from: com.google.android.gms:play-services-measurement@@18.0.2 */
/* JADX INFO: loaded from: classes.dex */
final class zzen implements Runnable {
    final /* synthetic */ zzeo zza;
    private final URL zzb;
    private final byte[] zzc;
    private final zzel zzd;
    private final String zze;
    private final Map<String, String> zzf;

    public zzen(zzeo zzeoVar, String str, URL url, byte[] bArr, Map<String, String> map, zzel zzelVar) {
        this.zza = zzeoVar;
        Preconditions.checkNotEmpty(str);
        Preconditions.checkNotNull(url);
        Preconditions.checkNotNull(zzelVar);
        this.zzb = url;
        this.zzc = bArr;
        this.zzd = zzelVar;
        this.zze = str;
        this.zzf = map;
    }

    /* JADX WARN: Code duplicated, block: B:64:0x010d  */
    /* JADX WARN: Code duplicated, block: B:77:0x014d  */
    /* JADX WARN: Code duplicated, block: B:79:0x0131 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:81:0x00f1 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    @Override // java.lang.Runnable
    public final void run() throws Throwable {
        Throwable th;
        HttpURLConnection httpURLConnectionZzc;
        Map map;
        IOException e;
        Map map2;
        IOException iOException;
        int responseCode;
        zzem zzemVar;
        zzfi zzfiVarZzau;
        InputStream inputStream;
        this.zza.zzav();
        OutputStream outputStream = null;
        try {
            httpURLConnectionZzc = this.zza.zzc(this.zzb);
            try {
                Map<String, String> map3 = this.zzf;
                if (map3 != null) {
                    for (Map.Entry<String, String> entry : map3.entrySet()) {
                        httpURLConnectionZzc.addRequestProperty(entry.getKey(), entry.getValue());
                    }
                }
                if (this.zzc != null) {
                    byte[] bArrZzs = this.zza.zza.zzn().zzs(this.zzc);
                    zzeg zzegVarZzk = this.zza.zzx.zzat().zzk();
                    int length = bArrZzs.length;
                    zzegVarZzk.zzb("Uploading data. size", Integer.valueOf(length));
                    httpURLConnectionZzc.setDoOutput(true);
                    httpURLConnectionZzc.addRequestProperty("Content-Encoding", "gzip");
                    httpURLConnectionZzc.setFixedLengthStreamingMode(length);
                    httpURLConnectionZzc.connect();
                    OutputStream outputStream2 = httpURLConnectionZzc.getOutputStream();
                    try {
                        outputStream2.write(bArrZzs);
                        outputStream2.close();
                    } catch (IOException e2) {
                        map2 = null;
                        iOException = e2;
                        outputStream = outputStream2;
                        responseCode = 0;
                        if (outputStream != null) {
                            try {
                                outputStream.close();
                            } catch (IOException e3) {
                                this.zza.zzx.zzat().zzb().zzc("Error closing HTTP compressed POST connection output stream. appId", zzei.zzl(this.zze), e3);
                            }
                        }
                        if (httpURLConnectionZzc != null) {
                            httpURLConnectionZzc.disconnect();
                        }
                        zzfiVarZzau = this.zza.zzx.zzau();
                        zzemVar = new zzem(this.zze, this.zzd, responseCode, iOException, null, map2, null);
                        zzfiVarZzau.zzh(zzemVar);
                    } catch (Throwable th2) {
                        th = th2;
                        map = null;
                        outputStream = outputStream2;
                        responseCode = 0;
                        if (outputStream != null) {
                            try {
                                outputStream.close();
                            } catch (IOException e4) {
                                this.zza.zzx.zzat().zzb().zzc("Error closing HTTP compressed POST connection output stream. appId", zzei.zzl(this.zze), e4);
                            }
                        }
                        if (httpURLConnectionZzc != null) {
                            httpURLConnectionZzc.disconnect();
                        }
                        this.zza.zzx.zzau().zzh(new zzem(this.zze, this.zzd, responseCode, null, null, map, null));
                        throw th;
                    }
                }
                responseCode = httpURLConnectionZzc.getResponseCode();
                try {
                    try {
                        Map<String, List<String>> headerFields = httpURLConnectionZzc.getHeaderFields();
                        try {
                            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                            inputStream = httpURLConnectionZzc.getInputStream();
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
                                if (httpURLConnectionZzc != null) {
                                    httpURLConnectionZzc.disconnect();
                                }
                                zzfiVarZzau = this.zza.zzx.zzau();
                                zzemVar = new zzem(this.zze, this.zzd, responseCode, null, byteArray, headerFields, null);
                            } catch (Throwable th3) {
                                th = th3;
                                if (inputStream != null) {
                                    inputStream.close();
                                }
                                throw th;
                            }
                        } catch (Throwable th4) {
                            th = th4;
                            inputStream = null;
                        }
                    } catch (IOException e5) {
                        e = e5;
                        iOException = e;
                        if (outputStream != null) {
                            outputStream.close();
                        }
                        if (httpURLConnectionZzc != null) {
                            httpURLConnectionZzc.disconnect();
                        }
                        zzfiVarZzau = this.zza.zzx.zzau();
                        zzemVar = new zzem(this.zze, this.zzd, responseCode, iOException, null, map2, null);
                    } catch (Throwable th5) {
                        th = th5;
                        if (outputStream != null) {
                            outputStream.close();
                        }
                        if (httpURLConnectionZzc != null) {
                            httpURLConnectionZzc.disconnect();
                        }
                        this.zza.zzx.zzau().zzh(new zzem(this.zze, this.zzd, responseCode, null, null, map, null));
                        throw th;
                    }
                } catch (IOException e6) {
                    e = e6;
                    map2 = null;
                    iOException = e;
                    if (outputStream != null) {
                        outputStream.close();
                    }
                    if (httpURLConnectionZzc != null) {
                        httpURLConnectionZzc.disconnect();
                    }
                    zzfiVarZzau = this.zza.zzx.zzau();
                    zzemVar = new zzem(this.zze, this.zzd, responseCode, iOException, null, map2, null);
                } catch (Throwable th6) {
                    th = th6;
                    map = null;
                    if (outputStream != null) {
                        outputStream.close();
                    }
                    if (httpURLConnectionZzc != null) {
                        httpURLConnectionZzc.disconnect();
                    }
                    this.zza.zzx.zzau().zzh(new zzem(this.zze, this.zzd, responseCode, null, null, map, null));
                    throw th;
                }
            } catch (IOException e7) {
                e = e7;
                map2 = null;
                iOException = e;
                responseCode = 0;
                if (outputStream != null) {
                    outputStream.close();
                }
                if (httpURLConnectionZzc != null) {
                    httpURLConnectionZzc.disconnect();
                }
                zzfiVarZzau = this.zza.zzx.zzau();
                zzemVar = new zzem(this.zze, this.zzd, responseCode, iOException, null, map2, null);
                zzfiVarZzau.zzh(zzemVar);
            } catch (Throwable th7) {
                th = th7;
                map = null;
            }
        } catch (IOException e8) {
            e = e8;
            httpURLConnectionZzc = null;
            map2 = null;
        } catch (Throwable th8) {
            th = th8;
            httpURLConnectionZzc = null;
            map = null;
        }
        zzfiVarZzau.zzh(zzemVar);
    }
}
