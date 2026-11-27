package com.mybudget.app

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {
    private lateinit var web: WebView

    companion object {
        const val BASE = "https://genuine-quokka-8759f2.netlify.app/"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(Bridge(this), "Android")
        web.loadUrl(urlFor(intent))
    }

    private fun urlFor(i: Intent?): String {
        val a = i?.getStringExtra("a")
        return if (a != null) BASE + "?a=" + a else BASE
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        web.loadUrl(urlFor(intent))
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}

class Bridge(private val c: Context) {
    @JavascriptInterface
    fun saveSummary(json: String) {
        c.getSharedPreferences("w", Context.MODE_PRIVATE).edit().putString("s", json).apply()
        val m = AppWidgetManager.getInstance(c)
        val ids = m.getAppWidgetIds(ComponentName(c, BudgetWidget::class.java))
        if (ids.isNotEmpty()) BudgetWidget.update(c, m, ids)
    }
}
