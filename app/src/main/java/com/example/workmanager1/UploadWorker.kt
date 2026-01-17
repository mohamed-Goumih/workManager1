package com.example.workmanager1

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters

class UploadWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        // Simuler l'upload d'une image
        Log.d("UploadWorker", "Début de l'upload de l'image...")
        
        try {
            // Simuler un délai réseau
            Thread.sleep(3000)
        } catch (e: InterruptedException) {
            return Result.retry()
        }

        Log.d("UploadWorker", "Upload terminé avec succès !")
        return Result.success()
    }
}
