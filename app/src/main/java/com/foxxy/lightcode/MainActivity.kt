package com.foxxy.lightcode

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.os.LocaleListCompat
import com.foxxy.lightcode.di.LocalAppContainer
import com.foxxy.lightcode.presentation.navigation.LightCodeRoot

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("id"))
        }
        enableEdgeToEdge()
        val container = (application as LightCodeApplication).container
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                LightCodeRoot()
            }
        }
    }
}
