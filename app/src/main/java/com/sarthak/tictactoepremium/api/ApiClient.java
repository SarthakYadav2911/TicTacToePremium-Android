
package com.sarthak.tictactoepremium.api;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static final String BASE_URL =
            "https://tictactoe-premium-backend.onrender.com/";

    private static Retrofit retrofit;

    private static OkHttpClient okHttpClient;

    private static OkHttpClient getOkHttpClient() {

        if (okHttpClient == null) {

            okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(120, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .callTimeout(120, TimeUnit.SECONDS)
                    .retryOnConnectionFailure(true)
                    .build();
        }

        return okHttpClient;
    }

    public static RoomApi getRoomApi() {

        if (retrofit == null) {

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(getOkHttpClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit.create(RoomApi.class);
    }

    public static String getWebSocketUrl() {

        return BASE_URL.replace("https://", "wss://") + "ws";
    }
}
