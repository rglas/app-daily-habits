package de.robertglas.apps.template.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import de.robertglas.apps.template.config.TemplateAppDefaults

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemplateAppRoot(config = TemplateAppDefaults.config)
        }
    }
}
