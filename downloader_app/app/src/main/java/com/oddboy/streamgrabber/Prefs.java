package com.oddboy.streamgrabber;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

public class Prefs {
    private static final String PREF_NAME = "streamgrabber_prefs";
    private static final String KEY_AUDIO_URI = "audio_folder_uri";
    private static final String KEY_VIDEO_URI = "video_folder_uri";
    private static final String KEY_DIRECT_DOWNLOAD = "direct_download";
    private static final String KEY_AUTO_DISMISS = "auto_dismiss";
    private static final String KEY_DEFAULT_FORMAT = "default_format"; // m4a or mp4
    private static final String KEY_AUDIO_QUALITY = "audio_quality";   // 320k, 256k, 192k, 128k
    private static final String KEY_VIDEO_QUALITY = "video_quality";   // 1080p, 720p, 480p, 360p

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static Uri getAudioFolderUri(Context context) {
        String uriStr = getPrefs(context).getString(KEY_AUDIO_URI, null);
        return uriStr != null ? Uri.parse(uriStr) : null;
    }

    public static void setAudioFolderUri(Context context, Uri uri) {
        getPrefs(context).edit().putString(KEY_AUDIO_URI, uri != null ? uri.toString() : null).apply();
    }

    public static Uri getVideoFolderUri(Context context) {
        String uriStr = getPrefs(context).getString(KEY_VIDEO_URI, null);
        return uriStr != null ? Uri.parse(uriStr) : null;
    }

    public static void setVideoFolderUri(Context context, Uri uri) {
        getPrefs(context).edit().putString(KEY_VIDEO_URI, uri != null ? uri.toString() : null).apply();
    }

    public static boolean isDirectDownload(Context context) {
        return getPrefs(context).getBoolean(KEY_DIRECT_DOWNLOAD, false);
    }

    public static void setDirectDownload(Context context, boolean direct) {
        getPrefs(context).edit().putBoolean(KEY_DIRECT_DOWNLOAD, direct).apply();
    }

    public static boolean isAutoDismiss(Context context) {
        return getPrefs(context).getBoolean(KEY_AUTO_DISMISS, true);
    }

    public static void setAutoDismiss(Context context, boolean autoDismiss) {
        getPrefs(context).edit().putBoolean(KEY_AUTO_DISMISS, autoDismiss).apply();
    }

    public static String getDefaultFormat(Context context) {
        return getPrefs(context).getString(KEY_DEFAULT_FORMAT, "m4a");
    }

    public static void setDefaultFormat(Context context, String format) {
        getPrefs(context).edit().putString(KEY_DEFAULT_FORMAT, format).apply();
    }

    public static String getAudioQuality(Context context) {
        return getPrefs(context).getString(KEY_AUDIO_QUALITY, "320k");
    }

    public static void setAudioQuality(Context context, String quality) {
        getPrefs(context).edit().putString(KEY_AUDIO_QUALITY, quality).apply();
    }

    public static String getVideoQuality(Context context) {
        return getPrefs(context).getString(KEY_VIDEO_QUALITY, "1080p");
    }

    public static void setVideoQuality(Context context, String quality) {
        getPrefs(context).edit().putString(KEY_VIDEO_QUALITY, quality).apply();
    }
}
