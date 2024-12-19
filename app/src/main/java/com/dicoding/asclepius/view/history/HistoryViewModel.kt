package com.dicoding.asclepius.view.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.dicoding.asclepius.utils.HistoryRepository
import com.dicoding.asclepius.local.HistoryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val historyRepository = HistoryRepository(application)
    val historyList: MutableLiveData<List<HistoryEntity>> = MutableLiveData()
    val historyListLimit_3: MutableLiveData<List<HistoryEntity>> = MutableLiveData()

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        viewModelScope.launch {
            _isLoading.value = true
            historyList.value = getHistory()
            delay(1500)
            _isLoading.value = false
        }
        viewModelScope.launch {
            _isLoading.value = true
            historyListLimit_3.value = getHistoryLimit()
            delay(1500)
            _isLoading.value = false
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
