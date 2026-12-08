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
    public final String packageName;
    public final long versionCode;
    public final String signingCertificateSha256;

    private AppIdentity(String packageName, long versionCode, String fingerprint) {
        this.packageName = packageName;
        this.versionCode = versionCode;
        this.signingCertificateSha256 = fingerprint;
    }

    public static AppIdentity read(Context context) throws Exception {
        if (context == null) throw new IllegalArgumentException("Context cannot be null");
        Context app = context.getApplicationContext();
        if (app == null) app = context;

        PackageManager packageManager = app.getPackageManager();
        String name = app.getPackageName();
        PackageInfo info;
        if (Build.VERSION.SDK_INT >= 33) {
            info = packageManager.getPackageInfo(name,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES));
        } else if (Build.VERSION.SDK_INT >= 28) {
            info = packageManager.getPackageInfo(name, PackageManager.GET_SIGNING_CERTIFICATES);
        } else {
            info = packageManager.getPackageInfo(name, PackageManager.GET_SIGNATURES);
        }

        Signature[] currentSigners;
        if (Build.VERSION.SDK_INT >= 28 && info.signingInfo != null) {
            if (info.signingInfo.hasMultipleSigners()) {
                // The registry schema currently stores one certificate fingerprint only.
                throw new IllegalStateException(
                        "Multiple current signing certificates are not supported by single-fingerprint pinning");
            }
            // Pin the certificate that signs the installed APK now, not an older
            // certificate from the signing-certificate rotation history.
            currentSigners = info.signingInfo.getApkContentsSigners();
        } else {
            currentSigners = info.signatures;
        }

        if (currentSigners == null || currentSigners.length != 1) {
            throw new IllegalStateException("Exactly one current signing certificate is required");
        }

        byte[] hash = MessageDigest.getInstance("SHA-256")
                .digest(currentSigners[0].toByteArray());
        StringBuilder hex = new StringBuilder(64);
        for (byte value : hash) hex.append(String.format(Locale.ROOT, "%02x", value & 0xff));

        long version = Build.VERSION.SDK_INT >= 28
                ? info.getLongVersionCode() : info.versionCode;
        return new AppIdentity(name, version, hex.toString());
    }
}
