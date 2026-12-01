package com.example.api.repository

import aws.sdk.kotlin.hll.dynamodbmapper.DynamoDbMapper
import org.springframework.stereotype.Repository

@Repository
class ItemRepository(private val dynamoDbMapper: DynamoDbMapper) {

}
