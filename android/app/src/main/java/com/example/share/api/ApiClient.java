package com.example.share.api;

import com.google.gson.Gson;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;

public class ApiClient {

    // 模拟器访问本机用 10.0.2.2；真机改成电脑局域网 IP，例如 http://192.168.x.x:8080
    public static final String BASE_URL = "http://10.0.2.2:8080";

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
