package com.junkcleanerplus.antivirusplus.presention.menu

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Window
import android.widget.Button
import android.widget.RatingBar
import android.widget.Toast
import com.junkcleanerplus.antivirusplus.R

class RatingDialog(context: Context) : Dialog(context) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_rating)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val btnSubmitRating = findViewById<Button>(R.id.btnSubmitRating)
        val ratingBar = findViewById<RatingBar>(R.id.ratingBar)

        btnSubmitRating.setOnClickListener {
            val rating = ratingBar.rating
            if (rating == 0f) {
                Toast.makeText(context, "Please select stars to rate", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Redirect to PlayStore
            val appPackageName = context.packageName
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$appPackageName")))
            } catch (e: ActivityNotFoundException) {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$appPackageName")))
            }

            dismiss()
        }
    }
}
