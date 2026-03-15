package com.example.campusrunner.viewmodel.fragment

import androidx.lifecycle.viewModelScope
import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.ChatSession
import com.example.campusrunner.data.source.local.DbManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MessageViewModel : BaseViewModel() {

    lateinit var sessions: StateFlow<List<ChatSession>>

    fun setSessions() {
        sessions = DbManager.chatDao()
            .getSessionListFlow()
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    }
}