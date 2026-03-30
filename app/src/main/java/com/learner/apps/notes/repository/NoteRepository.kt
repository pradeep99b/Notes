package com.learner.apps.notes.repository

import com.learner.apps.notes.models.NoteRequest
import com.learner.apps.notes.models.NoteResponse

interface NoteRepository {

    suspend fun getNotes(): List<NoteResponse>

    suspend fun createNote(noteRequest: NoteRequest): NoteResponse

    suspend fun updateNote(noteId: String, noteRequest: NoteRequest): NoteResponse

    suspend fun deleteNote(noteId: String): String

}
