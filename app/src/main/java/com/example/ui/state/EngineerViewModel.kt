package com.example.ui.state

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiResult
import com.example.data.api.BalanceItem
import com.example.data.api.EngineerTaskItem
import com.example.data.api.UserProfile
import com.example.data.repository.SmartSolarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EngineerViewModel(private val repository: SmartSolarRepository) : ViewModel() {

    private val _tasksState = MutableStateFlow<UiState<List<EngineerTaskItem>>>(UiState.Idle)
    val tasksState: StateFlow<UiState<List<EngineerTaskItem>>> = _tasksState.asStateFlow()

    private val _balancesState = MutableStateFlow<UiState<List<BalanceItem>>>(UiState.Idle)
    val balancesState: StateFlow<UiState<List<BalanceItem>>> = _balancesState.asStateFlow()

    private val _availability = MutableStateFlow("available")
    val availability: StateFlow<String> = _availability.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    fun syncAvailability(value: String?) {
        if (value in listOf("available", "busy", "unavailable")) {
            _availability.value = value!!
        }
    }

    fun loadDashboard() {
        loadTasks()
        loadBalances()
    }

    fun loadTasks() {
        viewModelScope.launch {
            _tasksState.value = UiState.Loading
            when (val res = repository.fetchEngineerTasks()) {
                is ApiResult.Success -> _tasksState.value = UiState.Success(res.data)
                is ApiResult.Error -> _tasksState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun loadBalances() {
        viewModelScope.launch {
            _balancesState.value = UiState.Loading
            when (val res = repository.fetchBalances()) {
                is ApiResult.Success -> _balancesState.value = UiState.Success(res.data)
                is ApiResult.Error -> _balancesState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun updateAvailability(newStatus: String) {
        if (newStatus !in listOf("available", "busy", "unavailable")) return
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (val res = repository.updateEngineerAvailability(newStatus)) {
                is ApiResult.Success -> {
                    _availability.value = newStatus
                    _actionState.value = UiState.Success("تم تحديث حالتك إلى: ${SolarFormatters.availabilityLabel(newStatus)}")
                }
                is ApiResult.Error -> _actionState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun acceptTask(taskId: Long) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (val res = repository.acceptEngineerTask(taskId)) {
                is ApiResult.Success -> {
                    _actionState.value = UiState.Success("تم قبول المهمة بنجاح.")
                    loadTasks()
                }
                is ApiResult.Error -> _actionState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun rejectTask(taskId: Long, reason: String) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (val res = repository.rejectEngineerTask(taskId, reason.ifBlank { "غير متاح حالياً" })) {
                is ApiResult.Success -> {
                    _actionState.value = UiState.Success("تم رفض المهمة وسيقوم الخادم بإعادة توزيعها.")
                    loadTasks()
                }
                is ApiResult.Error -> _actionState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun startTask(task: EngineerTaskItem) {
        if (task.effectiveStatus != "accepted") {
            _actionState.value = UiState.Error("يجب قبول المهمة أولاً قبل بدء التنفيذ.")
            return
        }
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (val res = repository.startEngineerTask(task.id)) {
                is ApiResult.Success -> {
                    _actionState.value = UiState.Success("تم بدء تنفيذ المهمة.")
                    loadTasks()
                }
                is ApiResult.Error -> _actionState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun submitReport(
        task: EngineerTaskItem,
        reportText: String,
        beforeUris: List<Uri>,
        afterUris: List<Uri>,
    ) {
        if (reportText.isBlank()) {
            _actionState.value = UiState.Error("يرجى كتابة نص التقرير الفني.")
            return
        }
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (
                val res = repository.submitEngineerReport(
                    taskId = task.id,
                    serviceRequestId = task.serviceRequestId ?: task.orderId,
                    reportText = reportText,
                    beforeUris = beforeUris,
                    afterUris = afterUris,
                )
            ) {
                is ApiResult.Success -> {
                    _actionState.value = UiState.Success("تم رفع التقرير الفني بنجاح. الحالة الآن: بانتظار تأكيد العميل.")
                    loadTasks()
                }
                is ApiResult.Error -> _actionState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun completeProfile(
        city: String,
        address: String,
        specialization: String,
        qualifications: String,
        experienceText: String,
        previousWorkText: String,
        experienceYears: String,
        availability: String,
        engineerPhotoUri: Uri?,
        portfolioUris: List<Uri>,
        onUpdated: (UserProfile) -> Unit,
    ) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            when (
                val res = repository.completeEngineerProfile(
                    city, address, specialization, qualifications, experienceText,
                    previousWorkText, experienceYears, availability, engineerPhotoUri, portfolioUris,
                )
            ) {
                is ApiResult.Success -> {
                    _actionState.value = UiState.Success("تم تحديث الملف الشخصي بنجاح.")
                    onUpdated(res.data)
                }
                is ApiResult.Error -> _actionState.value = UiState.Error(res.message, res.isUnauthorized)
            }
        }
    }

    fun clearActionState() { _actionState.value = UiState.Idle }
}
