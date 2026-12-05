package korzeniowski.mateusz.dev.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import korzeniowski.mateusz.dev.mobile.ui.sample.SampleRoute
import korzeniowski.mateusz.dev.mobile.ui.theme.GtfsTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            GtfsTheme {
                SampleRoute()
            }
        }
    }
}
