package com.mindmatrix.karunadakala

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.mindmatrix.karunadakala.ui.navigation.KarunadaKalaNavGraph
import com.mindmatrix.karunadakala.ui.theme.KarunadaKalaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KarunadaKalaApp()
        }
    }
}

@Composable
fun KarunadaKalaApp() {
    KarunadaKalaTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val navController = rememberNavController()
            KarunadaKalaNavGraph()
        }
    }
}