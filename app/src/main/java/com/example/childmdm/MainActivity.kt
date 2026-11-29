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
            text = "Lakshya Parent Control (Final)"
            textSize = 21f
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
            text = "📍 Google Maps वर आत्ताचे लोकेशन पहा"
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

        val btnUnlock = Button(this).apply {
            text = "🔓 CANCEL LOCK (लॉक कमांड रद्द करा)"
            setBackgroundColor(Color.parseColor("#43A047"))
            setTextColor(Color.WHITE)
        }
        btnUnlock.setOnClickListener {
            dbRef.child("lock_screen").setValue(false)
            Toast.makeText(this, "🔓 लॉक कमांड रद्द केली!", Toast.LENGTH_SHORT).show()
        }
        dashLayout.addView(btnUnlock)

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

        // --- SEND MESSAGE TO CHILD SCREEN ---
        val msgLabel = TextView(this).apply {
            text = "\n📩 मुलाच्या स्क्रीनवर तात्काळ मेसेज पाठवा:"
            textSize = 15f
            setTextColor(Color.parseColor("#4FC3F7"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 20, 0, 10)
        }
        dashLayout.addView(msgLabel)

        val msgInput = EditText(this).apply {
            hint = "उदा. फोन उचल किंवा अभ्यासाला बस..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#2C2C2C"))
            setPadding(30, 30, 30, 30)
        }
        dashLayout.addView(msgInput)

        val btnSendMsg = Button(this).apply {
            text = "📤 मेसेज पाठवा (Send Alert)"
            setBackgroundColor(Color.parseColor("#8E24AA"))
            setTextColor(Color.WHITE)
        }
        btnSendMsg.setOnClickListener {
            val txt = msgInput.text.toString().trim()
            if (txt.isEmpty()) {
                Toast.makeText(this, "आधी मेसेज टाईप करा", Toast.LENGTH_SHORT).show()
            } else {
                dbRef.child("parent_message").setValue(txt)
                msgInput.setText("")
                Toast.makeText(this, "✅ मेसेज मुलाच्या फोनवर पाठवला आहे!", Toast.LENGTH_SHORT).show()
            }
        }
        dashLayout.addView(btnSendMsg)

        // --- LOCATION HISTORY & APPS ---
        val extraInfoText = TextView(this).apply {
            text = "\n📍 लोकेशन हिस्ट्री व अ‍ॅप्स लोड होत आहेत..."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(10, 30, 10, 20)
        }
        dashLayout.addView(extraInfoText)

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

                    val lowBatWarn = if (battery in 1..15) " ⚠️ (कमी बॅटरी!)" else ""

                    statusText.text = """
                        🕒 शेवटचे ऑनलाईन: $lastSeen
                        🔒 स्क्रीन लॉक: ${if (isLocked) "लॉक कमांड सक्रिय ⏳" else "सज्ज (Ready) ✅"}
                        🔋 बॅटरी: $battery% $lowBatWarn ${if (charging) "(चार्जिंग चालू ⚡)" else ""}
                        🌐 इंटरनेट: $network
                        🔊 साउंड मोड: $sound
                        📍 लोकेशन: ${if (currentLat != 0.0) "उपलब्ध आहे ✅" else "प्रतीक्षा..."}
                    """.trimIndent()

                    val sb = StringBuilder("\n🕒 आजची लोकेशन हिस्ट्री (वेळेनुसार):\n")
                    if (snap.child("location_history").exists()) {
                        for (child in snap.child("location_history").children) {
                            val hLat = child.child("lat").getValue(Double::class.java) ?: 0.0
                            val hLng = child.child("lng").getValue(Double::class.java) ?: 0.0
                            sb.append("• ${child.key} वाजता -> $hLat, $hLng\n")
                        }
                    } else {
                        sb.append("• अजून हिस्ट्री जमा झालेली नाही\n")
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
                
                    
