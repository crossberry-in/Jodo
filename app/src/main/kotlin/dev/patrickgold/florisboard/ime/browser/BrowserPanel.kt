/*
 * Copyright (C) 2026 Crossberry
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at http://www.apache.org/licenses/LICENSE-2.0
 */
package dev.patrickgold.florisboard.ime.browser

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.http.SslError
import android.os.Build
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.florisboard.ime.keyboard3.LocalImeController
import dev.patrickgold.jetpref.datastore.model.collectAsState
import kotlinx.coroutines.launch

/**
 * Ephemeral browser embedded in the existing IME window. No overlay permission or Activity is used.
 * Never use this WebView as an implicit source of text for the external editor.
 */
@SuppressLint("SetJavaScriptEnabled") // Explicitly disabled below; no JS bridges are exposed.
@Composable
fun BrowserPanel() {
    val context = LocalContext.current
    val imeController = LocalImeController.current
    val prefs by FlorisPreferenceStore
    val engine by prefs.browser.searchEngine.collectAsState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val minHeight = 120.dp
    val maxHeight = (screenHeight * 0.40f).coerceAtLeast(minHeight)
    var height by remember { mutableStateOf((screenHeight * 0.28f).coerceIn(minHeight, maxHeight)) }
    val animatedHeight by animateDpAsState(height.coerceIn(minHeight, maxHeight), label = "browserHeight")
    var address by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    fun navigate() {
        val url = BrowserAddress.resolve(address, engine)
        if (url != null) {
            error = false
            webView?.loadUrl(url)
        } else {
            error = true
        }
    }

    DisposableEffect(webView) {
        val ownedView = webView
        onDispose {
            ownedView?.apply {
                stopLoading()
                loadUrl("about:blank")
                (parent as? android.view.ViewGroup)?.removeView(this)
                destroy()
            }
        }
    }

    Surface(color = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 4.dp) {
        Column {
            // Only this handle intercepts vertical drags; web content retains ordinary touch scrolling.
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .pointerInput(maxHeight, density) {
                        detectVerticalDragGestures { change, delta ->
                            change.consume()
                            with(density) { height = (height + delta.toDp()).coerceIn(minHeight, maxHeight) }
                        }
                    },
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text("━━", modifier = Modifier.padding(horizontal = 8.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it; error = false },
                    label = { Text(stringResource(R.string.browser__address)) },
                    isError = error,
                    singleLine = true,
                    modifier = Modifier.weight(1f).widthIn(min = 90.dp),
                )
                TextButton(onClick = ::navigate) { Text(stringResource(R.string.browser__go)) }
                IconButton(onClick = { imeController.browserPanelVisible.value = false }) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.browser__close))
                }
            }
            if (error) Text(stringResource(R.string.browser__invalid), color = MaterialTheme.colorScheme.error)
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(enabled = webView?.canGoBack() == true, onClick = { webView?.goBack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.browser__back))
                }
                IconButton(enabled = webView?.canGoForward() == true, onClick = { webView?.goForward() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = stringResource(R.string.browser__forward))
                }
                IconButton(onClick = { if (loading) webView?.stopLoading() else webView?.reload() }) {
                    Icon(if (loading) Icons.Default.Stop else Icons.Default.Refresh,
                        contentDescription = stringResource(if (loading) R.string.browser__stop else R.string.browser__reload))
                }
                TextButton(onClick = { address = ""; webView?.loadUrl("about:blank") }) {
                    Text(stringResource(R.string.browser__home))
                }
                // Engine choice is an existing app preference, not a remote suggestion API.
                TextButton(onClick = {
                    val engines = BrowserAddress.SearchEngine.entries
                    scope.launch { prefs.browser.searchEngine.set(engines[(engine.ordinal + 1) % engines.size]) }
                }) { Text(engine.name.replace('_', ' ')) }
            }
            if (loading) LinearProgressIndicator(
                progress = { progress / 100f }, modifier = Modifier.fillMaxWidth(),
            )
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = false
                        settings.domStorageEnabled = false
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.javaScriptCanOpenWindowsAutomatically = false
                        settings.setSupportMultipleWindows(false)
                        settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) settings.safeBrowsingEnabled = true
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                                !BrowserAddress.isSafePage(request.url.toString())

                            override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
                                handler.cancel() // Never proceed on certificate failure.
                            }

                            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                                loading = true
                                if (BrowserAddress.isSafePage(url)) address = url
                            }
                            override fun onPageFinished(view: WebView, url: String) {
                                loading = false
                            }
                            override fun onRenderProcessGone(view: WebView, detail: android.webkit.RenderProcessGoneDetail): Boolean {
                                imeController.browserPanelVisible.value = false
                                return true
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView, newProgress: Int) {
                                progress = newProgress
                            }
                        }
                        setDownloadListener { _, _, _, _, _ ->
                            android.widget.Toast.makeText(context, R.string.browser__downloads_unavailable,
                                android.widget.Toast.LENGTH_SHORT).show()
                        }
                        webView = this
                    }
                },
                modifier = Modifier.fillMaxWidth().height(animatedHeight).heightIn(min = minHeight),
            )
        }
    }
}
