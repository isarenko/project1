//package com.aaa.perevozki
//
//import android.content.Intent
//import android.os.Bundle
//import android.widget.Button
//import android.widget.EditText
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//import retrofit2.Retrofit
//import retrofit2.converter.gson.GsonConverterFactory
//import com.aaa.perevozki.Driver
//import com.aaa.perevozki.DriverCheckResponse
//import okhttp3.OkHttpClient
//import java.util.concurrent.TimeUnit
//
//
//
//class MainActivity : AppCompatActivity() {
//
//    private lateinit var phoneInput: EditText
//    private lateinit var sendCodeButton: Button
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_main)
//
//        phoneInput = findViewById(R.id.phoneInput)
//        sendCodeButton = findViewById(R.id.sendCodeButton)
//
//        sendCodeButton.setOnClickListener {
//            val phone = phoneInput.text.toString()
//            if (phone.isNotEmpty()) {
//                checkDriver(phone)
//            } else {
//                Toast.makeText(this, "Введите номер телефона!", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }
//
//    private fun checkDriver(phone: String) {
//        val okHttpClient = OkHttpClient.Builder()
//            .connectTimeout(60, TimeUnit.SECONDS)
//            .readTimeout(60, TimeUnit.SECONDS)
//            .writeTimeout(60, TimeUnit.SECONDS)
//            .build()
//
//        val retrofit = Retrofit.Builder()
//            .baseUrl("http://10.0.2.2:5000")
//            .addConverterFactory(GsonConverterFactory.create())
//            .client(okHttpClient)
//            .build()
//
//        val apiService = retrofit.create(ApiService::class.java)
//
//        apiService.checkDriver(phone).enqueue(object : Callback<DriverCheckResponse> {
//            override fun onResponse(call: Call<DriverCheckResponse>, response: Response<DriverCheckResponse>) {
//                if (response.isSuccessful) {
//                    val driverCheckResponse = response.body()
//                    if (driverCheckResponse?.status == "success") {
//                        val driver = driverCheckResponse.driver
//                        Toast.makeText(this@MainActivity, "Добро пожаловать, ${driver?.name}", Toast.LENGTH_SHORT).show()
//                        val intent = Intent(this@MainActivity, SecondActivity::class.java)
//                        startActivity(intent)
//                    } else {
//                        Toast.makeText(this@MainActivity, driverCheckResponse?.message ?: "Водитель не найден", Toast.LENGTH_SHORT).show()
//                    }
//                } else {
//                    Toast.makeText(this@MainActivity, "Ошибка соединения с сервером", Toast.LENGTH_SHORT).show()
//                }
//            }
//
//            override fun onFailure(call: Call<DriverCheckResponse>, t: Throwable) {
//                Toast.makeText(this@MainActivity, "Сбой запроса: ${t.message}", Toast.LENGTH_SHORT).show()
//            }
//        })
//    }
//}

package com.aaa.perevozki

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.aaa.perevozki.R
import com.aaa.perevozki.SecondActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var phoneInput: EditText
    private lateinit var sendCodeButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        phoneInput = findViewById(R.id.phoneInput)
        sendCodeButton = findViewById(R.id.sendCodeButton)

        sendCodeButton.setOnClickListener {
            val phone = phoneInput.text.toString().trim()
            if (phone.isNotEmpty()) {
                checkDriverPhone(phone)
            } else {
                Toast.makeText(this, "Введите номер телефона!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkDriverPhone(phone: String) {
        lifecycleScope.launch {
            try {
                val exists = withContext(Dispatchers.IO) {
                    SupabaseApi.checkPhoneExistsInDrivers(phone)
                }

                if (exists) {
                    Toast.makeText(this@MainActivity, "Добро пожаловать!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@MainActivity, SecondActivity::class.java)
                    startActivity(intent)
                } else {
                    Toast.makeText(this@MainActivity, "Водитель с таким номером не найден", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@MainActivity, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}












