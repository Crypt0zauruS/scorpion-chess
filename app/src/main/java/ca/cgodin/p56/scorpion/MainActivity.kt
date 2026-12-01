package ca.cgodin.p56.scorpion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import ca.cgodin.p56.scorpion.ui.partie.PartieScreen
import ca.cgodin.p56.scorpion.ui.theme.ScorpionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ScorpionTheme {
                // Pour l'instant, on affiche seulement l'écran de la partie.
                // La navigation entre les trois écrans viendra plus tard.
                Scaffold { innerPadding ->
                    PartieScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
