package org.dsqrwym.shared.data.file

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.source
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.http.*
import io.ktor.utils.io.*
import kotlinx.coroutines.Dispatchers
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
        val totalSize = file.uploadSizeOrNull()
        val response = client.submitFormWithBinaryData(
            url = ApiConfig.FilePath.UPLOAD_FILE_RAW,
            formData = formData {
                append(
                    key = "file",
                    value = ChannelProvider(totalSize) {
                        client.writer(Dispatchers.IO, autoFlush = true) {
                            // 与 native 统一：FileKit 官方 source() + Ktor 官方 writeBuffer 流式转发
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
            wholesalerId?.let { parameter("wholesalerId", it) }

            onUpload { sent, _ ->
                onProgress(sent, totalSize ?: 0L)
            }
        }

        return response.body()
    }
}
