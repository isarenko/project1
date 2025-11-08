package com.aaa.perevozki

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("/check_driver")
    fun checkDriver(@Query("phone") phone: String): Call<DriverCheckResponse>
    @GET("/get_route")
    fun getRoute(@Query("id") routeId: Int): Call<RouteResponse>
    @GET("/get_stops")
    fun getStops(@Query("route_id") routeId: Int): Call<StopsResponse>
}

