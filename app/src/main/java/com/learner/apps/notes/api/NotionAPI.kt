package com.learner.apps.notes.api

import com.learner.apps.notes.utils.constants.NOTION_VERSION
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface NotionAPI {

    // Query a database (Get Notes with Filter)
    @POST("databases/{databaseId}/query")
    suspend fun getNotionNotes(
        @Header("Authorization") token: String,
        @Header("Notion-Version") version: String = NOTION_VERSION,
        @Path("databaseId") databaseId: String,
        @Body filter: RequestBody
    ): Response<ResponseBody>

    // Create a new Page (Add Note)
    @POST("pages")
    suspend fun createNotionPage(
        @Header("Authorization") token: String,
        @Header("Notion-Version") version: String = NOTION_VERSION,
        @Body body: RequestBody
    ): Response<ResponseBody>

    // Update a Page (Update Note)
    @PATCH("pages/{pageId}")
    suspend fun updateNotionPage(
        @Header("Authorization") token: String,
        @Header("Notion-Version") version: String = NOTION_VERSION,
        @Path("pageId") pageId: String,
        @Body body: RequestBody
    ): Response<ResponseBody>

    // Archive a Page (Delete Note)
    @DELETE("blocks/{blockId}")
    suspend fun deleteNotionPage(
        @Header("Authorization") token: String,
        @Header("Notion-Version") version: String = NOTION_VERSION,
        @Path("blockId") blockId: String
    ): Response<ResponseBody>
}
