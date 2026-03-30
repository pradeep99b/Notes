package com.learner.apps.notes.utils

import com.learner.apps.notes.BuildConfig

object constants {
    const val BASE_URL = "https://notes_api-sample.herokuapp.com/"
    const val NOTION_BASE_URL = "https://api.notion.com/v1/"
    const val NOTION_VERSION = "2022-06-28"

    // This is the Database ID from your Notion URL
    const val DATABASE_ID = "33343afaa1658073b392ce87ef04cb74"
    
    // Loaded securely from local.properties via BuildConfig
    val NOTION_API_KEY = BuildConfig.NOTION_API_KEY
}
