package com.example.dormfix

import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import java.io.File

class ReportIssueActivity : AppCompatActivity() {
    private var photoUri: Uri? = null
    private var cameraUri: Uri? = null

    private val gallery = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) show(uri)
    }
    private val camera = registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) cameraUri?.let { show(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report_issue)
        cameraUri = savedInstanceState?.getString("camera")?.let { Uri.parse(it) }
        savedInstanceState?.getString("photo")?.let { show(Uri.parse(it)) }

        findViewById<Button>(R.id.btnGallery).setOnClickListener { gallery.launch("image/*") }
        findViewById<Button>(R.id.btnCamera).setOnClickListener {
            val file = File(cacheDir, "issue_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            cameraUri = uri
            camera.launch(uri)
        }
        findViewById<Button>(R.id.btnSubmit).setOnClickListener { submit() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("camera", cameraUri?.toString())
        outState.putString("photo", photoUri?.toString())
    }

    private fun show(uri: Uri) {
        photoUri = uri
        findViewById<ImageView>(R.id.ivPhoto).setImageURI(uri)
    }

    private fun submit() {
        Toast.makeText(this, "Saving comes on Day 3", Toast.LENGTH_SHORT).show()
    }
}