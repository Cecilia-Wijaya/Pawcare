package org.umn.projekutssemester5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.umn.projekutssemester5.navigation.AppNavigation
import org.umn.projekutssemester5.ui.theme.ProjekUTSSemester5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjekUTSSemester5Theme {
                AppNavigation()
            }
        }
    }
}
