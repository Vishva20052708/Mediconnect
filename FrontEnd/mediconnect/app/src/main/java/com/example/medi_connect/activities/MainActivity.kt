package com.example.medi_connect.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.medi_connect.API.RetrofitClient
import com.example.medi_connect.R
import com.example.medi_connect.donordashactivity
import com.example.medi_connect.models.DefaultResponse
import com.example.medi_connect.models.SignUpRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var fullNameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var roleSpinner: Spinner
    private lateinit var registerButton: Button

    private val roles = arrayOf("Donor", "Recipient")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        fullNameEditText = findViewById(R.id.fullNameEditText)
        emailEditText = findViewById(R.id.emailEditText)
        phoneEditText = findViewById(R.id.phoneEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText)
        roleSpinner = findViewById(R.id.roleSpinner)
        registerButton = findViewById(R.id.registerButton)

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, roles)
        roleSpinner.adapter = adapter

        registerButton.setOnClickListener {
            val fullName = fullNameEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()
            val phone = phoneEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()
            val confirmPassword = confirmPasswordEditText.text.toString().trim()
            val role = roleSpinner.selectedItem.toString().trim()

            if(role=="Donor"){

            if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = SignUpRequest(fullName, email, phone, password)

            RetrofitClient.instance.createUser(request)
                .enqueue(object : Callback<DefaultResponse> {
                    override fun onResponse(
                        call: Call<DefaultResponse>,
                        response: Response<DefaultResponse>
                    ) {
                        if (response.isSuccessful && response.body() != null) {
                            Toast.makeText(applicationContext, response.body()!!.message, Toast.LENGTH_LONG).show()

                            if(response.body()!!.message=="User registered successfully"){
                                val intent = Intent(this@MainActivity, loginactivity::class.java)
                                startActivity(intent)
                            }
                        } else {
                            Log.e("API_RESPONSE", "Code: ${response.code()}")
                            Log.e("API_RESPONSE", "Error body: ${response.errorBody()?.string()}")
                            Toast.makeText(applicationContext, "Failed to register. Try again.", Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                        t.printStackTrace()
                        Toast.makeText(applicationContext, "Error: ${t.message}", Toast.LENGTH_LONG).show()
                    }
                })
        }

            else{
                if (password != confirmPassword) {
                    Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val request = SignUpRequest(fullName, email, phone, password)

                RetrofitClient.instance.createUser1(request)
                    .enqueue(object : Callback<DefaultResponse> {
                        override fun onResponse(
                            call: Call<DefaultResponse>,
                            response: Response<DefaultResponse>
                        ) {
                            if (response.isSuccessful && response.body() != null) {
                                Toast.makeText(applicationContext, response.body()!!.message, Toast.LENGTH_LONG).show()

                                if(response.body()!!.message=="User registered successfully"){
                                    val intent = Intent(this@MainActivity, loginactivity::class.java)
                                    startActivity(intent)
                                }
                            } else {
                                Log.e("API_RESPONSE", "Code: ${response.code()}")
                                Log.e("API_RESPONSE", "Error body: ${response.errorBody()?.string()}")
                                Toast.makeText(applicationContext, "Failed to register. Try again.", Toast.LENGTH_LONG).show()
                            }
                        }

                        override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                            t.printStackTrace()
                            Toast.makeText(applicationContext, "Error: ${t.message}", Toast.LENGTH_LONG).show()
                        }
                    })


            }
    }}
}
