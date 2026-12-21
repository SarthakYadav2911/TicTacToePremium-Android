package com.sarthak.tictactoepremium.api;

import com.sarthak.tictactoepremium.models.RoomResponse;
import com.sarthak.tictactoepremium.models.JoinRoomRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface RoomApi {

    @POST("api/rooms/create")
    Call<RoomResponse> createRoom();

    @POST("api/rooms/join")
    Call<RoomResponse> joinRoom(@Body JoinRoomRequest request);

}
