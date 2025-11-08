package com.aaa.perevozki

data class DriverCheckResponse(
    val status: String,
    val driver: Driver?,
    val message: String?
)

//data class Driver(
//    val id_drivers: Int,
//    val name: String,
//    val phone: String,
//    val license_number: String,
//    val date_reg: String
//)
data class RouteResponse(
    val status: String,
    val route: RouteData?,
    val message: String?
)

data class RouteData(
    val id_fixed_routes: Int,
    val start_point: Long,
    val end_point: Long,
    val date: String,
    val streets: String
)
data class StopsResponse(
    val status: String,
    val stop_1: Stop?,
    val stop_2: Stop?,
    val stop_3: Stop?,
    val stop_4: Stop?,
    val stop_5: Stop?,
    val stop_6: Stop?,
    val stop_7: Stop?,
    val stop_8: Stop?,
    val stop_9: Stop?,
    val stop_10: Stop?
)

data class Stop(
    val id: Int,
    val name: String,
    val coordinates: String
)
