package es.ugr.dss.dssshop.api;

import es.ugr.dss.dssshop.model.UserInfo;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;

public interface AuthApi {

    @GET("api/auth/me")
    Call<UserInfo> me(@Header("Authorization") String auth);
}