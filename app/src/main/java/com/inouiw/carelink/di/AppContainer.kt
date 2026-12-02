package com.inouiw.carelink.di

import android.content.Context
import com.inouiw.carelink.data.CareLinkRepository
import com.inouiw.carelink.data.local.CareLinkDatabase

/**
 * Manual dependency injection: one place that builds app-wide objects.
 * (Small app, so no Hilt yet; this swaps to Hilt modules 1:1 if it grows.)
 */
class AppContainer(context: Context) {
    private val database: CareLinkDatabase by lazy { CareLinkDatabase.create(context) }
    val repository: CareLinkRepository by lazy { CareLinkRepository(database) }
}
