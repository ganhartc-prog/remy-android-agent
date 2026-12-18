package ao.felismino.remy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ao.felismino.remy.ui.RemyApp
import ao.felismino.remy.ui.theme.RemyAgenteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RemyAgenteTheme {
                RemyApp()
            }
        }
    }
}
