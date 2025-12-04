package com.example.medi_connect.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.medi_connect.API.RetrofitClient
import com.example.medi_connect.R
import com.example.medi_connect.donordashactivity
import com.example.medi_connect.donorprofactivity
import com.example.medi_connect.hospitaldashactivity
import com.example.medi_connect.models.DefaultResponse
import com.example.medi_connect.models.DefaultResponse1
import com.example.medi_connect.models.LoginRequest
import com.example.medi_connect.models.LoginRequest1
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class  loginactivity: AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main1)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets

        }

        val emailOrPhone1 = findViewById<EditText>(R.id.emailOrPhoneEditText)
        val password1 = findViewById<EditText>(R.id.passwordEditText)

        val loginBtn = findViewById<Button>(R.id.loginButton)






        loginBtn.setOnClickListener {

            val  emailOrPhone= emailOrPhone1.text.toString().trim()
            val password = password1.text.toString().trim()

            val request=LoginRequest(emailOrPhone,password)


            RetrofitClient.instance.login(request)
                .enqueue(object : Callback<DefaultResponse> {
                    override fun onResponse(
                        call: Call<DefaultResponse>,
                        response: Response<DefaultResponse>
                    ) {
                        if (response.isSuccessful && response.body() != null) {

                            Toast.makeText(applicationContext, response.body()!!.message, Toast.LENGTH_LONG).show()

                            val fullString =response.body()!!.message

                            // 1. Extract "Login Succesfull" (first 16 characters)
                            val loginMessage = fullString.substring(0, 16) // or fullString.take(16)

                                // 2. Extract "D12345" (remaining characters)
                            val donorId = fullString.substring(16)
                            val donor_id = donorId.toLong()

                            if(loginMessage=="Login Succesfull"){
                                val intent = Intent(this@loginactivity, donordashactivity::class.java)
                                intent.putExtra("EMAIL_OR_PHONE", emailOrPhone)
                                intent.putExtra("LOGINREC_ID",donorId)
                                startActivity(intent)
                            }
                            if(response.body()!!.message=="Login Succesfull1"){

                                   val emailOrPhone = emailOrPhone1.text.toString().trim()
                                  val password = password1.text.toString().trim()

                                  val request = LoginRequest1(emailOrPhone, password)


                                RetrofitClient.instance.loginrec_id(request)
                                        .enqueue(object : Callback<DefaultResponse1> {
                                            override fun onResponse(
                                                call: Call<DefaultResponse1>,
                                                response: Response<DefaultResponse1>
                                            ) {

                                                if (response.isSuccessful && response.body() != null) {

                                                    Toast.makeText(this@loginactivity, ""+response.body()!!.message, Toast.LENGTH_SHORT).show()

                                                    if (response.body()!!.message != -1L) {

                                                        Toast.makeText(this@loginactivity, ""+response.body()!!.message, Toast.LENGTH_SHORT).show()

                                                        val intent = Intent(this@loginactivity, hospitaldashactivity::class.java)
                                                        intent.putExtra("EMAIL_OR_PHONE", emailOrPhone)
                                                        intent.putExtra("LOGINREC_ID",response.body()!!.message)
                                                        startActivity(intent)
                                                    }
                                                    else {
                                                        Toast.makeText(
                                                            this@loginactivity,
                                                            "hiii",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                } else {
                                                    Toast.makeText(applicationContext, "failed to get recp_id", Toast.LENGTH_SHORT).show()
                                                }
                                            }

                                            override fun onFailure(call: Call<DefaultResponse1>, t: Throwable) {
                                                Toast.makeText(applicationContext, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        })

                            }


                        } else {
                            Log.e("API_RESPONSE", "Code: ${response.code()}")
                            Log.e("API_RESPONSE", "Error body: ${response.errorBody()?.string()}")
                            Toast.makeText(applicationContext, "Failed to login. Try again.", Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                        t.printStackTrace()
                        Toast.makeText(applicationContext, "Error: ${t.message}", Toast.LENGTH_LONG).show()
                    }
                })


        }

        val accTextView = findViewById<TextView>(R.id.acc)

        accTextView.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        val hisbtn= findViewById<Button>(R.id.button1)
        hisbtn.setOnClickListener {
            val intent = Intent(this, hospitaldashactivity::class.java)
            startActivity(intent)
        }





    }
}