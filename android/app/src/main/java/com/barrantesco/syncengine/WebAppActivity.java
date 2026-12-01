package com.barrantesco.syncengine;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.net.http.SslError;
import android.webkit.SslErrorHandler;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Main Android entry point. Loads the official SYNC ENGINE web application;
 * widget configuration remains a separate activity.
 */
public final class WebAppActivity extends Activity {
    private static final int MEDIA_PERMISSION = 42;
    private static final int FILE_CHOOSER_RESULT = 43;
    private WebView webView;
    private LinearLayout root;
    private ProgressBar progress;
    private TextView errorMessage;
    private PermissionRequest pendingMedia;
    private ValueCallback<Uri[]> filePathCallback;
    private boolean showingError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildView();
        loadOfficialApp();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        loadOfficialApp();
    }

    private void buildView() {
        LinearLayout root = new LinearLayout(this);
        this.root = root;
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#ECEAF8"));

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        root.addView(progress, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(3)));

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUserAgentString(settings.getUserAgentString() + " SYNCENGINE-Android");
        webView.addJavascriptInterface(new ThemeBridge(), "SyncAndroid");
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
            }

            @Override public void onPermissionRequest(PermissionRequest request) {
                if (hasMediaPermission(request)) {
                    request.grant(request.getResources());
                    return;
                }
                pendingMedia = request;
                requestPermissions(missingMediaPermissions(request), MEDIA_PERMISSION);
            }

            @Override public void onPermissionRequestCanceled(PermissionRequest request) {
                if (request == pendingMedia) pendingMedia = null;
            }

            @Override public boolean onShowFileChooser(
                    WebView view,
                    ValueCallback<Uri[]> callback,
                    FileChooserParams fileChooserParams) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                try {
                    Intent intent = fileChooserParams != null
                            ? fileChooserParams.createIntent()
                            : new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                    startActivityForResult(intent, FILE_CHOOSER_RESULT);
                    return true;
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
            }
        });
        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String scheme = request.getUrl().getScheme();
                return !("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme));
            }
            @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (!request.isForMainFrame() || error.getErrorCode() == -3) return;
                showLoadError();
            }
            @Override public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {
                if (!request.isForMainFrame() || errorResponse.getStatusCode() < 400) return;
                showLoadError();
            }
            @Override public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.cancel();
                showLoadError();
            }
        });
        root.addView(webView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        errorMessage = new TextView(this);
        errorMessage.setText("No se pudo conectar con SYNC ENGINE. Comprueba tu conexión y toca para reintentar.");
        errorMessage.setTextColor(Color.rgb(10, 26, 58));
        errorMessage.setTextSize(16);
        errorMessage.setGravity(Gravity.CENTER);
        errorMessage.setPadding(dp(24), dp(24), dp(24), dp(24));
        errorMessage.setVisibility(View.GONE);
        errorMessage.setOnClickListener(v -> loadOfficialApp());
        root.addView(errorMessage, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        if (Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                int bars = android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.displayCutout()
                        | android.view.WindowInsets.Type.ime();
                android.graphics.Insets safe = insets.getInsets(bars);
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
                return new android.view.WindowInsets.Builder(insets)
                        .setInsets(bars, android.graphics.Insets.NONE).build();
            });
        }
        setContentView(root);
    }

    private void loadOfficialApp() {
        showingError = false;
        errorMessage.setVisibility(View.GONE);
        webView.setVisibility(View.VISIBLE);
        String configured = WidgetUrls.defaultUrl(this);
        String appUrl = WidgetUrls.appUrl(configured);
        if (!WidgetUrls.isWidgetUrl(appUrl)) {
            appUrl = NetworkConfig.HTTP_BASE_URL;
        }
        String view = getIntent() == null ? null : getIntent().getStringExtra(OpenAppActivity.EXTRA_WIDGET_VIEW);
        if ("chats".equals(view) || "calls".equals(view)) {
            appUrl = Uri.parse(appUrl).buildUpon()
                    .appendQueryParameter("widgetView", view)
                    .build()
                    .toString();
        }
        webView.loadUrl(appUrl);
    }

    private void showLoadError() {
        if (showingError) return;
        showingError = true;
        if (progress != null) progress.setVisibility(View.GONE);
        if (webView != null) {
            webView.stopLoading();
            webView.setVisibility(View.GONE);
        }
        if (errorMessage != null) errorMessage.setVisibility(View.VISIBLE);
    }

    @Override protected void onStart() {
        super.onStart();
        SyncWidgetProvider.refreshAll(this);
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != MEDIA_PERMISSION || pendingMedia == null) return;
        PermissionRequest request = pendingMedia;
        pendingMedia = null;
        if (hasMediaPermission(request)) request.grant(request.getResources());
        else request.deny();
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER_RESULT && filePathCallback != null) {
            Uri[] results = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
            if (results == null && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
                results = new Uri[] { data.getData() };
            }
            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    private boolean hasMediaPermission(PermissionRequest request) {
        return missingMediaPermissions(request).length == 0;
    }

    private String[] missingMediaPermissions(PermissionRequest request) {
        List<String> missing = new ArrayList<>();
        for (String resource : request.getResources()) {
            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource)
                    && checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                missing.add(Manifest.permission.CAMERA);
            }
            if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)
                    && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                missing.add(Manifest.permission.RECORD_AUDIO);
            }
        }
        return missing.toArray(new String[0]);
    }

    @SuppressWarnings("deprecation")
    @Override public void onBackPressed() {
        if (webView != null && !showingError) {
            webView.evaluateJavascript(
                    "(typeof window.__syncHandleAndroidBack === 'function' && window.__syncHandleAndroidBack()) ? 'handled' : 'exit'",
                    result -> {
                        if ("\"handled\"".equals(result)) return;
                        if (webView != null && webView.canGoBack()) {
                            webView.goBack();
                        } else {
                            WebAppActivity.super.onBackPressed();
                        }
                    });
            return;
        }
        super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (filePathCallback != null) {
            filePathCallback.onReceiveValue(null);
            filePathCallback = null;
        }
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    private final class ThemeBridge {
        @JavascriptInterface
        public void setTheme(String theme) {
            boolean dark = "gothic-noir".equals(theme) || "aurora-plum".equals(theme);
            String surface;
            switch (theme) {
                case "gothic-noir": surface = "#1d1a1a"; break;
                case "aurora-plum": surface = "#281e33"; break;
                case "forest-sage": surface = "#f6faf5"; break;
                default: surface = "#ffffff"; break;
            }
            int color = Color.parseColor(surface);
            runOnUiThread(() -> applySystemTheme(color, dark));
        }

        @JavascriptInterface
        public void setSession(String token, String name) {
            String clean = token == null ? "" : token.trim();
            if (clean.isEmpty()) {
                clearSession();
                return;
            }
            Context app = getApplicationContext();
            boolean changed = !clean.equals(AppSettings.token(app));
            if (changed) {
                AppSettings.saveSession(app, clean, name == null ? "" : name);
                FcmRegistration.registerCurrentDevice(app);
            }
            new Thread(() -> SyncRefresher.refresh(app)).start();
        }

        @JavascriptInterface
        public void clearSession() {
            Context app = getApplicationContext();
            FcmRegistration.unregister(app);
            AppSettings.clearSession(app);
            SyncWidgetProvider.refreshAll(app);
        }

        @JavascriptInterface
        public void refreshWidget() {
            Context app = getApplicationContext();
            new Thread(() -> SyncRefresher.refresh(app)).start();
        }

        @JavascriptInterface
        public void markCallsSeen() {
            Context app = getApplicationContext();
            AppSettings.markCallsSeen(app);
            SyncWidgetProvider.refreshAll(app);
        }
    }

    private void applySystemTheme(int color, boolean dark) {
        if (root != null) root.setBackgroundColor(color);
        if (webView != null) webView.setBackgroundColor(color);
        Window window = getWindow();
        window.setStatusBarColor(color);
        window.setNavigationBarColor(color);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && window.getInsetsController() != null) {
            int appearance = dark ? 0 : android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            window.getInsetsController().setSystemBarsAppearance(appearance,
                    android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
