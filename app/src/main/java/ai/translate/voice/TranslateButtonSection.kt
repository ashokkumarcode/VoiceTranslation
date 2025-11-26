package ai.translate.voice

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TranslateButtonSection(onTranslate: () -> Unit = {}) {

    Button(
        onClick = onTranslate,
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    ) {
        Icon(Icons.Default.Translate, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Translate")
    }
}
