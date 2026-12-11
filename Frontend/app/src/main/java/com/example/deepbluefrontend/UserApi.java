package com.example.deepbluefrontend;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface UserApi {

    @POST("user/signup")
    Call<UserModel> registerUser(@Body UserModel user);

    @POST("user/login")
    Call<ResponseBody> loginUser(@Body UserModel user);
}
