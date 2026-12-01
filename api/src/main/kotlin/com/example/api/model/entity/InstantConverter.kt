package com.example.api.model.entity

import aws.sdk.kotlin.hll.mapping.core.converters.Converter
import aws.sdk.kotlin.services.dynamodb.model.AttributeValue
import java.time.Instant

/** Stores a [java.time.Instant] as an ISO-8601 string attribute (sortable, lossless). */
object InstantConverter : Converter<Instant, AttributeValue> {
    override fun convertRight(from: Instant): AttributeValue = AttributeValue.S(from.toString())

    override fun convertLeft(from: AttributeValue): Instant = Instant.parse(from.asS())
}
