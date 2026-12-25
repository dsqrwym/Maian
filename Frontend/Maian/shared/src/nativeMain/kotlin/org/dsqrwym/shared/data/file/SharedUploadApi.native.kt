package org.dsqrwym.shared.data.file

import io.github.vinceglb.filekit.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.http.*
import io.ktor.utils.io.*
import kotlinx.coroutines.*
import kotlinx.io.buffered
import org.dsqrwym.shared.data.file.dto.SharedUploadFileResponse
import org.dsqrwym.shared.network.ApiConfig
import org.dsqrwym.shared.network.model.ApiResponse

actual class SharedUploadApi actual constructor(val client: HttpClient) {
    @OptIn(InternalAPI::class)
    actual suspend fun uploadFile(
        file: PlatformFile,
        wholesalerId: String?,
        onProgress: (sent: Long, total: Long) -> Unit
    ): ApiResponse<SharedUploadFileResponse> {
        file.withScopedAccess { file ->
            val totalSize = file.uploadSizeOrNull()
            return client.submitFormWithBinaryData(
                url = ApiConfig.FilePath.UPLOAD_FILE_RAW,
                formData = formData {
                    append(
                        key = "file",
                        value = ChannelProvider(totalSize) {
                            client.writer(Dispatchers.Default, autoFlush = true) {
                                // FileKit 官方 source() + Ktor 官方 writeBuffer：由 writeBuffer 自带背压与缓冲，
                                // 不再手写固定块 Buffer 循环，并确保 RawSource 关闭释放安全作用域访问。
                                val source = file.source().buffered()
                                try {
                                    if (totalSize != null) {
                                        channel.writeBuffer(source, totalSize)
                                    } else {
                                        channel.writeBuffer(source)
                                    }
                                } finally {
                                    source.close()
                                }
                            }.channel
                        },
                        headers = Headers.build {
                            append(
                                HttpHeaders.ContentDisposition,
                                "form-data; name=\"file\"; filename=\"${file.name}\""
                            )
                            append(HttpHeaders.ContentType, ContentType.Application.OctetStream)
                        }
                    )
                }
            ) {
                wholesalerId?.let { id -> parameter("wholesalerId", id) }

                onUpload { sent, _ ->
                    onProgress(sent, totalSize ?: 0L)
                }
            }.body()
        }
    }
}
