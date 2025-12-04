package com.example.medi_connect

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.medi_connect.API.RetrofitClient
import com.example.medi_connect.models.DefaultResponse
import com.example.medi_connect.models.RecipientResponse
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class hospitalprofactivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val LOCATION_PERMISSION_REQUEST = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.hopro)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main6)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val stateSpinner = findViewById<Spinner>(R.id.stateSpinner)
        val states = arrayOf("Select State", "Tamil Nadu", "Kerala", "Karnataka", "Maharashtra", "Delhi")
        stateSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, states)

        val orgNameEditText = findViewById<EditText>(R.id.orgNameEditText)
        val adminNameEditText = findViewById<EditText>(R.id.adminNameEditText)
        val emailEditText = findViewById<EditText>(R.id.emailEditText)
        val contactNumberEditText = findViewById<EditText>(R.id.contactNumberEditText)
        val addressEditText = findViewById<EditText>(R.id.addressEditText)
        val cityEditText = findViewById<EditText>(R.id.cityEditText)
        val saveChangesButton = findViewById<Button>(R.id.saveChangesButton)


        // Get email or phone from intent
        val emailOrPhone = intent.getStringExtra("EMAIL_OR_PHONE") ?: ""

        // Fetch profile data
        getProfileData(emailOrPhone)


        saveChangesButton.setOnClickListener {
            val orgName = orgNameEditText.text.toString().trim()
            val adminName = adminNameEditText.text.toString().trim()

            val contactNumber = contactNumberEditText.text.toString().trim()
            val address = addressEditText.text.toString().trim()
            val city = cityEditText.text.toString().trim()
            val state = stateSpinner.selectedItem.toString().trim()
            val emailOrPhone = intent.getStringExtra("EMAIL_OR_PHONE") ?:""
            val email =emailOrPhone;

            getCurrentLocation { lat, lon ->
                if (lat != null && lon != null) {
                    val latFloat: Float = lat.toFloat()
                    val lonFloat: Float = lon.toFloat()

                    Log.d("Location", "Latitude: $latFloat, Longitude: $lonFloat")
                    RetrofitClient.instance.hospitalprofile(
                        orgName,adminName,email,address,city,state,latFloat,lonFloat
                    ).enqueue(object : Callback<DefaultResponse> {
                        override fun onResponse(
                            call: Call<DefaultResponse>,
                            response: Response<DefaultResponse>
                        ) {
                            if (response.isSuccessful && response.body() != null) {
                                Toast.makeText(applicationContext, response.body()!!.message, Toast.LENGTH_LONG).show()
                                if (response.body()!!.message == "Profile updated successfully") {
                                    val recipientId = intent.getLongExtra("LOGINREC_ID", -1L)

                                    val intent = Intent(this@hospitalprofactivity, hospitaldashactivity::class.java)
                                    intent.putExtra("LOGINREC_ID",recipientId)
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



                } else {
                    Toast.makeText(this, "Make sure your location is turn on.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun getProfileData(email: String) {
        RetrofitClient.instance.getHospital(email).enqueue(object : Callback<RecipientResponse> {
            override fun onResponse(call: Call<RecipientResponse>, response: Response<RecipientResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val recipient = response.body()!!

                    // Set fields from recipient data
                    findViewById<EditText>(R.id.orgNameEditText).setText(recipient.organization_name)
                    findViewById<EditText>(R.id.adminNameEditText).setText(recipient.full_name)
                    findViewById<EditText>(R.id.emailEditText).setText(recipient.email)
                    findViewById<EditText>(R.id.contactNumberEditText).setText(recipient.phone_number ?: "")
                    findViewById<EditText>(R.id.addressEditText).setText(recipient.address ?: "")
                    findViewById<EditText>(R.id.cityEditText).setText(recipient.city ?: "")

                    val stateSpinner = findViewById<Spinner>(R.id.stateSpinner)
                    recipient.state?.let {
                        stateSpinner.setSelection(getSpinnerIndex(stateSpinner, it))
                    }

                } else {
                    Toast.makeText(this@hospitalprofactivity, "Failed to load profile", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<RecipientResponse>, t: Throwable) {
                Toast.makeText(this@hospitalprofactivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // Utility function to match string in spinner
    private fun getSpinnerIndex(spinner: Spinner, value: String): Int {
        for (i in 0 until spinner.count) {
            if (spinner.getItemAtPosition(i).toString().equals(value, ignoreCase = true)) {
                return i
            }
        }
        return 0
    }


    private fun getCurrentLocation(callback: (Double?, Double?) -> Unit) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST
            )
            callback(null, null)
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    callback(location.latitude, location.longitude)
                } else {
                    callback(null, null)
                }
            }
            .addOnFailureListener {
                callback(null, null)
            }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                Toast.makeText(this, "Permission granted. Tap save again.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Location permission denied.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
