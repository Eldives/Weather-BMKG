package com.example.weatherbmkg;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface BMKGApiServices {
    @GET("publik/prakiraan-cuaca")
    Call<WeatherResponse> getPrakiraanCuaca(@Query("adm4") String kodeWilayah);
}
