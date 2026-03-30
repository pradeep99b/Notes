package com.learner.apps.notes.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learner.apps.notes.models.NoteRequest
import com.learner.apps.notes.models.NoteResponse
import com.learner.apps.notes.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class NoteState {
    object Initial : NoteState()
    object Loading : NoteState()
    data class Success(val message: String) : NoteState()
    data class Error(val message: String) : NoteState()
}

@HiltViewModel
class NoteViewModel @Inject constructor(private val noteRepository: NoteRepository) : ViewModel() {

    private val _notesFlow = MutableStateFlow<List<NoteResponse>>(emptyList())
    val noteFlow: StateFlow<List<NoteResponse>> = _notesFlow.asStateFlow()

    private val _statusFlow = MutableStateFlow<NoteState>(NoteState.Initial)
    val statusFlow: StateFlow<NoteState> = _statusFlow.asStateFlow()

    fun getNotes() {
        viewModelScope.launch {
            val result = noteRepository.getNotes()
            _notesFlow.value = result.sortedByDescending { it.createdAt }
        }
    }

    fun createNote(noteRequest: NoteRequest) {
        viewModelScope.launch {
            _statusFlow.value = NoteState.Loading
            try {
                noteRepository.createNote(noteRequest)
                _statusFlow.value = NoteState.Success("Note saved")
            } catch (e: Exception) {
                _statusFlow.value = NoteState.Error("Failed to save note. Please try again.")
            }
        }
    }

    fun updateNote(noteId: String, noteRequest: NoteRequest) {
        viewModelScope.launch {
            _statusFlow.value = NoteState.Loading
            try {
                noteRepository.updateNote(noteId, noteRequest)
                _statusFlow.value = NoteState.Success("Note updated")
            } catch (e: Exception) {
                _statusFlow.value = NoteState.Error("Failed to update note. Please try again.")
            }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            _statusFlow.value = NoteState.Loading
            try {
                noteRepository.deleteNote(noteId)
                _statusFlow.value = NoteState.Success("Note deleted")
            } catch (e: Exception) {
                _statusFlow.value = NoteState.Error("Failed to delete note. Please try again.")
            }
        }
    }

    fun resetStatus() {
        _statusFlow.value = NoteState.Initial
    }
}
