package ai.translate.voice

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowCircleDown
import androidx.compose.material.icons.filled.ArrowCircleUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun LanguageSelectorSection() {

    // Selected language states
    val fromLang = remember { mutableStateOf("Italian") }
    val toLang = remember { mutableStateOf("English") }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F0F0))
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Language, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Language Selector",
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ----------- Row with 2 dropdowns + swap button -------------
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {

                // From Language Dropdown
                Column(modifier = Modifier.weight(1f)) {
                    LanguageDropDownRow(
                        selectedLang = fromLang.value,
                        onSelected = { fromLang.value = it },
                        label = "From"
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Swap button
                IconButton(
                    onClick = {
                        // Swap languages
                        val temp = fromLang.value
                        fromLang.value = toLang.value
                        toLang.value = temp
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.SwapHoriz,
                        contentDescription = "Swap Languages",
                        tint = Color.DarkGray
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // To Language Dropdown
                Column(modifier = Modifier.weight(1f)) {
                    LanguageDropDownRow(
                        selectedLang = toLang.value,
                        onSelected = { toLang.value = it },
                        label = "To"
                    )
                }
            }
        }
    }
}
