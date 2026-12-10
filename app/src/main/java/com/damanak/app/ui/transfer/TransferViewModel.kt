package com.damanak.app.ui.transfer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.damanak.app.data.local.DamanakDatabase
import com.damanak.app.data.local.entity.OwnershipTransfer
import com.damanak.app.data.local.entity.TransferStatus
import com.damanak.app.data.repository.OwnershipTransferRepository
import com.damanak.app.data.repository.WarrantyRepository
import com.damanak.app.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TransferUiState(
    val deviceName: String = "",
    val deviceDetails: String = "",
    val transferLink: String = ""
)

class TransferViewModel(
    private val warrantyId: Long,
    private val warrantyRepository: WarrantyRepository,
    private val ownershipTransferRepository: OwnershipTransferRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransferUiState())
    val uiState: StateFlow<TransferUiState> = _uiState.asStateFlow()

    init {
        loadTransferData()
    }

    private fun loadTransferData() {
        viewModelScope.launch {
            val warranty = warrantyRepository.getById(warrantyId).firstOrNull() ?: return@launch
            val detailsStr = formatDate(warranty.purchaseDate)

            val existingTransfers = ownershipTransferRepository.getForWarranty(warrantyId).firstOrNull() ?: emptyList()
            val now = System.currentTimeMillis()
            val pendingTransfer = existingTransfers.firstOrNull {
                it.status == TransferStatus.PENDING && it.expiresAt > now
            }

            val code = if (pendingTransfer != null) {
                pendingTransfer.transferCode
            } else {
                val newCode = generateTransferCode()
                val fromUser = sessionManager.getUserId() ?: ""
                val newTransfer = OwnershipTransfer(
                    warrantyId = warrantyId,
                    fromUserId = fromUser,
                    transferCode = newCode,
                    status = TransferStatus.PENDING,
                    createdAt = now,
                    expiresAt = now + (7 * 86_400_000L)
                )
                ownershipTransferRepository.insert(newTransfer)
                newCode
            }

            _uiState.update {
                TransferUiState(
                    deviceName = warranty.productName,
                    deviceDetails = detailsStr,
                    transferLink = "https://damanak.app/transfer/$code"
                )
            }
        }
    }

    private fun generateTransferCode(): String {
        val charPool = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..8)
            .map { charPool.random() }
            .joinToString("")
    }

    private fun formatDate(timeMs: Long): String {
        val arabicLocale = Locale.forLanguageTag("ar")
        val formatter = SimpleDateFormat("d MMMM yyyy", arabicLocale)
        return formatter.format(Date(timeMs))
    }

    companion object {
        fun factory(productId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val db = DamanakDatabase.getDatabase(app)
                TransferViewModel(
                    warrantyId = productId.toLongOrNull() ?: 0L,
                    warrantyRepository = WarrantyRepository(db.warrantyDao()),
                    ownershipTransferRepository = OwnershipTransferRepository(db.ownershipTransferDao()),
                    sessionManager = SessionManager(app)
                )
            }
        }
    }
}
