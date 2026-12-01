package com.example.api.config

import aws.sdk.kotlin.hll.dynamodbmapper.DynamoDbMapper
import aws.sdk.kotlin.services.dynamodb.DynamoDbClient
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ExternalConfig {
    @Bean(destroyMethod = "close")
    fun dynamoDbClient(): DynamoDbClient = DynamoDbClient { }

    @Bean
    fun dynamoDbMapper(dynamoDbClient: DynamoDbClient): DynamoDbMapper = DynamoDbMapper(dynamoDbClient)
}
