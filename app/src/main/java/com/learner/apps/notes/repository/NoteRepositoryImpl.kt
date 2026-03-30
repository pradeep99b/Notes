package com.learner.apps.notes.repository

import com.learner.apps.notes.NetworkResult
import com.learner.apps.notes.local.TokenManager
import com.learner.apps.notes.models.NoteRequest
import com.learner.apps.notes.models.NoteResponse
import com.learner.apps.notes.utils.constants.DATABASE_ID
import kotlinx.coroutines.flow.first
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

class NoteRepositoryImpl @Inject constructor(
    private val notionRepository: NotionRepository,
    private val tokenManager: TokenManager
) : NoteRepository {

    override suspend fun getNotes(): List<NoteResponse> {
        val currentUserId = tokenManager.userIdFlow.first() ?: return emptyList()
        
        val filterBody = JSONObject().apply {
            put("filter", JSONObject().apply {
                put("property", "UserId")
                put("rich_text", JSONObject().apply {
                    put("equals", currentUserId)
                })
            })
        }.toString().toRequestBody("application/json".toMediaType())

        val result = notionRepository.getNotionNotes(DATABASE_ID, filterBody)
        return if (result is NetworkResult.Success) {
            result.data?.let { mapNotionToNotes(it) } ?: emptyList()
        } else {
            emptyList()
        }
    }

    override suspend fun createNote(noteRequest: NoteRequest): NoteResponse {
        val currentUserId = tokenManager.userIdFlow.first() ?: throw Exception("User not logged in")

        val body = JSONObject().apply {
            put("parent", JSONObject().apply { put("database_id", DATABASE_ID) })
            put("properties", JSONObject().apply {
                put("Title", JSONObject().apply {
                    put("title", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", JSONObject().apply { put("content", noteRequest.title) })
                        })
                    })
                })
                put("Description", JSONObject().apply {
                    put("rich_text", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", JSONObject().apply { put("content", noteRequest.description) })
                        })
                    })
                })
                put("UserId", JSONObject().apply {
                    put("rich_text", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", JSONObject().apply { put("content", currentUserId) })
                        })
                    })
                })
            })
        }.toString().toRequestBody("application/json".toMediaType())

        val result = notionRepository.createNotionPage(body)
        return if (result is NetworkResult.Success) {
            result.data?.let { parseNoteResponse(it) } ?: throw Exception("Empty response from Notion")
        } else {
            throw Exception(result.message ?: "Failed to create note")
        }
    }

    override suspend fun updateNote(noteId: String, noteRequest: NoteRequest): NoteResponse {
        val currentUserId = tokenManager.userIdFlow.first() ?: throw Exception("User not logged in")

        val body = JSONObject().apply {
            put("properties", JSONObject().apply {
                put("Title", JSONObject().apply {
                    put("title", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", JSONObject().apply { put("content", noteRequest.title) })
                        })
                    })
                })
                put("Description", JSONObject().apply {
                    put("rich_text", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", JSONObject().apply { put("content", noteRequest.description) })
                        })
                    })
                })
                // No need to update UserId as it's already set on creation
            })
        }.toString().toRequestBody("application/json".toMediaType())

        val result = notionRepository.updateNotionPage(noteId, body)
        return if (result is NetworkResult.Success) {
            result.data?.let { parseNoteResponse(it) } ?: throw Exception("Empty response from Notion")
        } else {
            throw Exception(result.message ?: "Failed to update note")
        }
    }

    override suspend fun deleteNote(noteId: String): String {
        val result = notionRepository.deleteNotionPage(noteId)
        return if (result is NetworkResult.Success) {
            "Note deleted successfully"
        } else {
            throw Exception(result.message ?: "Failed to delete note")
        }
    }

    private fun mapNotionToNotes(responseBody: ResponseBody): List<NoteResponse> {
        val notes = mutableListOf<NoteResponse>()
        try {
            val jsonString = responseBody.string()
            val jsonObject = JSONObject(jsonString)
            val results = jsonObject.getJSONArray("results")
            for (i in 0 until results.length()) {
                val item = results.getJSONObject(i)
                notes.add(parseNoteResponse(item))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return notes
    }

    private fun parseNoteResponse(responseBody: ResponseBody): NoteResponse {
        return parseNoteResponse(JSONObject(responseBody.string()))
    }

    private fun parseNoteResponse(item: JSONObject): NoteResponse {
        val id = item.getString("id")
        val properties = item.getJSONObject("properties")
        
        val title = properties.getJSONObject("Title")
            .getJSONArray("title")
            .optJSONObject(0)
            ?.getJSONObject("text")
            ?.getString("content") ?: ""

        val description = properties.getJSONObject("Description")
            .getJSONArray("rich_text")
            .optJSONObject(0)
            ?.getJSONObject("text")
            ?.getString("content") ?: ""

        val createdAt = item.getString("created_time")
        val updatedAt = item.getString("last_edited_time")
        
        return NoteResponse(
            __v = 0,
            _id = id,
            createdAt = createdAt,
            description = description,
            title = title,
            updatedAt = updatedAt,
            userId = "" 
        )
    }
}
