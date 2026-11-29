package com.hubeats.app.util

import androidx.annotation.ColorRes                  // marks that we return a colour from res/values/colors.xml
import com.hubeats.app.R
import com.hubeats.app.data.entity.OrderStatus       // the 4 status names (Placed, In Progress, Ready, Picked Up)

// ONE place that decides the colour of each order status (style option A).
// Both the student side and the employee side use this, so the same status
// always has the same colour everywhere. The colours are Zuni's, from colors.xml.
object StatusColors {

    // The main colour for a status (chip background, dashboard bar)
    @ColorRes
    fun forStatus(status: String): Int = when (status) {
        OrderStatus.PLACED -> R.color.status_placed            // blue
        OrderStatus.IN_PROGRESS -> R.color.status_in_progress  // orange
        OrderStatus.READY -> R.color.status_ready              // green
        else -> R.color.status_picked_up                       // grey (Picked Up, or anything unexpected)
    }

}