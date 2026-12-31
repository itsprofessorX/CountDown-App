package com.itsprofessorx.countdown2027;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Zero-dependency in-app updater backed by GitHub Releases.
 * Silently checks on startup and supports manual checks from the footer.
 */
public final class AppUpdater {
    private static final String LATEST_API =
            "https://api.github.com/repos/itsprofessorX/CountDown-App/releases/latest";
    private static final String RELEASES_PAGE =
            "https://github.com/itsprofessorX/CountDown-App/releases/latest";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static void checkForUpdate(Activity activity, boolean manual) {
        if (manual) {
            Toast.makeText(activity, R.string.toast_checking_update, Toast.LENGTH_SHORT).show();
        }
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(LATEST_API);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "Countdown2028-Android");

                int code = conn.getResponseCode();
                if (code != 200) {
                    if (manual) toastOnMain(activity, R.string.toast_update_failed);
                    return;
                }

                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                }

                JSONObject json = new JSONObject(sb.toString());
                String tag = json.optString("tag_name", "").trim();
                String htmlUrl = json.optString("html_url", RELEASES_PAGE);
                String body = json.optString("body", "").trim();

                String apkUrl = null;
                JSONArray assets = json.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject a = assets.getJSONObject(i);
                        String name = a.optString("name", "");
                        if (name.endsWith(".apk")) {
                            apkUrl = a.optString("browser_download_url", null);
                            break;
                        }
                    }
                }

                String current = getCurrentVersionName(activity);
                if (isNewerVersion(tag, current)) {
                    final String finalApkUrl = apkUrl;
                    final String finalHtmlUrl = htmlUrl;
                    MAIN.post(() -> {
                        if (!activity.isFinishing() && !activity.isDestroyed()) {
                            showUpdateDialog(activity, tag, current, body, finalApkUrl, finalHtmlUrl);
                        }
                    });
                } else if (manual) {
                    toastOnMain(activity, R.string.toast_up_to_date);
                }
            } catch (Exception e) {
                if (manual) toastOnMain(activity, R.string.toast_update_failed);
            } finally {
                if (conn != null) conn.disconnect();
            }
        }, "AppUpdaterCheck").start();
    }

    private static void showUpdateDialog(
            Activity activity,
            String latestTag,
            String currentVer,
            String notes,
            String apkUrl,
            String htmlUrl) {
        String shortNotes = notes.length() > 260 ? notes.substring(0, 260) + "…" : notes;
        String msg = "Current: v" + currentVer + "\nLatest: " + latestTag
                + (shortNotes.isEmpty() ? "" : "\n\n" + shortNotes);

        AlertDialog.Builder b = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Update Available")
                .setMessage(msg)
                .setNegativeButton("Later", null)
                .setPositiveButton("Update Now", (d, w) -> {
                    if (apkUrl != null && !apkUrl.isEmpty()) {
                        downloadAndInstall(activity, apkUrl, htmlUrl);
                    } else {
                        openBrowser(activity, htmlUrl);
                    }
                });
        b.show();
    }

    private static void downloadAndInstall(Activity activity, String apkUrl, String fallbackUrl) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !activity.getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(activity, "Allow install permission to update", Toast.LENGTH_LONG).show();
            try {
                Intent perm = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + activity.getPackageName()));
                activity.startActivity(perm);
            } catch (Exception e) {
                openBrowser(activity, fallbackUrl);
            }
            return;
        }

        Toast.makeText(activity, R.string.toast_downloading_update, Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                File dir = new File(activity.getCacheDir(), "updates");
                if (!dir.exists() && !dir.mkdirs()) {
                    throw new IllegalStateException("Cannot create cache dir");
                }
                File outFile = new File(dir, "update.apk");

                URL url = new URL(apkUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setInstanceFollowRedirects(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(20000);
                conn.setRequestProperty("User-Agent", "Countdown2028-Android");

                int code = conn.getResponseCode();
                if (code != 200) {
                    throw new IllegalStateException("HTTP " + code);
                }

                try (InputStream in = conn.getInputStream();
                     FileOutputStream out = new FileOutputStream(outFile)) {
                    byte[] buf = new byte[8192];
                    int read;
                    while ((read = in.read(buf)) != -1) {
                        out.write(buf, 0, read);
                    }
                }

                MAIN.post(() -> launchInstaller(activity, outFile, fallbackUrl));
            } catch (Exception e) {
                MAIN.post(() -> openBrowser(activity, fallbackUrl));
            } finally {
                if (conn != null) conn.disconnect();
            }
        }, "AppUpdaterDownload").start();
    }

    private static void launchInstaller(Activity activity, File apkFile, String fallbackUrl) {
        try {
            Uri uri = Uri.parse("content://" + activity.getPackageName() + ".apkprovider/" + apkFile.getName());
            Intent install = new Intent(Intent.ACTION_VIEW);
            install.setDataAndType(uri, "application/vnd.android.package-archive");
            install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(install);
        } catch (Exception e) {
            openBrowser(activity, fallbackUrl);
        }
    }

    private static void openBrowser(Context context, String url) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception ignored) {
        }
    }

    private static void toastOnMain(Activity activity, int resId) {
        MAIN.post(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                Toast.makeText(activity, resId, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static String getCurrentVersionName(Context context) {
        try {
            PackageInfo pi = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return pi.versionName != null ? pi.versionName : "0.0.0";
        } catch (Exception e) {
            return "0.0.0";
        }
    }

    static boolean isNewerVersion(String remoteTag, String currentVer) {
        int[] r = parseParts(remoteTag);
        int[] c = parseParts(currentVer);
        for (int i = 0; i < 3; i++) {
            if (r[i] > c[i]) return true;
            if (r[i] < c[i]) return false;
        }
        return false;
    }

    private static int[] parseParts(String raw) {
        int[] out = {0, 0, 0};
        if (raw == null) return out;
        String clean = raw.trim();
        if (clean.startsWith("v") || clean.startsWith("V")) {
            clean = clean.substring(1);
        }
        int dash = clean.indexOf('-');
        if (dash >= 0) clean = clean.substring(0, dash);
        String[] parts = clean.split("\\.");
        for (int i = 0; i < Math.min(3, parts.length); i++) {
            try {
                out[i] = Integer.parseInt(parts[i].trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return out;
    }

    private AppUpdater() {
    }
}
