/*
 * Copyright (c) 2025. Created by Alexsander at 8/22. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly

import android.R
import android.os.Bundle
import android.view.MenuItem
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import io.alexsander.shoplistly.ui.screens.WebViewScreen

class WebViewActivity : ComponentActivity() {
    private lateinit var webView: WebView
    private lateinit var backPressedCallback: OnBackPressedCallback

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_web_view)
        val url = intent.getStringExtra("URL")
        setContent {
            url?.let {
                WebViewScreen(
                    title = "WebView",
                    url = it,
                )
            }


        }


        // Title

        /*webView = findViewById(R.id.webView)
        val url = intent.getStringExtra("URL") ?: return

        // Configuração do botão voltar
        backPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    remove() // Remove o callback
                    isEnabled = false
                    finish() // Finaliza a Activity
                }
            }
        }

        // Registra o callback
        onBackPressedDispatcher.addCallback(this, backPressedCallback)*/
    }

    // Opcional: Melhorar o tratamento de navegação
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}