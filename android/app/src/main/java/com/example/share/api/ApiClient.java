package com.example.share.api;

import com.google.gson.Gson;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;

public class ApiClient {

    // 连宿主机后端。用电脑的 WLAN 局域网 IP（模拟器和真机都连这个）。
    // 注意：IP 是动态的，连不上时用 `ipconfig` 查最新「WLAN 的 IPv4」改这里。
    // 旧方案 10.0.2.2（模拟器 NAT 回环）在部分模拟器上会丢 App 的包，故改用局域网 IP。
    public static final String BASE_URL = "http://10.185.1.108:8080";

    private static OkHttpClient client;
    private static Gson gson;

    private ApiClient() {
    }

    public static OkHttpClient get() {
        if (client == null) {
            client = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .build();
        }
        return client;
    }

    public static Gson gson() {
        if (gson == null) {
            gson = new Gson();
        }
        return gson;
    }
}
