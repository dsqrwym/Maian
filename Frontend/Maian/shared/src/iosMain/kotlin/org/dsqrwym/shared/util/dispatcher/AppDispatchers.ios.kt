package org.dsqrwym.shared.util.dispatcher

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

actual object AppDispatchers {
    // Kotlin/Native 无法访问 Dispatchers.IO，使用 Default 作为 IO 调度器
    actual val IO: CoroutineDispatcher = Dispatchers.Default
}
