package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.ai.configureAppCheck
import com.example.ui.PortnyazhkaApp
import com.example.ui.theme.PortnyazhkaTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Configure Firebase App Check with launch intent before any UI or Firebase operations.
    configureAppCheck(this, intent)

    enableEdgeToEdge()
    setContent {
      PortnyazhkaTheme {
        PortnyazhkaApp()
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
fun PortnyazhkaPreview() {
  PortnyazhkaTheme {
    PortnyazhkaApp()
  }
}
