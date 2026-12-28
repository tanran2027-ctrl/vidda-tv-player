package com.fongmi.android.tv.utils;

import com.github.catvod.utils.Prefers;

import java.util.ArrayList;
import java.util.List;

public class Github {

    // 自有仓库 GitHub Release：APK 与清单 JSON 都作为 latest release 资产上传。
    private static final String GITHUB = "https://github.com/tanran2027-ctrl/vidda-tv-player/releases/latest/download";
    private static final String PREF_MIRROR = "update_mirror";

    private static volatile String baseUrl;

    public static String getUrl() {
        if (baseUrl == null) baseUrl = resolveBase();
        return baseUrl;
    }

    public static void setMirror(String mirror) {
        Prefers.put(PREF_MIRROR, mirror);
        baseUrl = GITHUB;
    }

    public static String getMirror() {
        return Prefers.getString(PREF_MIRROR, "auto");
    }

    private static String resolveBase() {
        return GITHUB;
    }

    private static String getUrl(String name) {
        return getUrl() + "/" + name;
    }

    public static String getJson(String name) {
        return getUrl(name + ".json");
    }

    public static String getApk(String name) {
        return getUrl(name + ".apk");
    }

    public static String getGithubRelease(String file) {
        // GITHUB already ends with /releases/latest/download, which is the only
        // asset path GitHub serves: /releases/latest/<file> answers 404.
        return GITHUB + "/" + file;
    }

    public static String getServerApk(String name) {
        return GITHUB + "/" + name;
    }

    public static String getServerJson(String name) {
        return GITHUB + "/" + name + ".json";
    }

    public static List<String> getJsonCandidates(String name) {
        List<String> result = new ArrayList<>();
        result.add(GITHUB + "/" + name + ".json");
        return result.stream().distinct().collect(java.util.stream.Collectors.toList());
    }

    public static String getBase() {
        return getUrl();
    }
}
