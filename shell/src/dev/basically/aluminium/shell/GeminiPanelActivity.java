package dev.basically.aluminium.shell;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.RenderProcessGoneDetail;

/** Side panel: the Gemini website in a docked window on the right edge of the screen. */
public class GeminiPanelActivity extends Activity {
    static final String URL = "https://gemini.google.com/app";
    WebView web;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.gravity = Gravity.END | Gravity.TOP;
        getWindow().setAttributes(lp);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        // Google refuses sign-in from embedded WebViews that identify as one ("; wv"), so present as regular Chrome.
        s.setUserAgentString(s.getUserAgentString().replace("; wv", ""));
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
        web.setWebViewClient(new WebViewClient() {
            // A crashed or killed web renderer must not take the panel (or anything else) down with it.
            @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
                if (web == v) { setContentView(new android.view.View(GeminiPanelActivity.this)); web = null; v.destroy(); }
                recreate(); return true;
            }
        });
        if (b == null || web.restoreState(b) == null) web.loadUrl(URL);
        setContentView(web);
    }

    @Override protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); if (web != null) web.saveState(o); }
    @Override protected void onPause() { super.onPause(); CookieManager.getInstance().flush(); }
    @Override protected void onDestroy() {
        if (web != null) { web.stopLoading(); ((android.view.ViewGroup) web.getParent()).removeView(web); web.destroy(); web = null; }
        super.onDestroy();
    }
    @Override public void onBackPressed() { if (web != null && web.canGoBack()) web.goBack(); else moveTaskToBack(true); }
}
