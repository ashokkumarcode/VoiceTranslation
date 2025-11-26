package ai.translate.voice

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.FilePresent
import androidx.compose.material.icons.filled.Mic
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomNavItem(val icon: ImageVector, val label: String) {
    Mic(Icons.Default.Mic, "Mic Mode"),
    File(Icons.Default.FilePresent, "File Mode"),
    Conversation(Icons.AutoMirrored.Filled.Chat, "Conversation Mode")
}
