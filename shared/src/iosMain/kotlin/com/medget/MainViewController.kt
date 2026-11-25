package com.medget

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** Entry point used by the SwiftUI host in iosApp. */
fun MainViewController(): UIViewController = ComposeUIViewController { MedgetApp() }
