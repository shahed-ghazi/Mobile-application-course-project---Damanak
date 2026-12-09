package com.damanak.app.ui.addedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.R
import com.damanak.app.data.local.DamanakDatabase
import com.damanak.app.data.local.entity.*
import com.damanak.app.data.repository.*
import com.damanak.app.data.session.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

enum class WarrantyDuration {
    ONE_YEAR, TWO_YEARS, THREE_YEARS, CUSTOM
}

data class AddEditUiState(
    val productName: String = "",
    val storeName: String = "",
    val purchaseDate: LocalDate? = null,
    val warrantyDuration: WarrantyDuration = WarrantyDuration.ONE_YEAR,
    val customMonths: String = "",
    val reminderEnabled: Boolean = true,
    val isSaving: Boolean = false,
    val errorRes: Int? = null
)

class AddEditWarrantyViewModel(
    private val warrantyRepository: WarrantyRepository,
    private val storeRepository: StoreRepository,
    private val reminderRepository: ReminderRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState = _uiState.asStateFlow()

    fun onProductNameChange(value: String) {
        _uiState.update {
            it.copy(productName = value, errorRes = null)
        }
    }

    fun onStoreNameChange(value: String) {
        _uiState.update {
            it.copy(storeName = value)
        }
    }

    fun onPurchaseDateChange(value: LocalDate) {
        _uiState.update {
            it.copy(purchaseDate = value, errorRes = null)
        }
    }

    fun onWarrantyDurationChange(value: WarrantyDuration) {
        _uiState.update {
            it.copy(warrantyDuration = value, errorRes = null)
        }
    }

    fun onCustomMonthsChange(value: String) {
        _uiState.update {
            it.copy(
                customMonths = value.filter { char -> char.isDigit() },
                errorRes = null
            )
        }
    }

    fun onReminderEnabledChange(value: Boolean) {
        _uiState.update {
            it.copy(reminderEnabled = value)
        }
    }

    fun onSave(onSaved: () -> Unit) {
        val state = _uiState.value

        if (state.isSaving) return

        if (state.productName.isBlank()) {
            _uiState.update {
                it.copy(errorRes = R.string.addedit_error_product)
            }
            return
        }

        val purchaseDate = state.purchaseDate

        if (purchaseDate == null) {
            _uiState.update {
                it.copy(errorRes = R.string.addedit_error_date)
            }
            return
        }

        val months = when (state.warrantyDuration) {
            WarrantyDuration.ONE_YEAR -> 12L
            WarrantyDuration.TWO_YEARS -> 24L
            WarrantyDuration.THREE_YEARS -> 36L
            WarrantyDuration.CUSTOM ->
                state.customMonths.toLongOrNull() ?: 0L
        }

        if (months <= 0) {
            _uiState.update {
                it.copy(errorRes = R.string.addedit_error_duration)
            }
            return
        }

        val userId = sessionManager.getUserId()

        if (userId == null) {
            _uiState.update {
                it.copy(errorRes = R.string.addedit_error_session)
            }
            return
        }

        _uiState.update {
            it.copy(isSaving = true, errorRes = null)
        }

        viewModelScope.launch {
            try {
                val expiryDate = purchaseDate.plusMonths(months)

                val storeName = state.storeName.trim()

                val storeId = if (storeName.isNotBlank()) {
                    val existingStore =
                        storeRepository.findByName(storeName)

                    if (existingStore != null) {
                        existingStore.storeId
                    } else {
                        val insertedId = storeRepository.insert(
                            Store(name = storeName)
                        )

                        if (insertedId == -1L) {
                            storeRepository.findByName(storeName)
                                ?.storeId
                                ?: error("Store not found")
                        } else {
                            insertedId
                        }
                    }
                } else {
                    null
                }

                val warrantyId = warrantyRepository.insert(
                    Warranty(
                        userId = userId,
                        storeId = storeId,
                        productName = state.productName.trim(),
                        category = "general",
                        purchaseDate = toMillis(purchaseDate),
                        expiryDate = toMillis(expiryDate),
                        reminderEnabled = state.reminderEnabled
                    )
                )

                if (warrantyId == -1L) {
                    error("Warranty was not saved")
                }

                if (state.reminderEnabled) {
                    val reminderId = reminderRepository.insert(
                        Reminder(
                            type = ReminderType.EXPIRY,
                            warrantyId = warrantyId,
                            triggerDate = toMillis(
                                expiryDate.minusDays(30)
                            )
                        )
                    )

                    if (reminderId == -1L) {
                        error("Reminder was not saved")
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorRes = R.string.addedit_error_save
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(isSaving = false)
            }

            onSaved()
        }
    }

    private fun toMillis(date: LocalDate): Long {
        return date.atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[
                    ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY
                ]!!

                val db = DamanakDatabase.getDatabase(app)

                AddEditWarrantyViewModel(
                    WarrantyRepository(db.warrantyDao()),
                    StoreRepository(db.storeDao()),
                    ReminderRepository(db.reminderDao()),
                    SessionManager(app)
                )
            }
        }
    }
}