package com.example.workmanager1

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val uploadButton = findViewById<Button>(R.id.uploadButton)
        val statusTextView = findViewById<TextView>(R.id.statusTextView)
        val resultImageView = findViewById<ImageView>(R.id.resultImageView)

        uploadButton.setOnClickListener {
            startUploadWork(statusTextView, resultImageView)
        }
    }

    private fun startUploadWork(statusTextView: TextView, resultImageView: ImageView) {
        // Cacher l'image au début d'un nouvel upload
        resultImageView.visibility = View.GONE

        // 1. Créer la requête de travail
        val uploadWorkRequest = OneTimeWorkRequestBuilder<UploadWorker>().build()

        // 2. Enregistrer la requête auprès de WorkManager
        val workManager = WorkManager.getInstance(applicationContext)
        workManager.enqueue(uploadWorkRequest)

        // 3. Observer l'état du travail
        workManager.getWorkInfoByIdLiveData(uploadWorkRequest.id)
            .observe(this) { workInfo ->
                if (workInfo != null) {
                    when (workInfo.state) {
                        WorkInfo.State.ENQUEUED -> statusTextView.text = "Statut : En attente..."
                        WorkInfo.State.RUNNING -> statusTextView.text = "Statut : Upload en cours..."
                        WorkInfo.State.SUCCEEDED -> {
                            statusTextView.text = "Statut : Upload réussi !"
                            // Afficher l'image réelle une fois réussi
                            resultImageView.setImageResource(android.R.drawable.ic_menu_gallery) // Utilisation d'une image système pour l'exemple
                            resultImageView.visibility = View.VISIBLE
                        }
                        WorkInfo.State.FAILED -> statusTextView.text = "Statut : Échec de l'upload"
                        else -> statusTextView.text = "Statut : ${workInfo.state}"
                    }
                }
            }
    }
}
