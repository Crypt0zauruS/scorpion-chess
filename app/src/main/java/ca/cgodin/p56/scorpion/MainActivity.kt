package ca.cgodin.p56.scorpion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import ca.cgodin.p56.scorpion.ui.ScorpionApp
import ca.cgodin.p56.scorpion.ui.theme.ScorpionTheme

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Compose remesure la fenêtre quand on tourne l'appareil : l'affichage s'adapte tout seul.
            val tailleFenetre = calculateWindowSizeClass(this)
            ScorpionTheme {
                ScorpionApp(tailleFenetre = tailleFenetre.widthSizeClass)
            }
        }
    }
}
