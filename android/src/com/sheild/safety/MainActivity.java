package com.sheild.safety;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.util.Locale;

/**
 * تطبيق SHEILD: يعرض نسخة الموقع المضمّنة داخل التطبيق (تعمل بدون إنترنت)،
 * ويفتح روابط واتساب والروابط الخارجية في تطبيقاتها.
 */
public class MainActivity extends Activity {

    private static final String ASSET_PREFIX = "file:///android_asset/";
    private static final String HOME = ASSET_PREFIX + "www/index.html";

    // داخل التطبيق: window.open يتحول لرابط عادي، فيلتقطه التطبيق ويفتح واتساب
    private static final String JS_WINDOW_OPEN =
            "window.open=function(u){window.location.href=u;return {};};";

    // زر الرجوع: يغلق نافذة الخدمة أو القائمة أولاً، وإلا يخرج من التطبيق
    private static final String JS_BACK =
            "(function(){"
            + "var m=document.getElementById('serviceModal');"
            + "if(m&&m.classList.contains('active')){closeModal();return 'handled';}"
            + "var n=document.getElementById('navLinks');"
            + "if(n&&n.classList.contains('open')){setMenu(false);return 'handled';}"
            + "return 'none';})()";

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.WHITE);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setSupportMultipleWindows(false);
        settings.setAllowFileAccess(false);   // ملفات التطبيق (android_asset) تبقى متاحة
        settings.setAllowContentAccess(false);

        webView.setWebViewClient(new AppWebViewClient());
        setContentView(webView);

        if (savedInstanceState == null || webView.restoreState(savedInstanceState) == null) {
            webView.loadUrl(HOME);
        }
    }

    private class AppWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            if (url.startsWith(ASSET_PREFIX)) {
                return false; // صفحات التطبيق نفسه
            }
            openExternal(url);
            return true;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            view.evaluateJavascript(JS_WINDOW_OPEN, null);
        }
    }

    void openExternal(String url) {
        Uri uri = Uri.parse(url);
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        boolean web = scheme.equals("https") || scheme.equals("http");
        if (!web && !scheme.equals("mailto") && !scheme.equals("tel") && !scheme.equals("whatsapp")) {
            return; // تجاهل أي نوع رابط غير متوقع
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        if (web) {
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
        }
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "لا يوجد تطبيق لفتح هذا الرابط", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onBackPressed() {
        if (webView == null) {
            exitApp();
            return;
        }
        webView.evaluateJavascript(JS_BACK, new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String value) {
                if (!"\"handled\"".equals(value)) {
                    exitApp();
                }
            }
        });
    }

    void exitApp() {
        super.onBackPressed();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }

    @Override
    protected void onPause() {
        if (webView != null) webView.onPause();
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) webView.saveState(outState);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
