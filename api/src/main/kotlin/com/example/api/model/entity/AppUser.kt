package com.example.api.model.entity

import aws.sdk.kotlin.hll.dynamodbmapper.DynamoDbAttribute
import aws.sdk.kotlin.hll.dynamodbmapper.DynamoDbAttributeConverter
import aws.sdk.kotlin.hll.dynamodbmapper.DynamoDbItem
import aws.sdk.kotlin.hll.dynamodbmapper.DynamoDbPartitionKey
import aws.sdk.kotlin.hll.dynamodbmapper.DynamoDbSortKey
import com.github.f4b6a3.uuid.UuidCreator
import java.time.Instant

@DynamoDbItem
data class AppUser(
    @DynamoDbAttribute("pk") @DynamoDbPartitionKey var pk: String,
    @DynamoDbAttribute("sk") @DynamoDbSortKey var sk: String,
    var username: String,
    var password: String,
    @DynamoDbAttribute("created_at") @DynamoDbAttributeConverter(converter = InstantConverter::class)
    val createdAt: Instant,
) : DynamoEntity {
    override fun getPartitionKey(): String = pk

    override fun getSortKey(): String = sk

    override fun getItemType(): String = KEY_TYPE

    companion object {
        private const val KEY_TYPE: String = "USER"

        @JvmStatic
        fun instanceOf(
            username: String,
            password: String,
        ): AppUser {
            val userId = UuidCreator.getTimeBased()
            val key = "$KEY_TYPE#$userId"

            return AppUser(
                pk = key,
                sk = key,
                username = username,
                password = password,
                createdAt = Instant.now(),
            )
        }
    }
}
