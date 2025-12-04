package com.example.medi_connect
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class hospitaldashactivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.hospitaldash)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main5)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        val profileIcon: ImageView = findViewById(R.id.profileIcon)
        profileIcon.setOnClickListener {
            val recipientId = intent.getLongExtra("LOGINREC_ID", -1L)
            val emailOrPhone = intent.getStringExtra("EMAIL_OR_PHONE")
            val intent = Intent(this, hospitalprofactivity::class.java)
            intent.putExtra("EMAIL_OR_PHONE", emailOrPhone)
            intent.putExtra("LOGINREC_ID",recipientId)
            startActivity(intent)
        }

        val reqbtn=findViewById<Button>(R.id.postRequestButton)
        reqbtn.setOnClickListener{
            val recipientId = intent.getLongExtra("LOGINREC_ID", -1L)
            val intent = Intent(this, hospitalrequestactivity::class.java)
            intent.putExtra("LOGINREC_ID",recipientId)
            startActivity(intent)
        }
    }
}