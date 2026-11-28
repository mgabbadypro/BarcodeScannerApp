package com.example.barcodescanner

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.util.Linkify
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.barcodescanner.model.BarcodeResult
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.mlkit.vision.barcode.common.Barcode

class ResultActivity : AppCompatActivity() {

    private lateinit var tvFormat: TextView
    private lateinit var tvFormatBadge: TextView
    private lateinit var tvContent: TextView
    private lateinit var btnCopyContent: MaterialButton
    private lateinit var parsedDataContainer: LinearLayout
    private lateinit var rawBytesContainer: LinearLayout
    private lateinit var tvRawBytes: TextView
    private lateinit var cornerPointsContainer: LinearLayout
    private lateinit var tvCornerPoints: TextView
    private lateinit var btnShare: MaterialButton
    private lateinit var btnScanAgain: MaterialButton

    private var barcodeResult: BarcodeResult? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        initViews()
        getBarcodeResult()
        displayBarcodeData()
        setupClickListeners()
    }

    private fun initViews() {
        tvFormat = findViewById(R.id.tvFormat)
        tvFormatBadge = findViewById(R.id.tvFormatBadge)
        tvContent = findViewById(R.id.tvContent)
        btnCopyContent = findViewById(R.id.btnCopyContent)
        parsedDataContainer = findViewById(R.id.parsedDataContainer)
        rawBytesContainer = findViewById(R.id.rawBytesContainer)
        tvRawBytes = findViewById(R.id.tvRawBytes)
        cornerPointsContainer = findViewById(R.id.cornerPointsContainer)
        tvCornerPoints = findViewById(R.id.tvCornerPoints)
        btnShare = findViewById(R.id.btnShare)
        btnScanAgain = findViewById(R.id.btnScanAgain)
    }

    private fun getBarcodeResult() {
        barcodeResult = intent.getParcelableExtra("barcode_result")
    }

    private fun displayBarcodeData() {
        barcodeResult?.let { result ->
            // Format
            tvFormat.text = result.formatName
            tvFormatBadge.text = result.formatName

            // Raw content
            tvContent.text = if (result.rawValue.isNotEmpty()) result.rawValue else getString(R.string.no_data)

            // Make links clickable
            Linkify.addLinks(tvContent, Linkify.ALL)

            // Parsed data
            displayParsedData(result)

            // Raw bytes
            result.rawBytes?.let { bytes ->
                rawBytesContainer.visibility = View.VISIBLE
                tvRawBytes.text = bytesToHex(bytes)
            }

            // Corner points
            result.cornerPoints?.let { points ->
                cornerPointsContainer.visibility = View.VISIBLE
                tvCornerPoints.text = points.joinToString("\n") { "(x: ${it.x}, y: ${it.y})" }
            }
        }
    }

    private fun displayParsedData(result: BarcodeResult) {
        val parsedData = result.getParsedData()
        if (parsedData.isNotEmpty()) {
            parsedDataContainer.visibility = View.VISIBLE
            parsedDataContainer.removeAllViews()

            parsedData.forEach { (key, value) ->
                val cardView = createParsedDataCard(key, value)
                parsedDataContainer.addView(cardView)
            }
        }
    }

    private fun createParsedDataCard(key: String, value: String): MaterialCardView {
        val cardView = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 12) }
            setCardElevation(2f)
            radius = 12f
            strokeColor = ContextCompat.getColor(this@ResultActivity, R.color.divider)
            strokeWidth = 1
            setPadding(16, 16, 16, 16)
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val tvKey = TextView(this).apply {
            text = key
            textSize = 12f
            setTextColor(ContextCompat.getColor(this@ResultActivity, R.color.text_secondary))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }

        val tvValue = TextView(this).apply {
            text = value
            textSize = 14f
            setTextColor(ContextCompat.getColor(this@ResultActivity, R.color.text_primary))
            setPadding(0, 4, 0, 0)
            setTextIsSelectable(true)
            // Auto-link URLs, phones, emails
            Linkify.addLinks(this, Linkify.ALL)
        }

        // Add copy button for long values
        if (value.length > 30) {
            val btnCopy = MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = getString(R.string.copy)
                textSize = 11f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = 8 }
                setIconResource(R.drawable.ic_copy)
                iconGravity = MaterialButton.ICON_GRAVITY_START
                iconPadding = 4
                setOnClickListener {
                    copyToClipboard(value)
                    Toast.makeText(this@ResultActivity, getString(R.string.copied), Toast.LENGTH_SHORT).show()
                }
            }
            layout.addView(tvKey)
            layout.addView(tvValue)
            layout.addView(btnCopy)
        } else {
            layout.addView(tvKey)
            layout.addView(tvValue)
        }

        cardView.addView(layout)
        return cardView
    }

    private fun setupClickListeners() {
        btnCopyContent.setOnClickListener {
            barcodeResult?.rawValue?.let { copyToClipboard(it) }
        }

        btnShare.setOnClickListener {
            barcodeResult?.rawValue?.let { shareContent(it) }
        }

        btnScanAgain.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
            overridePendingTransition(R.anim.slide_in_down, R.anim.slide_out_down)
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Barcode Data", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, getString(R.string.copied), Toast.LENGTH_SHORT).show()
    }

    private fun shareContent(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.result_title))
        }
        startActivity(Intent.createChooser(intent, getString(R.string.share)))
    }

    private fun bytesToHex(bytes: ByteArray): String {
        return bytes.joinToString(" ") { "%02X".format(it) }
    }

    override fun onBackPressed() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
        overridePendingTransition(R.anim.slide_in_down, R.anim.slide_out_down)
    }
}
