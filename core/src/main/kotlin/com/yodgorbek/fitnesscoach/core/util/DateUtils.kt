package com.yodgorbek.fitnesscoach.core.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val displayFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    private val timeFormat    = SimpleDateFormat("HH:mm", Locale.getDefault())

    fun Long.toDisplayDate(): String = displayFormat.format(Date(this))
    fun Long.toDisplayTime(): String = timeFormat.format(Date(this))
    fun todayMillis(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0);      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
