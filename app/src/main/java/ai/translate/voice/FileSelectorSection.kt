package ai.translate.voice


import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.InputStream
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileSelectorSection() {

    val context = LocalContext.current

    // UI state to show selected file metadata
    var fileName by remember { mutableStateOf<String?>(null) }
    var fileExtension by remember { mutableStateOf<String?>(null) }
    var fileSizeBytes by remember { mutableStateOf<Long?>(null) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }

    // Launcher for the system file picker. We allow only audio MIME types.
    val pickAudioLauncher = rememberLauncherForActivityResult(contract = OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            // Persist permission so we can read this URI later (survives reboots for SAF)
            context.contentResolver.takePersistableUriPermission(
                uri,
                IntentFlagsForPersistableUri()
            )

            selectedUri = uri

            // Read metadata
            fileName = queryDisplayName(context.contentResolver, uri)
            fileSizeBytes = queryFileSize(context.contentResolver, uri)
            fileExtension = inferExtension(context.contentResolver, uri, fileName)
        }
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row {
                Icon(Icons.Default.AudioFile, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Input File", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Browse Button
            Button(
                onClick = {
                    // Launch the system picker for audio files.
                    // We pass allowed MIME types: audio/* (you can make it more specific)
                    pickAudioLauncher.launch(arrayOf("audio/*"))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.FileUpload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Browse File")
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Display selected info
            Text(text = "File Name: ${fileName ?: "No file selected"}")
            Text(text = "Extension: ${fileExtension ?: "-"}")
            Text(text = "Size: ${readableFileSize(fileSizeBytes)}")

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Supported formats: mp3, wav, flac",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Helper: return the proper flags for takePersistableUriPermission
 * We need both READ and (optionally) WRITE if you plan to modify.
 * Here we return READ (and WRITE if needed).
 */
private fun IntentFlagsForPersistableUri(): Int {
    // READ permission flag
    return android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
}

/**
 * Query the display name for the given URI using OpenableColumns.DISPLAY_NAME
 */
private fun queryDisplayName(contentResolver: ContentResolver, uri: Uri): String? {
    var name: String? = null
    val projection = arrayOf(OpenableColumns.DISPLAY_NAME)
    contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) name = cursor.getString(index)
        }
    }
    return name
}

/**
 * Query the file size (in bytes) using OpenableColumns.SIZE
 */
private fun queryFileSize(contentResolver: ContentResolver, uri: Uri): Long? {
    var size: Long? = null
    val projection = arrayOf(OpenableColumns.SIZE)
    contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (index >= 0) {
                val raw = cursor.getLong(index)
                // Some providers return -1 if size unknown
                if (raw >= 0) size = raw
            }
        }
    }
    return size
}

/**
 * Infer file extension from uri/contentResolver using MimeTypeMap or filename fallback
 */
private fun inferExtension(contentResolver: ContentResolver, uri: Uri, filename: String?): String? {
    // Try mime type first
    val mime = contentResolver.getType(uri)
    if (mime != null) {
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)
        if (!ext.isNullOrBlank()) return ext
    }
    // Fallback: extract extension from filename
    filename?.let {
        val idx = it.lastIndexOf('.')
        if (idx != -1 && idx < it.length - 1) {
            return it.substring(idx + 1)
        }
    }
    return null
}

/**
 * Helper: readable file size like "1.2 MB"
 */
private fun readableFileSize(sizeInBytes: Long?): String {
    if (sizeInBytes == null) return "-"
    if (sizeInBytes <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val digitGroups = (Math.log10(sizeInBytes.toDouble()) / Math.log10(1024.0)).toInt()
    val df = DecimalFormat("#,##0.#")
    return "${df.format(sizeInBytes / Math.pow(1024.0, digitGroups.toDouble()))} ${units[digitGroups]}"
}

