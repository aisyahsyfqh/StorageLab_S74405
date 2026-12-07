package com.example.storagelab_s74405.com.example.storagelab_s74405

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val body: String,

    val createdAt: Long,

    val attachmentPath: String? = null
)