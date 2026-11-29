package com.example.childmdm

import android.content.*
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private var activeListener: ValueEventListener? = null
    private var activeRef: DatabaseReference? = null

    private fun card(c: String, r: Float = 24f) = GradientDrawable().apply {
        setColor(Color.parseColor(c))
        cornerRadius = r
    }

    private fun btn(t: String, c: String, f: () -> Unit) = Button(this).apply {
        text = t
        background = card(c, 18f)
        setTextColor(Color.WHITE)
        setTypeface(null, Typeface.BOLD)
        setPadding(20, 26, 20, 26)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 10, 0, 10) }
        setOnClickListener { f() }
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val auth = FirebaseAuth.getInstance()
        val rootDb = FirebaseDatabase.getInstance().reference
        val prefs = getSharedPreferences("LP_PRO", 0)

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(36, 44, 36, 50) }
        setContentView(ScrollView(this).apply { setBackgroundColor(Color.parseColor("#0D1117")); addView(root) })

        root.addView(TextView(this).apply {
            text = "LAKSHYA MULTI-DEVICE PRO"
            textSize = 20f
            setTextColor(Color.parseColor("#58A6FF"))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        })

        val loginBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = card("#161B22"); setPadding(30, 30, 30, 30) }
        val em = EditText(this).apply { setText("bhaveshpakhar786@gmail.com"); setTextColor(Color.WHITE) }
        val pw = EditText(this).apply { hint = "Password"; setHintTextColor(Color.GRAY); setTextColor(Color.WHITE); inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD }

        val dash = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }

        // Auto-Generated Device Tabs Bar
        val tabScroll = HorizontalScrollView(this).apply { setPadding(0, 8, 0, 16) }
        val tabBar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        tabScroll.addView(tabBar)
        dash.addView(tabScroll)

        val selectedTitle = TextView(this).apply {
            text = "Selecting Device..."
            textSize = 16f
            setTextColor(Color.parseColor("#79C0FF"))
            setTypeface(null, Typeface.BOLD)
            setPadding(8, 8, 8, 12)
        }
        dash.addView(selectedTitle)

        val alertTv = TextView(this).apply { setTextColor(Color.WHITE); setTypeface(null, Typeface.BOLD); gravity = Gravity.CENTER; background = card("#DA3633", 18f); setPadding(20, 20, 20, 20); visibility = View.GONE }
        val statTv = TextView(this).apply { text = "Loading..."; textSize = 15f; setTextColor(Color.WHITE); background = card("#161B22"); setPadding(28, 28, 28, 28) }
        var lat = 0.0
        var lng = 0.0
        var currentDevPath = "child_device"

        val msgEt = EditText(this).apply { hint = "Type alert message..."; setHintTextColor(Color.GRAY); setTextColor(Color.WHITE) }
        val histBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = card("#161B22"); setPadding(24, 24, 24, 24) }
        val appsTv = TextView(this).apply { setTextColor(Color.LTGRAY); textSize = 13f; background = card("#161B22"); setPadding(24, 24, 24, 24) }

                val openMap = { mLat: Double, mLng: Double ->
            val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$mLat,$mLng(Child)"))
            mapIntent.setPackage("com.google.android.apps.maps")
            startActivity(mapIntent)
                }
                
            val geoUri = Uri.parse("geo:$mLat,$mLng?q=$mLat,$mLng")
            val intent = Intent(Intent.ACTION_VIEW, geoUri)
            if (intent.resolveActivity(packageManager) != null) startActivity(intent)
            else startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://google.com")))
        }

        dash.addView(alertTv)
        dash.addView(statTv)
        dash.addView(btn("OPEN LIVE GOOGLE MAPS", "#1F6FEB") { if (lat != 0.0) openMap(lat, lng) else Toast.makeText(this, "Waiting for GPS", Toast.LENGTH_SHORT).show() })
        dash.addView(btn("SET SAFE ZONE FOR THIS PHONE", "#238636") {
            if (lat != 0.0) {
                prefs.edit().putFloat("${currentDevPath}_lat", lat.toFloat()).putFloat("${currentDevPath}_lng", lng.toFloat()).apply()
                Toast.makeText(this, "Safe Zone Saved!", Toast.LENGTH_SHORT).show()
            }
        })
        dash.addView(btn("LOCK THIS PHONE NOW", "#DA3633") { rootDb.child(currentDevPath).child("lock_screen").setValue(true); Toast.makeText(this, "Lock Sent!", Toast.LENGTH_SHORT).show() })
        dash.addView(btn("CANCEL / RESET LOCK", "#2EA043") { rootDb.child(currentDevPath).child("lock_screen").setValue(false); Toast.makeText(this, "Lock Reset!", Toast.LENGTH_SHORT).show() })
        dash.addView(btn("RING LOUD SIREN", "#D29922") { rootDb.child(currentDevPath).child("ring_phone").setValue(true); Toast.makeText(this, "Ringing!", Toast.LENGTH_SHORT).show() })
        dash.addView(msgEt)
        dash.addView(btn("SEND POPUP MESSAGE", "#8957E5") {
            val t = msgEt.text.toString().trim()
            if (t.isNotEmpty()) { rootDb.child(currentDevPath).child("parent_message").setValue(t); msgEt.setText(""); Toast.makeText(this, "Sent!", Toast.LENGTH_SHORT).show() }
        })
        dash.addView(btn("QUICK ALERT: CALL ME NOW", "#30363D") {
            rootDb.child(currentDevPath).child("parent_message").setValue("Urgent: Please call home immediately!")
            Toast.makeText(this, "Call Alert Sent!", Toast.LENGTH_SHORT).show()
        })
        dash.addView(TextView(this).apply { text = "\nLOCATION TIMELINE (TAP TO OPEN MAP)"; setTextColor(Color.parseColor("#58A6FF")); setTypeface(null, Typeface.BOLD) })
        dash.addView(histBox)
        dash.addView(TextView(this).apply { text = "\nINSTALLED APPS"; setTextColor(Color.parseColor("#58A6FF")); setTypeface(null, Typeface.BOLD) })
        dash.addView(appsTv)
        dash.addView(btn("LOGOUT", "#21262D") { auth.signOut(); dash.visibility = View.GONE; loginBox.visibility = View.VISIBLE })

        val selectDevice = { path: String, label: String ->
            currentDevPath = path
            selectedTitle.text = "Active Phone: $label"
            activeListener?.let { activeRef?.removeEventListener(it) }
            activeRef = rootDb.child(path)
            activeListener = object : ValueEventListener {
                override fun onDataChange(s: DataSnapshot) {
                    val bat = s.child("battery").getValue(Int::class.java) ?: 0
                    lat = s.child("location/lat").getValue(Double::class.java) ?: 0.0
                    lng = s.child("location/lng").getValue(Double::class.java) ?: 0.0

                    val alerts = mutableListOf<String>()
                    if (bat in 1..15) alerts.add("LOW BATTERY ($bat%)")
                    val slat = prefs.getFloat("${path}_lat", 0f).toDouble()
                    val slng = prefs.getFloat("${path}_lng", 0f).toDouble()
                    if (slat != 0.0 && lat != 0.0) {
                        val r = FloatArray(1)
                        Location.distanceBetween(slat, slng, lat, lng, r)
                        if (r.first() > 500f) alerts.add("OUTSIDE SAFE ZONE (${r.first().toInt()}m away!)")
                    }
                    alertTv.visibility = if (alerts.isNotEmpty()) { alertTv.text = alerts.joinToString("\n"); View.VISIBLE } else View.GONE

                    statTv.text = "Last Online: ${s.child("last_seen").value ?: "--"}\nBattery: $bat% ${if (s.child("charging").value == true) "(Charging)" else ""}\nNetwork: ${s.child("network").value ?: "--"}\nSound: ${s.child("sound_mode").value ?: "--"}\nLock: ${if (s.child("lock_screen").value == true) "Pending" else "Ready"}\nGPS: ${if (lat != 0.0) "Active" else "Waiting"}"

                    histBox.removeAllViews()
                    s.child("location_history").children.forEach { c ->
                        val hLat = c.child("lat").getValue(Double::class.java) ?: 0.0
                        val hLng = c.child("lng").getValue(Double::class.java) ?: 0.0
                        histBox.addView(TextView(this@MainActivity).apply {
                            text = "Time ${c.key} -> Tap to View Map"
                            setTextColor(Color.parseColor("#58A6FF"))
                            setPadding(6, 12, 6, 12)
                            setOnClickListener { openMap(hLat, hLng) }
                        })
                    }
                    appsTv.text = s.child("installed_apps").children.mapNotNull { it.value?.toString() }.joinToString(" | ")
                }
                override fun onCancelled(e: DatabaseError) {}
            }
            activeRef?.addValueEventListener(activeListener!!)
        }

        val startDash = {
            loginBox.visibility = View.GONE
            dash.visibility = View.VISIBLE
            rootDb.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(rootSnap: DataSnapshot) {
                    val devList = mutableListOf<Pair<String, String>>()
                    if (rootSnap.child("child_device").exists()) {
                        devList.add("child_device" to "Primary Phone")
                    }
                    rootSnap.child("devices").children.forEach { d ->
                        val name = d.child("device_name").getValue(String::class.java) ?: d.key ?: "Device"
                        
                        devList.add("devices/${d.key}" to name)
                    }
                    tabBar.removeAllViews()
                    devList.forEach { (path, label) ->
                        val tabBtn = Button(this@MainActivity).apply {
                            text = label
                            background = card(if (path == currentDevPath) "#1F6FEB" else "#21262D", 16f)
                            setTextColor(Color.WHITE)
                            setPadding(28, 16, 28, 16)
                            layoutParams = LinearLayout.LayoutParams(-2, -2).apply { setMargins(0, 0, 14, 0) }
                            setOnClickListener { selectDevice(path, label) }
                        }
                        tabBar.addView(tabBtn)
                    }
                    if (devList.isNotEmpty() && (activeListener == null || devList.none { it.first == currentDevPath })) {
                        selectDevice(devList.first().first, devList.first().second)
                    }
                }
                override fun onCancelled(e: DatabaseError) {}
            })
        }

        if (auth.currentUser != null) startDash()

        loginBox.addView(em)
        loginBox.addView(pw)
        loginBox.addView(btn("LOGIN", "#1F6FEB") {
            auth.signInWithEmailAndPassword(em.text.toString().trim(), pw.text.toString())
                .addOnSuccessListener { startDash() }
                .addOnFailureListener { Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_LONG).show() }
        })
        loginBox.addView(btn("Forgot Password?", "#21262D") {
            auth.sendPasswordResetEmail(em.text.toString().trim())
                .addOnSuccessListener { Toast.makeText(this, "Reset email sent!", Toast.LENGTH_LONG).show() }
        })

        root.addView(loginBox)
        root.addView(dash)
    }
}
