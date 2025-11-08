package com.aaa.perevozki

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class SecondActivity : AppCompatActivity() {

    private lateinit var acceptButton: Button
    private lateinit var routeText: TextView
    private lateinit var departureTimeText: TextView
    private lateinit var arrivalTimeText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        acceptButton = findViewById(R.id.acceptButton)
        routeText = findViewById(R.id.routeText)
        departureTimeText = findViewById(R.id.departureTimeText)
        arrivalTimeText = findViewById(R.id.arrivalTimeText)
        loadRouteData(1)

        acceptButton.setOnClickListener {
            openThirdActivity()
        }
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
                        departureTimeText.text = "Время отправления: 13:10"
                        arrivalTimeText.text = "Время окончания: 13:50"
                    } else {
                        Toast.makeText(this@SecondActivity, "Маршрут не найден", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@SecondActivity, "Ошибка загрузки данных", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<RouteResponse>, t: Throwable) {
                Toast.makeText(this@SecondActivity, "Ошибка подключения: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun openThirdActivity() {
        val intent = Intent(this, ThirdActivity::class.java)
        startActivity(intent)
    }
}


