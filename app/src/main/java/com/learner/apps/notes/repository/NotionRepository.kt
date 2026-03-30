package com.learner.apps.notes.repository

import com.learner.apps.notes.NetworkResult
import okhttp3.RequestBody
import okhttp3.ResponseBody

interface NotionRepository {
    suspend fun getNotionNotes(databaseId: String, filter: RequestBody): NetworkResult<ResponseBody>
    suspend fun createNotionPage(body: RequestBody): NetworkResult<ResponseBody>
    suspend fun updateNotionPage(pageId: String, body: RequestBody): NetworkResult<ResponseBody>
    suspend fun deleteNotionPage(blockId: String): NetworkResult<ResponseBody>
}
