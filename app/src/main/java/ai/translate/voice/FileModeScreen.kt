package ai.translate.voice

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FileModeScreen() {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
        ) {

            LanguageSelectorSection()

            Spacer(modifier = Modifier.height(24.dp))

            FileSelectorSection()

            Spacer(modifier = Modifier.height(24.dp))

            TranslateButtonSection()
        }
    }
}
