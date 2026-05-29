package swust.edu.lab6.utils;

import okhttp3.Cache;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class HttpUtils {
    private static volatile OkHttpClient okHttpClient;
    private static Cache cache;

    private static OkHttpClient getClientInstance() {
        if (okHttpClient == null) {
            synchronized (HttpUtils.class) {
                if (okHttpClient == null) {
                    cache = new Cache(new File("cache"), 10 * 1024 * 1024);
                    okHttpClient = new OkHttpClient.Builder()
                            .connectTimeout(10, TimeUnit.SECONDS)
                            .readTimeout(10, TimeUnit.SECONDS)
                            .writeTimeout(10, TimeUnit.SECONDS)
                            .cache(cache)
                            .build();
                }
            }
        }
        return okHttpClient;
    }

    public static String get(String url) throws IOException {
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        Response response = getClientInstance().newCall(request).execute();
        if (response.isSuccessful() && response.body() != null) {
            return response.body().string();
        }
        throw new IOException("Request failed: " + response.code());
    }

    public static OkHttpClient getClient() {
        return getClientInstance();
    }

    public static void clearCache() {
        if (cache != null) {
            try {
                cache.evictAll();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    public static String fetchHtml(String url) throws IOException {
        return get(url);
    }
}
