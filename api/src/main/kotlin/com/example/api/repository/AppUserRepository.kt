package com.example.api.repository

import aws.sdk.kotlin.hll.dynamodbmapper.DynamoDbMapper
import com.example.api.model.entity.DynamoEntity.Companion.TABLE_NAME
import org.springframework.stereotype.Repository

@Repository
class AppUserRepository(private val dynamoDbMapper: DynamoDbMapper) {
    fun listUsers() {

    }
}
