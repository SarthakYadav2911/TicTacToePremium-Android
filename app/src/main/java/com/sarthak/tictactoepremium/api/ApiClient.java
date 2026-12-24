
package com.sarthak.tictactoepremium.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static final String BASE_URL = "http://192.168.29.20:8080/";

    private static Retrofit retrofit;

    public static RoomApi getRoomApi() {

        if (retrofit == null) {

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit.create(RoomApi.class);
    }

    public static String getWebSocketUrl() {

        return BASE_URL.replace("http://", "ws://")
                .replace("https://", "wss://") + "ws";
    }
}
