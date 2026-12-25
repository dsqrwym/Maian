package org.dsqrwym.shared.util.file

import io.github.vinceglb.filekit.*
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.openFileSaver
import kotlinx.coroutines.*

actual fun FileKit.saveImage(image: ByteArray, fileName: String) {
    CoroutineScope(Dispatchers.Default).launch {
        FileKit.saveImageToGallery(image, fileName)
    }
}

actual suspend fun FileKit.saveFile(platformFile: PlatformFile): Boolean = withContext(Dispatchers.Default) {
    try {
        val targetFile = FileKit.openFileSaver(
            suggestedName = platformFile.nameWithoutExtension,
            defaultExtension = platformFile.extension,
            dialogSettings = FileKitDialogSettings()
        ) ?: return@withContext false

        val bytes = platformFile.readBytes()
        targetFile.write(bytes)

        true
    } catch (e: Exception) {
        false
    }
}