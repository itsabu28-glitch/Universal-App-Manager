package com.itsabu.universalappmanager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import java.security.MessageDigest;
import java.util.Locale;
/** Read-only identity of the installed host package. */
public final class AppIdentity {
 public final String packageName; public final long versionCode; public final String signingCertificateSha256;
 private AppIdentity(String p,long v,String f){packageName=p;versionCode=v;signingCertificateSha256=f;}
 public static AppIdentity read(Context context)throws Exception{
  Context app=context.getApplicationContext();PackageManager pm=app.getPackageManager();String name=app.getPackageName();PackageInfo info;
  if(Build.VERSION.SDK_INT>=33)info=pm.getPackageInfo(name,PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES));
  else if(Build.VERSION.SDK_INT>=28)info=pm.getPackageInfo(name,PackageManager.GET_SIGNING_CERTIFICATES);
  else info=pm.getPackageInfo(name,PackageManager.GET_SIGNATURES);
  Signature[] sigs;
  if(Build.VERSION.SDK_INT>=28&&info.signingInfo!=null)sigs=info.signingInfo.hasMultipleSigners()?info.signingInfo.getApkContentsSigners():info.signingInfo.getSigningCertificateHistory();
  else sigs=info.signatures;
  if(sigs==null||sigs.length==0)throw new IllegalStateException("Signing certificate unavailable");
  byte[] hash=MessageDigest.getInstance("SHA-256").digest(sigs[0].toByteArray());StringBuilder hex=new StringBuilder();
  for(byte b:hash)hex.append(String.format(Locale.US,"%02X",b&255));
  long version=Build.VERSION.SDK_INT>=28?info.getLongVersionCode():info.versionCode;
  return new AppIdentity(name,version,hex.toString());
 }
}