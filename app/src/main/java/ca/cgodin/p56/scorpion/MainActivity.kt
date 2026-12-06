package ca.cgodin.p56.scorpion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ca.cgodin.p56.scorpion.ui.ScorpionApp
import ca.cgodin.p56.scorpion.ui.theme.ScorpionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ScorpionTheme {
                ScorpionApp()
            }
        }
    }
}
