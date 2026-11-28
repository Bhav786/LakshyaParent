package com.example.childmdm

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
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
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 50, 40, 50)
        }
        scroll.addView(mainLayout)
        setContentView(scroll)

        val title = TextView(this).apply {
            text = "Lakshya Parent Control"
            textSize = 22f
            setTextColor(Color.parseColor("#4FC3F7"))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 30)
        }
        mainLayout.addView(title)

        // --- LOGIN BOX ---
        val loginLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val emailInput = EditText(this).apply {
            setText("bhaveshpakhar786@gmail.com")
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#2C2C2C"))
            setPadding(30, 30, 30, 30)
        }
        val passInput = EditText(this).apply {
            hint = "तुमचा Firebase Password टाका"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setBackgroundColor(Color.parseColor("#2C2C2C"))
            setPadding(30, 30, 30, 30)
        }
        val btnLogin = Button(this).apply {
            text = "Login करा"
            setBackgroundColor(Color.parseColor("#2196F3"))
            setTextColor(Color.WHITE)
        }
        val btnForgot = Button(this).apply {
            text = "Forgot Password? (पासवर्ड विसरलात?)"
            setBackgroundColor(Color.TRANSPARENT)
            setTextColor(Color.parseColor("#4FC3F7"))
        }

        loginLayout.addView(emailInput)
        loginLayout.addView(passInput)
        loginLayout.addView(btnLogin)
        loginLayout.addView(btnForgot)
        mainLayout.addView(loginLayout)

        // --- DASHBOARD BOX ---
        val dashLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }
        mainLayout.addView(dashLayout)

        val statusText = TextView(this).apply {
            text = "माहिती लोड होत आहे..."
            textSize = 15f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(30, 30, 30, 30)
        }
        dashLayout.addView(statusText)

        var currentLat = 0.0
        var currentLng = 0.0

        val btnMap = Button(this).apply {
            text = "📍 Google Maps वर लोकेशन पहा"
            setBackgroundColor(Color.parseColor("#2196F3"))
            setTextColor(Color.WHITE)
        }
        btnMap.setOnClickListener {
            if (currentLat != 0.0) {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://google.com")))
            } else {
                Toast.makeText(this, "लोकेशन अजून आलेले नाही", Toast.LENGTH_SHORT).show()
            }
        }
        dashLayout.addView(btnMap)

        val btnLock = Button(this).apply {
            text = "🔒 LOCK PHONE NOW (फोन लॉक करा)"
            setBackgroundColor(Color.parseColor("#E53935"))
            setTextColor(Color.WHITE)
        }
        btnLock.setOnClickListener {
            dbRef.child("lock_screen").setValue(true)
            Toast.makeText(this, "🔒 फोन लॉक कमांड पाठवली!", Toast.LENGTH_SHORT).show()
        }
        dashLayout.addView(btnLock)

        val btnRing = Button(this).apply {
            text = "🔔 RING LOUDLY (सायरन वाजवा)"
            setBackgroundColor(Color.parseColor("#FB8C00"))
            setTextColor(Color.WHITE)
        }
        btnRing.setOnClickListener {
            dbRef.child("ring_phone").setValue(true)
            Toast.makeText(this, "🔔 सायरन कमांड पाठवली!", Toast.LENGTH_SHORT).show()
        }
        dashLayout.addView(btnRing)

        val appsText = TextView(this).apply {
            text = "\n📊 App Usage व इन्स्टॉल अ‍ॅप्स लोड होत आहेत..."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(10, 30, 10, 20)
        }
        dashLayout.addView(appsText)

        val btnLogout = Button(this).apply {
            text = "Logout"
            setBackgroundColor(Color.parseColor("#333333"))
            setTextColor(Color.LTGRAY)
        }
        btnLogout.setOnClickListener {
            auth.signOut()
            dashLayout.visibility = View.GONE
            loginLayout.visibility = View.VISIBLE
        }
        dashLayout.addView(btnLogout)

        val showDashboard = {
            loginLayout.visibility = View.GONE
            dashLayout.visibility = View.VISIBLE

            dbRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snap: DataSnapshot) {
                    val lastSeen = snap.child("last_seen").getValue(String::class.java) ?: "--"
                    val battery = snap.child("battery").getValue(Int::class.java) ?: 0
                    val charging = snap.child("charging").getValue(Boolean::class.java) ?: false
                    val network = snap.child("network").getValue(String::class.java) ?: "--"
                    val sound = snap.child("sound_mode").getValue(String::class.java) ?: "--"
                    val isLocked = snap.child("lock_screen").getValue(Boolean::class.java) ?: false

                    currentLat = snap.child("location/lat").getValue(Double::class.java) ?: 0.0
                    currentLng = snap.child("location/lng").getValue(Double::class.java) ?: 0.0

                    statusText.text = """
                        🕒 शेवटचे ऑनलाईन: $lastSeen
                        🔒 स्क्रीन लॉक कमांड: ${if (isLocked) "पाठवली आहे ⏳" else "सज्ज (Ready) ✅"}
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

        if (auth.currentUser != null) {
            showDashboard()
        }

        btnLogin.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val pass = passInput.text.toString()
            if (pass.isEmpty()) {
                Toast.makeText(this, "कृपया पासवर्ड टाका", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            btnLogin.text = "Logging in..."
            auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener { showDashboard() }
                .addOnFailureListener {
                    btnLogin.text = "Login करा"
                    Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }

        // Forgot Password बटण
        btnForgot.setOnClickListener {
            val email = emailInput.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "कृपया वरच्या बॉक्समध्ये Email टाका", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener {
                    Toast.makeText(this, "✅ पासवर्ड बदलण्याची लिंक तुमच्या Email वर पाठवली आहे!", Toast.LENGTH_LONG).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}
