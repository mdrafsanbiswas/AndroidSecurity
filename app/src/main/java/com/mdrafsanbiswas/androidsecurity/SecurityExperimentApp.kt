package com.mdrafsanbiswas.androidsecurity

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import com.mdrafsanbiswas.androidsecurity.navigation.SecurityNavGraph
import com.mdrafsanbiswas.androidsecurity.ui.theme.AndroidSecurityTheme

@Composable
fun SecurityExperimentApp() {
    AndroidSecurityTheme {
        Surface {
            SecurityNavGraph()
        }
    }
}
