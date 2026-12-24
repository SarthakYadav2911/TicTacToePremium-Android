
package com.sarthak.tictactoepremium.api;

import com.sarthak.tictactoepremium.models.CreateRoomRequest;
import com.sarthak.tictactoepremium.models.JoinRoomRequest;
import com.sarthak.tictactoepremium.models.RoomResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface RoomApi {

    @POST("api/rooms/create")
    Call<RoomResponse> createRoom(@Body CreateRoomRequest request);

    @POST("api/rooms/join")
    Call<RoomResponse> joinRoom(@Body JoinRoomRequest request);

    @POST("api/rooms/{roomCode}/rematch")
    Call<RoomResponse> acceptRematch(
            @Path("roomCode") String roomCode,
            @Query("playerId") String playerId
    );
}
