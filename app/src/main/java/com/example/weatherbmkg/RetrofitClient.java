package com.example.weatherbmkg;

import android.content.Context;
import okhttp3.Cache;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.File;
import java.io.IOException;

public class RetrofitClient {
    private static final String BASE_URL = "https://api.bmkg.go.id/";
    private static Retrofit retrofit = null;

    public static BMKGApiServices getService(Context context) {
        if (retrofit == null) {
            // Konfigurasi Cache 10 MB di direktori cache aplikasi
            File cacheDir = new File(context.getApplicationContext().getCacheDir(), "weather_cache");
            Cache cache = new Cache(cacheDir, 10 * 1024 * 1024);

            Interceptor offlineInterceptor = chain -> {
                Request request = chain.request();
                try {
                    // Coba request jaringan secara normal jika online
                    Response response = chain.proceed(request);
                    return response.newBuilder()
                            .header("Cache-Control", "public, max-age=60")
                            .removeHeader("Pragma")
                            .build();
                } catch (IOException e) {
                    // Jika offline, ambil data dari cache lokal (berlaku hingga 7 hari)
                    int maxStale = 60 * 60 * 24 * 7;
                    request = request.newBuilder()
                            .header("Cache-Control", "public, only-if-cached, max-stale=" + maxStale)
                            .removeHeader("Pragma")
                            .build();
                    return chain.proceed(request);
                }
            };

            OkHttpClient client = new OkHttpClient.Builder()
                    .cache(cache)
                    .addInterceptor(offlineInterceptor)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(BMKGApiServices.class);
    }
}
