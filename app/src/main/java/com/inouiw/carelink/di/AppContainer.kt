package com.inouiw.carelink.di

// What it does: builds the shared objects (database and repository) in one place.
// This is manual dependency injection: we pass objects in, instead of creating them everywhere.

import android.content.Context
import com.inouiw.carelink.data.CareLinkRepository
import com.inouiw.carelink.data.local.CareLinkDatabase

// Holds the shared database and repository.
// 'lazy' means each one is created the first time it's needed.
/**
 * Manual dependency injection: one place that builds app-wide objects.
 * (Small app, so no Hilt yet; this swaps to Hilt modules 1:1 if it grows.)
 */
class AppContainer(context: Context) {
    private val database: CareLinkDatabase by lazy { CareLinkDatabase.create(context) }
    val repository: CareLinkRepository by lazy { CareLinkRepository(database) }
}
