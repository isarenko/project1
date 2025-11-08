package com.aaa.perevozki

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import android.graphics.Color
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

class FifthActivity : AppCompatActivity() {
    private lateinit var stopListContainer: LinearLayout
    private lateinit var routeInfo: TextView
    private lateinit var stopButton: Button
    private lateinit var continueButton: Button
    private lateinit var finishRouteButton: Button

    private val stops = mutableListOf<Stop>()
    private var currentStopIndex = 0
    private var stopsCompleted = 0
    private var extraStopAdded = false
    private val startTime = "13:00"
    private var endTime: String? = null
    private var routeId: Int = 0

    private val exampleTimes = listOf(
        "13:10", "13:13", "13:20", "13:25", "13:36",
        "13:45", "13:50", "13:57", "14:05", "14:10"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fifth)

        stopListContainer = findViewById(R.id.stop_list_container)
        routeInfo = findViewById(R.id.route_info)
        stopButton = findViewById(R.id.stop_button)
        continueButton = findViewById(R.id.continue_button)
        finishRouteButton = findViewById(R.id.finish_route_button)

        stopButton.isEnabled = true
        continueButton.isEnabled = false
        finishRouteButton.visibility = View.GONE

        routeId = intent.getIntExtra("route_id", 0)
        loadStops(routeId)

        stopButton.setOnClickListener { onStopButtonClicked() }
        continueButton.setOnClickListener { onContinueButtonClicked() }
        finishRouteButton.setOnClickListener { showStatisticsDialog() }
    }

    private fun loadStops(routeId: Int) {
        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:5000")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(ApiService::class.java)

        api.getStops(routeId).enqueue(object : Callback<StopsResponse> {
            override fun onResponse(call: Call<StopsResponse>, response: Response<StopsResponse>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.status == "success") {
                        val allStops = listOfNotNull(
                            body.stop_1, body.stop_2, body.stop_3, body.stop_4, body.stop_5,
                            body.stop_6, body.stop_7, body.stop_8, body.stop_9, body.stop_10
                        )
                        stops.clear()
                        stops.addAll(allStops)
                        updateStopList()
                    }
                } else {
                    Toast.makeText(this@FifthActivity, "Ошибка загрузки остановок", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<StopsResponse>, t: Throwable) {
                Toast.makeText(this@FifthActivity, "Ошибка: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateStopList() {
        stopListContainer.removeAllViews()

        stops.forEachIndexed { index, stop ->
            val time = exampleTimes.getOrNull(index) ?: "время неизвестно"
            val stopView = TextView(this).apply {
                text = "${stop.name} - $time"
                setPadding(16, 8, 16, 8)
                textSize = 16f
                setTextColor(ContextCompat.getColor(context, android.R.color.black))

                if (index == currentStopIndex) {
                    setBackgroundColor(Color.parseColor("#33007B"))
                    setTextColor(Color.WHITE)
                }
            }
            stopListContainer.addView(stopView)
        }

        if (stops.isEmpty()) {
            stopButton.visibility = View.GONE
            continueButton.visibility = View.GONE
            finishRouteButton.visibility = View.VISIBLE
            routeInfo.text = "Маршрут завершён"
        } else {
            stopButton.visibility = View.VISIBLE
            continueButton.visibility = if (stops.size > 1) View.VISIBLE else View.GONE
            finishRouteButton.visibility = View.GONE
        }
    }

    private fun onStopButtonClicked() {
        if (stops.size == 1) {
            stops.removeAt(0)
            stopButton.visibility = View.GONE
            continueButton.visibility = View.GONE
            finishRouteButton.visibility = View.VISIBLE
            routeInfo.text = "Маршрут завершён"
        } else {
            stopButton.isEnabled = false
            continueButton.isEnabled = true
        }
    }

    private fun onContinueButtonClicked() {
        if (stops.isNotEmpty()) {
            stops.removeAt(currentStopIndex)
            stopsCompleted++

            if (stopsCompleted == 3 && !extraStopAdded) {
                extraStopAdded = true
                Toast.makeText(this, "Добавлена новая остановка", Toast.LENGTH_LONG).show()
            }

            if (stops.isEmpty()) {
                stopButton.visibility = View.GONE
                continueButton.visibility = View.GONE
                finishRouteButton.visibility = View.VISIBLE
                routeInfo.text = "Маршрут завершён"
            } else {
                stopButton.isEnabled = true
                continueButton.isEnabled = false
                updateStopList()
            }
        }
    }

    private fun showStatisticsDialog() {
        endTime = "14:00"

        val statsMessage = """
        Статистика маршрута:
        • Время начала: $startTime
        • Время окончания: $endTime
        • Количество остановок: ${stopsCompleted + (if (extraStopAdded) 1 else 0)}
        """.trimIndent()

        val dialog = AlertDialog.Builder(this)
            .setTitle("Маршрут завершён")
            .setMessage(statsMessage)
            .setNegativeButton("Перейти к следующему маршруту") { _, _ ->
                goToNextRoute()
            }
            .setPositiveButton("Окончить рейс") { _, _ ->
                finishRoute()
            }
            .setCancelable(false)
            .create()

        dialog.show()
    }

    private fun finishRoute() {
        val intent = Intent(this, ThirdActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun goToNextRoute() {
        val intent = Intent(this, SecondActivity::class.java)
        startActivity(intent)
        finish()
    }
}




