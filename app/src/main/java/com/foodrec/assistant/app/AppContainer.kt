package com.foodrec.assistant.app

import android.content.Context
import com.foodrec.assistant.core.AppDispatchers

/** Manual dependency container (no Hilt, decision D3). Repositories and use cases are added here as they land. */
class AppContainer(
    @Suppress("unused") private val context: Context,
    val dispatchers: AppDispatchers = AppDispatchers(),
)
