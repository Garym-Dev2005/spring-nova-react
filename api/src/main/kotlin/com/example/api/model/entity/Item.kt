package com.example.api.model.entity

import java.time.Instant
import java.util.UUID

class Item(
    var name: String,
    val createdAt: Instant = Instant.now(),
    val id: UUID? = null,
)
