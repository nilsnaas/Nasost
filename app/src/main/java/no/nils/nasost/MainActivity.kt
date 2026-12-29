package no.nils.nasost

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import no.nils.nasost.ui.NasOstMapScreen
import no.nils.nasost.ui.NasOstViewModel
import no.nils.nasost.ui.theme.NasOstTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NasOstTheme {
                val vm: NasOstViewModel = viewModel()
                NasOstMapScreen(viewModel = vm)
            }
        }
    }
}
