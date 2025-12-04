package com.example.medi_connect

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.medi_connect.API.RetrofitClient
import com.example.medi_connect.models.DefaultResponse
import com.example.medi_connect.models.DonorResponse
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate
import java.util.*

class donorprofactivity : AppCompatActivity() {

    private lateinit var fullNameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var genderSpinner: Spinner
    private lateinit var bloodGroupSpinner: Spinner
    private lateinit var lastDonationEditText: EditText
    private lateinit var organWillingSwitch: Switch
    private lateinit var kidneyCheckbox: CheckBox
    private lateinit var liverCheckbox: CheckBox
    private lateinit var locationEditText: EditText
    private lateinit var gpsToggle: Switch
    private lateinit var saveProfileButton: Button
    private lateinit var organCheckboxGroup: LinearLayout
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val LOCATION_PERMISSION_REQUEST = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dopro)

        // Initialize views
        fullNameEditText = findViewById(R.id.fullNameEditText)
        emailEditText = findViewById(R.id.emailEditText)
        phoneEditText = findViewById(R.id.phoneEditText)
        genderSpinner = findViewById(R.id.genderSpinner)
        bloodGroupSpinner = findViewById(R.id.bloodGroupSpinner)
        lastDonationEditText = findViewById(R.id.lastDonationEditText)
        organWillingSwitch = findViewById(R.id.organWillingSwitch)
        kidneyCheckbox = findViewById(R.id.kidneyCheckbox)
        liverCheckbox = findViewById(R.id.liverCheckbox)
        locationEditText = findViewById(R.id.locationEditText)
        gpsToggle = findViewById(R.id.gpsToggle)
        saveProfileButton = findViewById(R.id.saveProfileButton)
        organCheckboxGroup = findViewById(R.id.organCheckboxGroup)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Set up gender spinner
        val genderList = listOf("Gender", "Male", "Female")
        genderSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, genderList)

        // Set up blood group spinner
        val bloodGroups = arrayOf("Blood Group", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
        bloodGroupSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, bloodGroups)

        // Handle organ willing switch
        organWillingSwitch.setOnCheckedChangeListener { _, isChecked ->
            organCheckboxGroup.visibility = if (isChecked) View.VISIBLE else View.GONE
        }

        // Date picker for last donation
        lastDonationEditText.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                lastDonationEditText.setText("%04d-%02d-%02d".format(y, m + 1, d))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        val emailOrPhone = intent.getStringExtra("EMAIL_OR_PHONE") ?: ""
        getProfileData(emailOrPhone)

        saveProfileButton.setOnClickListener {
            val shareGps = gpsToggle.isChecked
            if (shareGps) {
                getCurrentLocation { lat, lng ->
                    saveProfile(emailOrPhone, lat?.toFloat() ?: 0f, lng?.toFloat() ?: 0f)
                }
            } else {
                saveProfile(emailOrPhone, 0f, 0f)
            }
        }
    }

    private fun getProfileData(email: String) {
        RetrofitClient.instance.getDonor(email).enqueue(object : Callback<DonorResponse> {
            override fun onResponse(call: Call<DonorResponse>, response: Response<DonorResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val donor = response.body()!!
                    fullNameEditText.setText(donor.full_name)
                    emailEditText.setText(donor.email)
                    phoneEditText.setText(donor.phone_number ?: "")
                    genderSpinner.setSelection(getSpinnerIndex(genderSpinner, donor.gender))
                    bloodGroupSpinner.setSelection(getSpinnerIndex(bloodGroupSpinner, donor.blood_group))
                    lastDonationEditText.setText(donor.last_donation ?: "")
                    organWillingSwitch.isChecked = donor.willing_organ
                    kidneyCheckbox.isChecked = donor.donate_kidney
                    liverCheckbox.isChecked = donor.donate_liver
                    locationEditText.setText(donor.location ?: "")
                    gpsToggle.isChecked = donor.share_gps
                    organCheckboxGroup.visibility = if (donor.willing_organ) View.VISIBLE else View.GONE
                } else {
                    Toast.makeText(this@donorprofactivity, "Failed to load profile", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<DonorResponse>, t: Throwable) {
                Toast.makeText(this@donorprofactivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun saveProfile(email: String, lat: Float, lng: Float) {
        val fullName = fullNameEditText.text.toString().trim()
        val phone = phoneEditText.text.toString().trim()
        val gender = genderSpinner.selectedItem.toString()
        val bloodGroup = bloodGroupSpinner.selectedItem.toString()
        val lastDonationStr = lastDonationEditText.text.toString().trim()
        val willingOrgan = organWillingSwitch.isChecked
        val donateKidney = kidneyCheckbox.isChecked
        val donateLiver = liverCheckbox.isChecked
        val location = locationEditText.text.toString().trim()
        val shareGps = gpsToggle.isChecked

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val lastDonation = LocalDate.parse(lastDonationStr)

                RetrofitClient.instance.donorprofile(
                    fullName, gender, bloodGroup, email, lastDonation,
                    willingOrgan, donateKidney, donateLiver, location, shareGps, lat, lng
                ).enqueue(object : Callback<DefaultResponse> {
                    override fun onResponse(call: Call<DefaultResponse>, response: Response<DefaultResponse>) {
                        if (response.isSuccessful && response.body() != null) {
                            Toast.makeText(applicationContext, response.body()!!.message, Toast.LENGTH_LONG).show()
                            if (response.body()!!.message == "Profile updated successfully") {
                                getProfileData(email)
                            }
                        } else {
                            Log.e("API_ERROR", "Code: ${response.code()}, Error: ${response.errorBody()?.string()}")
                            Toast.makeText(applicationContext, "Failed to update profile.", Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<DefaultResponse>, t: Throwable) {
                        Toast.makeText(applicationContext, "Error: ${t.message}", Toast.LENGTH_LONG).show()
                    }
                })
            } catch (e: Exception) {
                Toast.makeText(this, "Invalid date format!", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Your Android version does not support LocalDate!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getSpinnerIndex(spinner: Spinner, value: String?): Int {
        for (i in 0 until spinner.count) {
            if (spinner.getItemAtPosition(i).toString().equals(value, ignoreCase = true)) {
                return i
            }
        }
        return 0
    }

    private fun getCurrentLocation(callback: (Double?, Double?) -> Unit) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Permission granted. Tap save again.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Location permission denied.", Toast.LENGTH_SHORT).show()
        }
    }
}
