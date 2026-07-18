package de.mts.cardkeeper.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "business_cards")
data class BusinessCard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String = "",
    val company: String = "",
    val jobTitle: String = "",
    val phone: String = "",
    val mobile: String = "",
    val email: String = "",
    val website: String = "",
    val address: String = "",
    val notes: String = "",
    val rawText: String = "",
    val imagePath: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val savedToContacts: Boolean = false
)
