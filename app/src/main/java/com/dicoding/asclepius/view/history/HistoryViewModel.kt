package com.dicoding.asclepius.view.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.dicoding.asclepius.utils.HistoryRepository
import com.dicoding.asclepius.local.HistoryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val historyRepository = HistoryRepository(application)
    val historyList: MutableLiveData<List<HistoryEntity>> = MutableLiveData()
    val historyListLimit_3: MutableLiveData<List<HistoryEntity>> = MutableLiveData()

    init {
        viewModelScope.launch {
            historyList.value = getHistory()
        }
        viewModelScope.launch {
            historyListLimit_3.value = getHistoryLimit()
        }
    }

    fun addHistory(historyEntity: HistoryEntity) {
        viewModelScope.launch {
            historyRepository.addHistory(historyEntity)
            historyList.value = getHistory()
            historyListLimit_3.value = getHistoryLimit()
        }
    }

    private suspend fun getHistory(): List<HistoryEntity> {
        return withContext(Dispatchers.IO) {
            historyRepository.getHistory()
        }
    }

    private suspend fun getHistoryLimit(): List<HistoryEntity> {
        return withContext(Dispatchers.IO) {
            historyRepository.getHistoryLimit()
        }
    }
}
