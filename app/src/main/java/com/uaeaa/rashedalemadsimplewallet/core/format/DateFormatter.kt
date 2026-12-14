package com.uaeaa.rashedalemadsimplewallet.core.format

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class DateFormatter(zoneId: ZoneId, locale: Locale) {

    private val dateFormat = DateTimeFormatter.ofPattern("dd MMM yyyy", locale).withZone(zoneId)
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", locale).withZone(zoneId)

    fun formatDate(instant: Instant): String = dateFormat.format(instant)

    fun formatTime(instant: Instant): String = timeFormat.format(instant)
}
