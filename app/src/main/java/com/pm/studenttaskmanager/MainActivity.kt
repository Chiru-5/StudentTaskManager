package com.pm.studenttaskmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pm.studenttaskmanager.navigation.AppNavigation
import com.pm.studenttaskmanager.ui.theme.StudentTaskManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudentTaskManagerTheme {
                AppNavigation()
            }
        }
    }
}
