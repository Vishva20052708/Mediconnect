package com.example.medi_connect

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.medi_connect.API.RetrofitClient
import com.example.medi_connect.models.DefaultResponse
import com.example.medi_connect.models.RequestBlood
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar

class hospitalrequestactivity : AppCompatActivity() {
    private var organType: String = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.hosreq)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main7)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // UI References
        val dateEditText = findViewById<EditText>(R.id.dateEditText)
        val requestTypeSpinner = findViewById<Spinner>(R.id.requestTypeSpinner)
        val bloodGroupSpinner = findViewById<Spinner>(R.id.bloodGroupSpinner)
        val organTypeSpinner = findViewById<Spinner>(R.id.organTypeSpinner)
        val urgencySpinner = findViewById<Spinner>(R.id.urgencySpinner)
        val bloodQuantityEditText = findViewById<EditText>(R.id.bloodQuantityEditText) // <-- Add in XML

        // Date picker
        dateEditText.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = "%04d-%02d-%02d".format(selectedYear, selectedMonth + 1, selectedDay)
                dateEditText.setText(formattedDate)
            }, year, month, day)

            datePickerDialog.show()
        }

        // Spinner data
        val requestTypes = arrayOf("Select Type", "Blood", "Organ")
        val bloodGroups = arrayOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
        val organs = arrayOf("Kidney", "Lungs")
        val urgencyLevels = arrayOf("Level of urgency", "Low", "High")

        // Set adapters
        requestTypeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, requestTypes)
        bloodGroupSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, bloodGroups)
        organTypeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, organs)
        urgencySpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, urgencyLevels)


        var a: Int = 0

        // Spinner selection logic
        requestTypeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                when (requestTypes[position]) {
                    "Blood" -> {
                        a=1
                        bloodGroupSpinner.visibility = View.VISIBLE
                        bloodQuantityEditText.visibility = View.VISIBLE
                        organTypeSpinner.visibility = View.GONE


                    }
                    "Organ" -> {
                        a=0
                        organTypeSpinner.visibility = View.VISIBLE
                        bloodGroupSpinner.visibility = View.VISIBLE
                        bloodQuantityEditText.visibility = View.GONE
                    }
                    else -> {
                        bloodGroupSpinner.visibility = View.GONE
                        organTypeSpinner.visibility = View.GONE
                        bloodQuantityEditText.visibility = View.GONE
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}


        }


        val requestTypeSpinner1 = findViewById<Spinner>(R.id.requestTypeSpinner)
        val bloodGroupSpinner1 = findViewById<Spinner>(R.id.bloodGroupSpinner)
        val bloodQuantityEditText1 = findViewById<EditText>(R.id.bloodQuantityEditText)
        val organTypeSpinner1 = findViewById<Spinner>(R.id.organTypeSpinner)
        val dateEditText1 = findViewById<EditText>(R.id.dateEditText)
        val urgencySpinner1 = findViewById<Spinner>(R.id.urgencySpinner)
        val patientNameEditText = findViewById<EditText>(R.id.patientNameEditText)
        val notesEditText = findViewById<EditText>(R.id.notesEditText)
        val submitButton = findViewById<Button>(R.id.submitRequestButton)

        submitButton.setOnClickListener {
            val requestType = requestTypeSpinner1.selectedItem.toString().trim()
            val bloodGroup = bloodGroupSpinner1.selectedItem?.toString()?.trim() ?: ""
            val bloodQuantity = bloodQuantityEditText1.text.toString().trim().toIntOrNull() ?: 0

            val requiredDate = dateEditText1.text.toString().trim()
            val urgency = urgencySpinner1.selectedItem.toString().trim()
            val patientName = patientNameEditText.text.toString().trim()
            val notes = notesEditText.text.toString().trim()
            val hos_id = intent.getLongExtra("LOGINREC_ID", -1L)


            if(a==1){
                 organType=""
            }
            else{
                 organType = organTypeSpinner1.selectedItem?.toString()?.trim() ?: ""
            }


            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                try {
                    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                    val dateAsLocalDate = LocalDate.parse(requiredDate, formatter)

                    // TODO: Proceed with API call or further logic using `dateAsLocalDate`
                    // For example:
                    // sendHospitalRequest(hos_id, requestType, bloodGroup, bloodQuantity, organType, dateAsLocalDate, urgency, patientName, notes)



                  val request=RequestBlood(hos_id,requestType,organType,bloodGroup,bloodQuantity,urgency,requiredDate);


                    RetrofitClient.instance.postrequest(request)
                        .enqueue(object : Callback<DefaultResponse> {
                        override fun onResponse(
                            call: Call<DefaultResponse>,
                            response: Response<DefaultResponse>
                        ) {
                            if (response.isSuccessful && response.body() != null) {
                                Toast.makeText(applicationContext, response.body()!!.message, Toast.LENGTH_LONG).show()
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






















                } catch (e: Exception) {
                    // Show error if date parsing fails
                    Toast.makeText(this, "Invalid date format!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Your Android version does not support LocalDate!", Toast.LENGTH_SHORT).show()
            }
        }



    }
}
