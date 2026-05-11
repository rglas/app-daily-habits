package de.robertglas.apps.dailyhabits.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import de.robertglas.apps.dailyhabits.navigation.DailyHabitsNavGraph
import de.robertglas.appfactory.designsystem.theme.AppFactoryTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppFactoryTheme {
                val navController = rememberNavController()
                DailyHabitsNavGraph(navController = navController)
            }
        }
    }
}
