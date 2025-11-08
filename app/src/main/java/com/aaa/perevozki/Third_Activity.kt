package com.aaa.perevozki

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.gson.JsonObject
import com.yandex.mapkit.mapview.MapView
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

class ThirdActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var startRouteButton: Button
    private lateinit var starttripButton: Button
    private lateinit var routePanel: LinearLayout
    private lateinit var nextStopsContainer: LinearLayout
    private lateinit var nextStopsTitle: TextView
    private lateinit var nextStopsList: ListView
    private lateinit var mapView: MapView
    private var isExpanded = false

    private lateinit var routeText: TextView
    private lateinit var firstStop: TextView
    private lateinit var secondStop: TextView

    private val exampleTimes = listOf(
        "13:10", "13:13", "13:20", "13:25", "13:36",
        "13:45", "13:50", "13:57", "14:05", "14:10"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_third)

        // Инициализация элементов UI
        drawerLayout = findViewById(R.id.drawer_layout)
        val menuButton: View = findViewById(R.id.menu_button)
        startRouteButton = findViewById(R.id.start_route_button)
        routePanel = findViewById(R.id.route_panel)
        nextStopsContainer = findViewById(R.id.nextStopsContainer)
        nextStopsTitle = findViewById(R.id.nextStopsTitle)
        nextStopsList = findViewById(R.id.nextStopsList)
        starttripButton = findViewById(R.id.start_trip_button)

        routeText = findViewById(R.id.routeText)
        firstStop = findViewById(R.id.firstStop)
        secondStop = findViewById(R.id.secondStop)

        menuButton.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                drawerLayout.openDrawer(GravityCompat.START)
            }
        }

        startRouteButton.setOnClickListener {
            startRouteButton.visibility = View.GONE
            routePanel.visibility = View.VISIBLE
        }

        starttripButton.setOnClickListener { openFifthActivity() }

        nextStopsTitle.setOnClickListener { toggleNextStopsList() }

        loadRouteData(1)
    }

    private fun toggleNextStopsList() {
        if (isExpanded) {
            nextStopsList.visibility = View.GONE
            nextStopsTitle.setCompoundDrawablesWithIntrinsicBounds(0, 0, android.R.drawable.arrow_down_float, 0)
        } else {
            nextStopsList.visibility = View.VISIBLE
            nextStopsTitle.setCompoundDrawablesWithIntrinsicBounds(0, 0, android.R.drawable.arrow_up_float, 0)
        }
        isExpanded = !isExpanded
    }

    private fun openFifthActivity() {
        val intent = Intent(this, FifthActivity::class.java)
        startActivity(intent)
    }

    private fun loadRouteData(routeId: Int) {
        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:5000")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        apiService.getRoute(routeId).enqueue(object : Callback<RouteResponse> {
            override fun onResponse(call: Call<RouteResponse>, response: Response<RouteResponse>) {
                if (response.isSuccessful) {
                    val route = response.body()?.route
                    if (route != null) {
                        routeText.text = "Маршрут: ${route.streets}"
                        loadStops(routeId)
                    } else {
                        Toast.makeText(this@ThirdActivity, "Маршрут не найден", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@ThirdActivity, "Ошибка загрузки данных маршрута", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<RouteResponse>, t: Throwable) {
                Toast.makeText(this@ThirdActivity, "Ошибка подключения: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun loadStops(routeId: Int) {
        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:5000")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)
        apiService.getStops(routeId).enqueue(object : Callback<StopsResponse> {
            override fun onResponse(call: Call<StopsResponse>, response: Response<StopsResponse>) {
                if (response.isSuccessful) {
                    val stopsResponse = response.body()
                    if (stopsResponse != null && stopsResponse.status == "success") {
                        val stops = mutableListOf<Stop>()
                        stopsResponse.apply {
                            stop_1?.let { stops.add(it) }
                            stop_2?.let { stops.add(it) }
                            stop_3?.let { stops.add(it) }
                            stop_4?.let { stops.add(it) }
                            stop_5?.let { stops.add(it) }
                            stop_6?.let { stops.add(it) }
                            stop_7?.let { stops.add(it) }
                            stop_8?.let { stops.add(it) }
                            stop_9?.let { stops.add(it) }
                            stop_10?.let { stops.add(it) }
                        }

                        findViewById<TextView>(R.id.firstStop).text = "1. ${stops.getOrNull(0)?.name ?: "Нет"} - ${exampleTimes.getOrNull(0) ?: "???"}"

                        findViewById<TextView>(R.id.secondStop).text = "2. ${stops.getOrNull(1)?.name ?: "Нет"} - ${exampleTimes.getOrNull(1) ?: "???"}"
                        val nextStops = stops.drop(2).mapIndexed { index, stop ->
                            val time = exampleTimes.getOrNull(index + 2) ?: "время неизвестно"
                            "${index + 3}. ${stop.name} - $time"
                        }
                        val listView = findViewById<ListView>(R.id.nextStopsList)
                        val adapter = ArrayAdapter(this@ThirdActivity, android.R.layout.simple_list_item_1, nextStops)
                        listView.adapter = adapter
                    } else {
                        Toast.makeText(this@ThirdActivity, "Остановки не найдены", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@ThirdActivity, "Ошибка сервера", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<StopsResponse>, t: Throwable) {
                Toast.makeText(this@ThirdActivity, "Ошибка подключения: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}







