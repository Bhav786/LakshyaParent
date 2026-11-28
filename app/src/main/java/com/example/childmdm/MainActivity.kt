package com.example.childmdm

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()
        dbRef = FirebaseDatabase.getInstance().getReference("child_device")

        val scroll = ScrollView(this).apply { setBackgroundColor(Color.parseColor("#121212")) }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 50, 40, 50)
        }
        scroll.addView(layout)
        setContentView(scroll)

        val title = TextView(this).apply {
            text = "Lakshya Parent Control"
            textSize = 22f
            setTextColor(Color.parseColor("#4FC3F7"))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 30)
        }
        layout.addView(title)

        val statusText = TextView(this).apply {
            text = "डेटा जोडला जात आहे..."
            textSize = 15f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(30, 30, 30, 30)
        }
        layout.addView(statusText)

        var currentLat = 0.0
        var currentLng = 0.0

        val btnMap = Button(this).apply {
            text = "📍 Google Maps वर लोकेशन पहा"
            setBackgroundColor(Color.parseColor("#2196F3"))
            setTextColor(Color.WHITE)
        }
        btnMap.setOnClickListener {
            if (currentLat != 0.0) {
                val uri = Uri.parse("https://google.com")
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            } else {
                Toast.makeText(this, "लोकेशन अजून आलेले नाही", Toast.LENGTH_SHORT).show()
            }
        }
        layout.addView(btnMap)

        val btnLock = Button(this).apply {
            text = "🔒 LOCK PHONE NOW (फोन लॉक करा)"
            setBackgroundColor(Color.parseColor("#E53935"))
            setTextColor(Color.WHITE)
        }
        btnLock.setOnClickListener {
            dbRef.child("lock_screen").setValue(true)
            Toast.makeText(this, "फोन लॉक कमांड पाठवली!", Toast.LENGTH_SHORT).show()
        }
        layout.addView(btnLock)

        val btnRing = Button(this).apply {
            text = "🔔 RING LOUDLY (सायरन वाजवा)"
            setBackgroundColor(Color.parseColor("#FB8C00"))
            setTextColor(Color.WHITE)
        }
        btnRing.setOnClickListener {
            dbRef.child("ring_phone").setValue(true)
            Toast.makeText(this, "सायरन कमांड पाठवली!", Toast.LENGTH_SHORT).show()
        }
        layout.addView(btnRing)

        val appsText = TextView(this).apply {
            text = "\n📊 App Usage व इन्स्टॉल अ‍ॅप्स लोड होत आहेत..."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(10, 30, 10, 20)
        }
        layout.addView(appsText)

        // ऑटो-लॉगिन करून डेटा ऐकणे
        val startListener = {
            dbRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snap: DataSnapshot) {
                    val lastSeen = snap.child("last_seen").getValue(String::class.java) ?: "--"
                    val battery = snap.child("battery").getValue(Int::class.java) ?: 0
                    val charging = snap.child("charging").getValue(Boolean::class.java) ?: false
                    val network = snap.child("network").getValue(String::class.java) ?: "--"
                    val sound = snap.child("sound_mode").getValue(String::class.java) ?: "--"

                    currentLat = snap.child("location/lat").getValue(Double::class.java) ?: 0.0
                    currentLng = snap.child("location/lng").getValue(Double::class.java) ?: 0.0

                    statusText.text = """
                        🕒 शेवटचे ऑनलाईन: $lastSeen
                        🔋 बॅटरी: $battery% ${if (charging) "(चार्जिंग चालू ⚡)" else ""}
                        🌐 इंटरनेट: $network
                        🔊 साउंड मोड: $sound
                        📍 लोकेशन: ${if (currentLat != 0.0) "उपलब्ध आहे ✅" else "प्रतीक्षा..."}
                    """.trimIndent()

                    val sb = StringBuilder("\n📊 आज सर्वाधिक वापरलेले अ‍ॅप्स:\n")
                    for (child in snap.child("app_usage").children) {
                        sb.append("• ${child.key?.replace("_", ".")}: ${child.value}\n")
                    }
                    sb.append("\n📱 इन्स्टॉल केलेले अ‍ॅप्स:\n")
                    for (child in snap.child("installed_apps").children) {
                        sb.append("• ${child.value}\n")
                    }
                    appsText.text = sb.toString()
                }

                override fun onCancelled(error: DatabaseError) {
                    statusText.text = "Database Error: ${error.message}"
                }
            })
        }

        // Anonymous किंवा तुमचा Email/Password वापरून लॉगिन
        if (auth.currentUser != null) {
            startListener()
        } else {
            // टीप: इथे तुमचा Firebase पासवर्ड टाका
            auth.signInWithEmailAndPassword("bhaveshpakhar786@gmail.com", "तुमचा_FIREBASE_पासवर्ड_टाका")
                .addOnSuccessListener { startListener() }
                .addOnFailureListener {
                    statusText.text = "Login Error: ${it.message}"
                }
        }
    }
}
