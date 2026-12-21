package com.example.autoaccept

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.*

class MainActivity : Activity() {

  private val bg = Color.parseColor("#0B0F17")
  private val cardColor = Color.parseColor("#151B26")
  private val grey = Color.parseColor("#9AA4B5")

  private lateinit var root: LinearLayout
  private lateinit var swOn: Switch
  private lateinit var cbBike: CheckBox
  private lateinit var cbAuto: CheckBox
  private lateinit var cbParcel: CheckBox
  private lateinit var cbCab: CheckBox
  private lateinit var etMinTrip: EditText
  private lateinit var etMaxTrip: EditText
  private lateinit var etMaxPickup: EditText
  private lateinit var etMinFare: EditText

  private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

  private fun label(t: String, size: Float, color: Int = Color.WHITE): TextView {
    val tv = TextView(this)
    tv.text = t
    tv.textSize = size
    tv.setTextColor(color)
    return tv
  }

  private fun card(heading: String): LinearLayout {
    val c = LinearLayout(this)
    c.orientation = LinearLayout.VERTICAL
    c.setPadding(dp(16), dp(16), dp(16), dp(16))
    val shape = GradientDrawable()
    shape.setColor(cardColor)
    shape.cornerRadius = dp(16).toFloat()
    c.background = shape
    val lp = LinearLayout.LayoutParams(
      LinearLayout.LayoutParams.MATCH_PARENT,
      LinearLayout.LayoutParams.WRAP_CONTENT
    )
    lp.bottomMargin = dp(12)
    c.layoutParams = lp
    c.addView(label(heading, 18f))
    root.addView(c)
    return c
  }

  private fun check(parent: LinearLayout, text: String): CheckBox {
    val cb = CheckBox(this)
    cb.text = text
    cb.textSize = 16f
    cb.setTextColor(Color.WHITE)
    parent.addView(cb)
    return cb
  }

  private fun field(parent: LinearLayout, text: String): EditText {
    val l = label(text, 14f, grey)
    l.setPadding(0, dp(10), 0, 0)
    parent.addView(l)
    val e = EditText(this)
    e.inputType = InputType.TYPE_CLASS_NUMBER
    e.setTextColor(Color.WHITE)
    parent.addView(e)
    return e
  }

  private fun fill(
    on: Boolean, bike: Boolean, auto: Boolean, parcel: Boolean, cab: Boolean,
    minTrip: Int, maxTrip: Int, maxPickup: Int, minFare: Int
  ) {
    swOn.isChecked = on
    cbBike.isChecked = bike
    cbAuto.isChecked = auto
    cbParcel.isChecked = parcel
    cbCab.isChecked = cab
    etMinTrip.setText(minTrip.toString())
    etMaxTrip.setText(maxTrip.toString())
    etMaxPickup.setText(maxPickup.toString())
    etMinFare.setText(minFare.toString())
  }

  private fun num(e: EditText, def: Int): Int = e.text.toString().toIntOrNull() ?: def

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val p = getSharedPreferences("rules", Context.MODE_PRIVATE)

    val scroll = ScrollView(this)
    scroll.setBackgroundColor(bg)
    root = LinearLayout(this)
    root.orientation = LinearLayout.VERTICAL
    root.setPadding(dp(16), dp(40), dp(16), dp(24))
    scroll.addView(root)

    root.addView(label("Rules", 30f))
    val sub = label("Nothing here takes effect until you save.", 14f, grey)
    sub.setPadding(0, 0, 0, dp(16))
    root.addView(sub)

    val c0 = card("Auto accept")
    swOn = Switch(this)
    swOn.text = "Turn on"
    swOn.setTextColor(Color.WHITE)
    c0.addView(swOn)

    val c1 = card("Ride types")
    cbBike = check(c1, "Bike")
    cbAuto = check(c1, "Auto")
    cbParcel = check(c1, "Parcel")
    cbCab = check(c1, "Cab")

    val c2 = card("Trip distance")
    etMinTrip = field(c2, "Minimum (km)")
    etMaxTrip = field(c2, "Maximum (km)")

    val c3 = card("Pickup distance")
    etMaxPickup = field(c3, "Maximum (km)")

    val c4 = card("Earnings")
    etMinFare = field(c4, "Minimum fare (Rs). 0 = no limit")

    fill(
      p.getBoolean("enabled", true),
      p.getBoolean("bike", true), p.getBoolean("auto", true),
      p.getBoolean("parcel", true), p.getBoolean("cab", true),
      p.getInt("minTrip", 0), p.getInt("maxTrip", 100),
      p.getInt("maxPickup", 3), p.getInt("minFare", 0)
    )

    val save = Button(this)
    save.text = "Save"
    save.setOnClickListener {
      p.edit()
        .putBoolean("enabled", swOn.isChecked)
        .putBoolean("bike", cbBike.isChecked)
        .putBoolean("auto", cbAuto.isChecked)
        .putBoolean("parcel", cbParcel.isChecked)
        .putBoolean("cab", cbCab.isChecked)
        .putInt("minTrip", num(etMinTrip, 0))
        .putInt("maxTrip", num(etMaxTrip, 100))
        .putInt("maxPickup", num(etMaxPickup, 3))
        .putInt("minFare", num(etMinFare, 0))
        .apply()
      Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
    }
    root.addView(save)

    val reset = Button(this)
    reset.text = "Restore defaults"
    reset.setOnClickListener {
      fill(true, true, true, true, true, 0, 100, 3, 0)
    }
    root.addView(reset)

    val access = Button(this)
    access.text = "Open Accessibility settings"
    access.setOnClickListener {
      startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }
    root.addView(access)

    setContentView(scroll)
  }
}
