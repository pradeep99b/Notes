package com.learner.apps.notes

import android.app.Application
import com.google.android.material.color.DynamicColors
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NoteApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Apply dynamic color theming based on the user's wallpaper (Android 12+)
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}
