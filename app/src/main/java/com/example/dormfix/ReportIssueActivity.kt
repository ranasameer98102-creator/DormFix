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
        val title = findViewById<EditText>(R.id.etTitle).text.toString().trim()
        val description = findViewById<EditText>(R.id.etDescription).text.toString().trim()
        val uri = photoUri
        if (title.isEmpty() || description.isEmpty() || uri == null) {
            Toast.makeText(this, R.string.fill_all, Toast.LENGTH_SHORT).show()
            return
        }
        val issue = Issue(
            title = title,
            description = description,
            block = findViewById<Spinner>(R.id.spBlock).selectedItem.toString(),
            category = findViewById<Spinner>(R.id.spCategory).selectedItem.toString()
        )
        val button = findViewById<Button>(R.id.btnSubmit)
        button.isEnabled = false // stops double submission
        Thread {
            try {
                val bytes = IssueRepository.compress(this, uri)
                IssueRepository.create(issue, bytes)
                    .addOnSuccessListener(this) {
                        Toast.makeText(this, R.string.submitted, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener(this) { e -> fail(button, e) }
            } catch (e: Exception) {
                runOnUiThread { fail(button, e) }
            }
        }.start()
    }

    private fun fail(button: Button, e: Exception) {
        button.isEnabled = true
        Toast.makeText(this, getString(R.string.failed, e.message), Toast.LENGTH_LONG).show()
    }
}