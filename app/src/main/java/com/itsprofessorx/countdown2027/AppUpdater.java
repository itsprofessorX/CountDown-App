package com.itsprofessorx.countdown2027;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.TypedValue;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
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
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Zero-dependency in-app updater backed by GitHub Releases.
 * Features a live AMOLED download progress bar dialog, redirect handling,
 * proper OpenableColumns ContentProvider install URI, and graceful fallback.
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
                conn = openWithRedirects(LATEST_API, "application/vnd.github+json", 8000);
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
                long apkSize = -1L;
                JSONArray assets = json.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject a = assets.getJSONObject(i);
                        String name = a.optString("name", "");
                        if (name.endsWith(".apk")) {
                            apkUrl = a.optString("browser_download_url", null);
                            apkSize = a.optLong("size", -1L);
                            break;
                        }
                    }
                }

                String current = getCurrentVersionName(activity);
                if (isNewerVersion(tag, current)) {
                    final String finalApkUrl = apkUrl;
                    final long finalApkSize = apkSize;
                    final String finalHtmlUrl = htmlUrl;
                    MAIN.post(() -> {
                        if (!activity.isFinishing() && !activity.isDestroyed()) {
                            showUpdateDialog(activity, tag, current, body, finalApkUrl, finalApkSize, finalHtmlUrl);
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
            long apkSize,
            String htmlUrl) {
        String shortNotes = notes.length() > 260 ? notes.substring(0, 260) + "…" : notes;
        String sizeLine = apkSize > 0 ? "  (" + formatBytes(apkSize) + ")" : "";
        String msg = "Current: v" + currentVer + "\nLatest: " + latestTag + sizeLine
                + (shortNotes.isEmpty() ? "" : "\n\n" + shortNotes);

        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Update Available")
                .setMessage(msg)
                .setNeutralButton("Releases Page", (d, w) -> openBrowser(activity, htmlUrl))
                .setNegativeButton("Later", null)
                .setPositiveButton("Update Now", (d, w) -> {
                    if (apkUrl != null && !apkUrl.isEmpty()) {
                        downloadAndInstall(activity, apkUrl, apkSize, latestTag, htmlUrl);
                    } else {
                        openBrowser(activity, htmlUrl);
                    }
                })
                .show();
    }

    private static void downloadAndInstall(
            Activity activity,
            String apkUrl,
            long expectedSize,
            String tag,
            String fallbackUrl) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !activity.getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle("Install Permission Needed")
                    .setMessage("Allow \"Install unknown apps\" for Countdown 2028 so updates install directly inside the app.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Allow", (d, w) -> {
                        try {
                            Intent perm = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                    Uri.parse("package:" + activity.getPackageName()));
                            activity.startActivity(perm);
                        } catch (Exception e) {
                            openBrowser(activity, fallbackUrl);
                        }
                    })
                    .show();
            return;
        }

        // Build sleek AMOLED in-app progress dialog
        ThemePalette.Theme theme = ThemePalette.current(activity);
        int pad = dp(activity, 22);
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(pad, dp(activity, 14), pad, dp(activity, 10));

        TextView statusText = new TextView(activity);
        statusText.setText("Connecting…");
        statusText.setTextColor(Color.parseColor("#D4D4D8"));
        statusText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        body.addView(statusText);

        ProgressBar progressBar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setIndeterminate(true);
        progressBar.setProgressTintList(ColorStateList.valueOf(theme.accent));
        progressBar.setProgressBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#27272A")));
        LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(activity, 8));
        pbLp.topMargin = dp(activity, 14);
        body.addView(progressBar, pbLp);

        TextView detailText = new TextView(activity);
        detailText.setText("0%");
        detailText.setTextColor(theme.accentSoft);
        detailText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        detailText.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        detailText.setPadding(0, dp(activity, 8), 0, 0);
        body.addView(detailText);

        AtomicBoolean cancelled = new AtomicBoolean(false);
        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Downloading " + tag)
                .setView(body)
                .setCancelable(false)
                .setNegativeButton("Cancel", (d, w) -> cancelled.set(true))
                .create();
        dialog.show();

        new Thread(() -> {
            HttpURLConnection conn = null;
            File outFile = null;
            try {
                File dir = new File(activity.getCacheDir(), "updates");
                if (!dir.exists() && !dir.mkdirs()) {
                    throw new IllegalStateException("Cannot create cache dir");
                }
                // Clear previous APKs
                File[] old = dir.listFiles((d, n) -> n.endsWith(".apk"));
                if (old != null) {
                    for (File f : old) f.delete();
                }
                String safeTag = tag.replaceAll("[^a-zA-Z0-9._-]", "_");
                outFile = new File(dir, "Countdown-2028-" + safeTag + ".apk");

                conn = openWithRedirects(apkUrl, "application/octet-stream", 20000);
                int code = conn.getResponseCode();
                if (code != 200) {
                    throw new IllegalStateException("HTTP " + code);
                }

                long total = conn.getContentLengthLong();
                if (total <= 0) total = expectedSize;
                final long finalTotal = total;

                MAIN.post(() -> {
                    statusText.setText("Downloading update package…");
                    if (finalTotal > 0) {
                        progressBar.setIndeterminate(false);
                    }
                });

                long downloaded = 0L;
                int lastPct = -1;
                long lastUiUpdate = 0L;

                try (InputStream in = conn.getInputStream();
                     FileOutputStream out = new FileOutputStream(outFile)) {
                    byte[] buf = new byte[8192];
                    int read;
                    while ((read = in.read(buf)) != -1) {
                        if (cancelled.get()) {
                            outFile.delete();
                            MAIN.post(() -> safeDismiss(dialog));
                            return;
                        }
                        out.write(buf, 0, read);
                        downloaded += read;

                        long now = System.currentTimeMillis();
                        int pct = finalTotal > 0 ? (int) Math.min(100, (downloaded * 100L) / finalTotal) : -1;
                        if (pct != lastPct || now - lastUiUpdate > 120L) {
                            lastPct = pct;
                            lastUiUpdate = now;
                            final long fDown = downloaded;
                            final int fPct = pct;
                            MAIN.post(() -> {
                                if (fPct >= 0) {
                                    progressBar.setProgress(fPct);
                                    detailText.setText(String.format(Locale.US, "%d%%  ·  %s / %s",
                                            fPct, formatBytes(fDown), formatBytes(finalTotal)));
                                } else {
                                    detailText.setText(formatBytes(fDown) + " downloaded");
                                }
                            });
                        }
                    }
                    out.flush();
                }

                if (outFile.length() < 10_000L) {
                    throw new IllegalStateException("Downloaded APK is incomplete");
                }

                final File readyFile = outFile;
                MAIN.post(() -> {
                    statusText.setText("Ready to install!");
                    progressBar.setIndeterminate(false);
                    progressBar.setProgress(100);
                    safeDismiss(dialog);
                    launchInstaller(activity, readyFile, fallbackUrl);
                });
            } catch (Exception e) {
                if (outFile != null && outFile.exists()) outFile.delete();
                MAIN.post(() -> {
                    safeDismiss(dialog);
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                                .setTitle("Download Failed")
                                .setMessage("Could not download the update inside the app.\nYou can install it directly from GitHub Releases.")
                                .setNegativeButton("Close", null)
                                .setPositiveButton("Open Releases", (d, w) -> openBrowser(activity, fallbackUrl))
                                .show();
                    }
                });
            } finally {
                if (conn != null) conn.disconnect();
            }
        }, "AppUpdaterDownload").start();
    }

    private static HttpURLConnection openWithRedirects(String startUrl, String accept, int timeoutMs) throws Exception {
        String currentUrl = startUrl;
        for (int hops = 0; hops < 6; hops++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(currentUrl).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(timeoutMs);
            conn.setReadTimeout(timeoutMs);
            conn.setRequestProperty("Accept", accept);
            conn.setRequestProperty("User-Agent", "Countdown2028-Android");
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_PERM
                    || code == HttpURLConnection.HTTP_MOVED_TEMP
                    || code == HttpURLConnection.HTTP_SEE_OTHER
                    || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) throw new IllegalStateException("Empty redirect");
                currentUrl = new URL(new URL(currentUrl), loc).toString();
                continue;
            }
            return conn;
        }
        throw new IllegalStateException("Too many redirects");
    }

    private static void launchInstaller(Activity activity, File apkFile, String fallbackUrl) {
        try {
            Uri uri = Uri.parse("content://" + activity.getPackageName() + ".apkprovider/" + apkFile.getName());
            Intent install = new Intent(Intent.ACTION_VIEW);
            install.setDataAndType(uri, "application/vnd.android.package-archive");
            install.setClipData(ClipData.newRawUri("update.apk", uri));
            install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(install);
        } catch (Exception e) {
            openBrowser(activity, fallbackUrl);
        }
    }

    private static void safeDismiss(AlertDialog dialog) {
        try {
            if (dialog != null && dialog.isShowing()) dialog.dismiss();
        } catch (Exception ignored) {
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

    private static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    private static int dp(Context ctx, float v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics()));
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
