package org.sopt.official.feature.notification.detail.model

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val createdAtFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm")

internal fun String.formatCreatedAt(): String = runCatching {
    LocalDateTime.parse(this).format(createdAtFormatter)
}.getOrDefault("")
