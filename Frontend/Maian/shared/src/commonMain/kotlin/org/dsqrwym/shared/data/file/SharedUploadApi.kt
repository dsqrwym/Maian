package org.dsqrwym.shared.data.file

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.size
import io.ktor.client.*
import org.dsqrwym.shared.data.file.dto.SharedUploadFileResponse
import org.dsqrwym.shared.network.model.ApiResponse

/**
 * 返回可用于 Content-Length 与进度百分比的已知文件大小；
 * 某些平台（如 Android 部分 SAF/云端 content:// URI）可能返回 -1（未知），
 * 此时返回 null，让各平台省略长度头并使用流式（chunked）上传。
 */
internal fun PlatformFile.uploadSizeOrNull(): Long? =
    runCatching { size() }.getOrNull()?.takeIf { it >= 0 }

expect class SharedUploadApi(client: HttpClient) {
    suspend fun uploadFile(
        file: PlatformFile,
        wholesalerId: String? = null,
        onProgress: (sent: Long, total: Long) -> Unit = { _, _ -> }
    ): ApiResponse<SharedUploadFileResponse>
}