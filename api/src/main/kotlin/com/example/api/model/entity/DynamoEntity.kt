package com.example.api.model.entity

sealed interface DynamoEntity {
    fun getPartitionKey(): String

    fun getSortKey(): String

    fun getItemType(): String

    companion object {
        const val TABLE_NAME = "ecom_table"
    }
}
