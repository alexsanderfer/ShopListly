/*
 * Copyright (c) 2025. Created by Alexsander at 8/22. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.ui.screens

import android.graphics.Bitmap
import android.util.Log
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import io.alexsander.shoplistly.R
import kotlinx.coroutines.launch

@Composable
fun WebViewScreen(title: String, url: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val webView = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
            loadUrl(url)
            settings.useWideViewPort
            settings.loadWithOverviewMode
            settings.allowContentAccess = true
            settings.domStorageEnabled = true
        }


    }

    var titleWeb by remember { mutableStateOf(title) }
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
            titleWeb = view?.title ?: title; Log.i("TAG", view?.title ?: title)
        }
    }

    fun closeWebView() {
        scope.launch {
            webView.destroy()
        }
    }

    var backEnabled by remember { mutableStateOf(false) }
    //var webView: WebView? = null


    Scaffold(
        modifier = Modifier
    ) { it ->
        Column(
            modifier = Modifier
                .padding(it)
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                /* IconButton(onClick = {
                     object : WebViewClient() {
                         override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                             backEnabled = view.canGoBack()
                         }
                     }
                     Toast.makeText(context, "VOCÊ APERTOU O BOTÃO DE VOLTAR", Toast.LENGTH_SHORT).show()
                 }) {
                     Icon(
                         painter = painterResource(R.drawable.ic_arrow_circle_left),
                         contentDescription = null
                     )
                 }*/
                Text(
                    text = titleWeb,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center

                )
                IconButton(onClick = {
                    webView.reload()
                }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.refresh),
                        contentDescription = null
                    )
                }
            }

            var webView: WebView? = null

            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .fillMaxHeight(),
                factory = { context ->
                    WebView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(
                                view: WebView,
                                url: String?,
                                favicon: Bitmap?
                            ) {
                                backEnabled = view.canGoBack()
                            }
                        }
                        settings.javaScriptEnabled = true

                        loadUrl(url)
                        webView = this


                    }
                }, update = {
                    webView = it
                })

            BackHandler(enabled = backEnabled) {
                webView?.goBack()
            }

        }
    }

}