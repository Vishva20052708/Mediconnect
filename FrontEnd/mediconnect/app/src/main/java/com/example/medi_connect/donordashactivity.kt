package com.example.medi_connect
import android.content.Intent
import android.os.Bundle
import android.os.Handler.Callback
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.medi_connect.API.RequestApi
import com.example.medi_connect.models.ItemRequest
import retrofit2.Call
import retrofit2.Response

class donordashactivity : AppCompatActivity() {
    private lateinit var requestsRecyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.donordash)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main2)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize RecyclerView
        requestsRecyclerView = findViewById(R.id.requestsRecyclerView)

        // Get donor ID from intent
        val donorIdString = intent.getStringExtra("LOGINREC_ID")
        val donorId = donorIdString?.toLongOrNull() ?: -1L
        Toast.makeText(this@donordashactivity, ""+donorIdString, Toast.LENGTH_SHORT).show()


        // Load requests based on donor ID
        if (donorId != -1L) {
            RequestApi().showRequest(donorId).enqueue(object : retrofit2.Callback<List<ItemRequest>> {
                override fun onResponse(
                    call: Call<List<ItemRequest>>,
                    response: Response<List<ItemRequest>>
                ) {
                    val requestList = response.body()
                    requestList?.let {
                        showRequest(it)
                    }
                }

                override fun onFailure(call: Call<List<ItemRequest>>, t: Throwable) {
                    Toast.makeText(applicationContext, "Error: ${t.message}", Toast.LENGTH_LONG).show()
                }

            })
        } else {
            Toast.makeText(this, "Invalid donor ID", Toast.LENGTH_SHORT).show()
        }

        // Navigate to profile activity
        val profileIcon: ImageView = findViewById(R.id.profileIcon)
        profileIcon.setOnClickListener {
            val emailOrPhone = intent.getStringExtra("EMAIL_OR_PHONE")
            val intent = Intent(this, donorprofactivity::class.java)
            intent.putExtra("EMAIL_OR_PHONE", emailOrPhone)
            startActivity(intent)
        }

        // Navigate to donation history
        val historyButton = findViewById<Button>(R.id.historyButton)
        historyButton.setOnClickListener {
            val intent = Intent(this, donorhistory::class.java)
            startActivity(intent)
        }
    }

    private fun showRequest(itemList: List<ItemRequest>) {
        requestsRecyclerView.layoutManager = LinearLayoutManager(this)
        requestsRecyclerView.adapter = RequestAdapter(itemList)
    }

}