package com.example.share.api;

import android.content.Context;
import android.util.Log;

import com.example.share.api.model.Material;
import com.example.share.api.model.Post;
import com.example.share.api.model.PostDetail;
import com.example.share.api.model.Reply;
import com.example.share.api.model.User;
import com.example.share.util.SessionManager;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ApiService {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final MediaType OCTET = MediaType.get("application/octet-stream");

    private ApiService() {
    }

    // ---- 认证 ----

    public static User register(Context ctx, String username, String password, String nickname) throws IOException {
        JsonObject o = new JsonObject();
        o.addProperty("username", username);
        o.addProperty("password", password);
        o.addProperty("nickname", nickname);
        return ApiClient.gson().fromJson(post(ctx, "/api/register", o.toString(), false), User.class);
    }

    public static LoginResult login(Context ctx, String username, String password) throws IOException {
        JsonObject o = new JsonObject();
        o.addProperty("username", username);
        o.addProperty("password", password);
        return ApiClient.gson().fromJson(post(ctx, "/api/login", o.toString(), false), LoginResult.class);
    }

    public static User me(Context ctx) throws IOException {
        return ApiClient.gson().fromJson(get(ctx, "/api/user/me", true), User.class);
    }

    public static User updateMe(Context ctx, String nickname, String bio, String password) throws IOException {
        JsonObject o = new JsonObject();
        if (nickname != null) o.addProperty("nickname", nickname);
        if (bio != null) o.addProperty("bio", bio);
        if (password != null) o.addProperty("password", password);
        return ApiClient.gson().fromJson(put(ctx, "/api/user/me", o.toString(), true), User.class);
    }

    public static User getUser(Context ctx, long id) throws IOException {
        return ApiClient.gson().fromJson(get(ctx, "/api/user/" + id, false), User.class);
    }

    public static List<Post> getUserPosts(Context ctx, long id) throws IOException {
        Type t = new TypeToken<List<Post>>() {
        }.getType();
        return ApiClient.gson().fromJson(get(ctx, "/api/users/" + id + "/posts", false), t);
    }

    // ---- 帖子 ----

    public static List<Post> getPosts(Context ctx) throws IOException {
        Type t = new TypeToken<List<Post>>() {
        }.getType();
        return ApiClient.gson().fromJson(get(ctx, "/api/posts", false), t);
    }

    public static PostDetail getPost(Context ctx, long id) throws IOException {
        return ApiClient.gson().fromJson(get(ctx, "/api/posts/" + id, false), PostDetail.class);
    }

    public static Post createPost(Context ctx, String title, String content, List<Long> materialIds) throws IOException {
        JsonObject o = new JsonObject();
        o.addProperty("title", title);
        o.addProperty("content", content);
        o.add("materialIds", ApiClient.gson().toJsonTree(materialIds == null ? List.of() : materialIds));
        return ApiClient.gson().fromJson(post(ctx, "/api/posts", o.toString(), true), Post.class);
    }

    public static Reply reply(Context ctx, long postId, String content) throws IOException {
        JsonObject o = new JsonObject();
        o.addProperty("content", content);
        return ApiClient.gson().fromJson(post(ctx, "/api/posts/" + postId + "/replies", o.toString(), true), Reply.class);
    }

    // ---- 资料 ----

    public static List<Material> getMaterials(Context ctx, Long ownerId, String category, String q) throws IOException {
        HttpUrl.Builder url = HttpUrl.get(ApiClient.BASE_URL + "/api/materials").newBuilder();
        if (ownerId != null) url.addQueryParameter("owner", String.valueOf(ownerId));
        if (category != null && !category.isEmpty()) url.addQueryParameter("category", category);
        if (q != null && !q.isEmpty()) url.addQueryParameter("q", q);
        Request request = new Request.Builder().url(url.build()).get().build();
        Type t = new TypeToken<List<Material>>() {
        }.getType();
        return ApiClient.gson().fromJson(execute(request), t);
    }

    public static Material getMaterial(Context ctx, long id) throws IOException {
        return ApiClient.gson().fromJson(get(ctx, "/api/materials/" + id, false), Material.class);
    }

    public static Material uploadMaterial(Context ctx, byte[] bytes, String filename,
                                          String title, String description, String category) throws IOException {
        RequestBody fileBody = RequestBody.create(OCTET, bytes);
        MultipartBody body = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("file", filename, fileBody)
                .addFormDataPart("title", title)
                .addFormDataPart("description", description == null ? "" : description)
                .addFormDataPart("category", category == null ? "" : category)
                .build();
        Request.Builder b = new Request.Builder().url(ApiClient.BASE_URL + "/api/materials/upload").post(body);
        b.header("Authorization", "Bearer " + SessionManager.getToken(ctx));
        return ApiClient.gson().fromJson(execute(b.build()), Material.class);
    }

    public static void saveMaterial(Context ctx, long id) throws IOException {
        post(ctx, "/api/materials/" + id + "/save", "{}", true);
    }

    public static void unsaveMaterial(Context ctx, long id) throws IOException {
        delete(ctx, "/api/materials/" + id + "/save", true);
    }

    public static List<Material> myLibrary(Context ctx) throws IOException {
        Type t = new TypeToken<List<Material>>() {
        }.getType();
        return ApiClient.gson().fromJson(get(ctx, "/api/user/me/library", true), t);
    }

    public static byte[] download(Context ctx, long materialId) throws IOException {
        Request request = new Request.Builder()
                .url(ApiClient.BASE_URL + "/api/materials/" + materialId + "/download").get().build();
        try (Response resp = ApiClient.get().newCall(request).execute()) {
            if (!resp.isSuccessful()) {
                throw new ApiException(resp.code(), "下载失败");
            }
            return resp.body() != null ? resp.body().bytes() : new byte[0];
        }
    }

    // ---- 底层 ----

    private static String get(Context ctx, String path, boolean auth) throws IOException {
        Request.Builder b = new Request.Builder().url(ApiClient.BASE_URL + path).get();
        if (auth) b.header("Authorization", "Bearer " + SessionManager.getToken(ctx));
        return execute(b.build());
    }

    private static String post(Context ctx, String path, String json, boolean auth) throws IOException {
        Request.Builder b = new Request.Builder().url(ApiClient.BASE_URL + path).post(RequestBody.create(JSON, json));
        if (auth) b.header("Authorization", "Bearer " + SessionManager.getToken(ctx));
        return execute(b.build());
    }

    private static String put(Context ctx, String path, String json, boolean auth) throws IOException {
        Request.Builder b = new Request.Builder().url(ApiClient.BASE_URL + path).put(RequestBody.create(JSON, json));
        if (auth) b.header("Authorization", "Bearer " + SessionManager.getToken(ctx));
        return execute(b.build());
    }

    private static String delete(Context ctx, String path, boolean auth) throws IOException {
        Request.Builder b = new Request.Builder().url(ApiClient.BASE_URL + path).delete();
        if (auth) b.header("Authorization", "Bearer " + SessionManager.getToken(ctx));
        return execute(b.build());
    }

    private static String execute(Request request) throws IOException {
        try (Response resp = ApiClient.get().newCall(request).execute()) {
            String body = resp.body() != null ? resp.body().string() : "";
            if (!resp.isSuccessful()) {
                throw new ApiException(resp.code(), extractError(body));
            }
            return body;
        } catch (IOException e) {
            Log.e("Share", "网络请求失败 URL=" + request.url(), e);
            throw e;
        }
    }

    private static String extractError(String body) {
        try {
            JsonObject o = JsonParser.parseString(body).getAsJsonObject();
            if (o.has("error")) {
                return o.get("error").getAsString();
            }
        } catch (Exception ignored) {
        }
        return "请求失败";
    }

    public static class LoginResult {
        public String token;
        public User user;
    }
}
