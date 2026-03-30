package com.learner.apps.notes.repository

import com.learner.apps.notes.NetworkResult
import com.learner.apps.notes.api.NotionAPI
import com.learner.apps.notes.utils.constants.NOTION_API_KEY
import com.learner.apps.notes.utils.constants.NOTION_VERSION
import okhttp3.RequestBody
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Response
import javax.inject.Inject

class NotionRepositoryImpl @Inject constructor(private val notionAPI: NotionAPI) : NotionRepository {

    override suspend fun getNotionNotes(databaseId: String, filter: RequestBody): NetworkResult<ResponseBody> {
        return handleApiCall {
            notionAPI.getNotionNotes(
                token = NOTION_API_KEY,
                version = NOTION_VERSION,
                databaseId = databaseId,
                filter = filter
            )
        }
    }

    override suspend fun createNotionPage(body: RequestBody): NetworkResult<ResponseBody> {
        return handleApiCall {
            notionAPI.createNotionPage(
                token = NOTION_API_KEY,
                version = NOTION_VERSION,
                body = body
            )
        }
    }

    override suspend fun updateNotionPage(pageId: String, body: RequestBody): NetworkResult<ResponseBody> {
        return handleApiCall {
            notionAPI.updateNotionPage(
                token = NOTION_API_KEY,
                version = NOTION_VERSION,
                pageId = pageId,
                body = body
            )
        }
    }

    override suspend fun deleteNotionPage(blockId: String): NetworkResult<ResponseBody> {
        return handleApiCall {
            notionAPI.deleteNotionPage(
                token = NOTION_API_KEY,
                version = NOTION_VERSION,
                blockId = blockId
            )
        }
    }

    private suspend fun <T> handleApiCall(apiCall: suspend () -> Response<T>): NetworkResult<T> {
        return try {
            val response = apiCall()
            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!)
            } else {
                val errorBody = response.errorBody()?.string()
                val message = if (!errorBody.isNullOrEmpty()) {
                    try {
                        JSONObject(errorBody).optString("message", "Error from Notion")
                    } catch (e: Exception) {
                        "Error parsing Notion error: ${e.message}"
                    }
                } else {
                    "Unknown Error from Notion"
                }
                NetworkResult.Error(message)
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "An unknown error occurred")
        }
    }
}
