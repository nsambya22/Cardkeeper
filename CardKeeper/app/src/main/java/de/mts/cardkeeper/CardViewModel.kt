package de.mts.cardkeeper

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.mts.cardkeeper.data.AppDatabase
import de.mts.cardkeeper.data.BusinessCard
import de.mts.cardkeeper.ocr.CardParser
import de.mts.cardkeeper.ocr.TextScanner
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class CardViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.get(application).businessCardDao()
    val cards = dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun scan(file: File, onResult: (BusinessCard) -> Unit, onError: (Throwable) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val raw = TextScanner.scan(file)
                CardParser.parse(raw, file.absolutePath)
            }.onSuccess(onResult).onFailure(onError)
        }
    }

    fun save(card: BusinessCard, alsoToContacts: Boolean, onDone: () -> Unit, onError: (Throwable) -> Unit) {
        viewModelScope.launch {
            runCatching {
                if (alsoToContacts) ContactsWriter.insert(getApplication(), card)
                dao.insert(card.copy(savedToContacts = alsoToContacts))
            }.onSuccess { onDone() }.onFailure(onError)
        }
    }

    fun delete(card: BusinessCard) {
        viewModelScope.launch {
            dao.delete(card)
            runCatching { File(card.imagePath).delete() }
        }
    }
}
