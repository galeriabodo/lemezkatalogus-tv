package hu.lemezkatalogus.tv;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.KeyEvent;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * Lemezkatalógus for Google TV: opens the online Lemezkatalógus page full screen.
 * The page itself switches to its TV layout and handles the remote's arrows and OK;
 * this app adds the Back button, keeps the claude.ai sign-in, and shows a retry screen when offline.
 */
public class MainActivity extends Activity {

    static final String PAGE = "https://claude.ai/artifact/MoUQ33F942QEwp6vt1FaYu";

    // Moves keyboard focus into the catalogue (the largest frame on the claude.ai page),
    // so the remote's arrows reach the list straight away.
    static final String FOCUS_CATALOGUE =
        "(function f(n){var b=null,a=0;document.querySelectorAll('iframe').forEach(function(i){"
        + "var r=i.getBoundingClientRect(),s=r.width*r.height;if(s>a){a=s;b=i;}});"
        + "if(b&&a>0){b.focus();}else if(n<30){setTimeout(function(){f(n+1);},500);}})(0);";

    private WebView web;
    private boolean offline;
    private boolean historyCleared;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(15, 18, 23));
        web.setFocusable(true);
        web.setFocusableInTouchMode(true);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        // "AndroidTV" tells the page to start in its TV layout.
        s.setUserAgentString(s.getUserAgentString() + " AndroidTV LemezkatalogusTV/1");

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(web, true);

        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return false; // sign-in and the page itself stay inside the app
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) showOffline();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (offline) return;
                // After signing in, Back should not lead back to the sign-in pages.
                if (url != null && url.startsWith(PAGE) && !historyCleared) {
                    view.clearHistory();
                    historyCleared = true;
                }
                view.requestFocus();
                view.evaluateJavascript(FOCUS_CATALOGUE, null);
            }
        });

        setContentView(web);
        if (state != null && web.restoreState(state) != null) return;
        web.loadUrl(PAGE);
        web.requestFocus();
    }

    private void showOffline() {
        offline = true;
        String html = "<!DOCTYPE html><html lang=\"hu\"><head><meta charset=\"utf-8\">"
            + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"></head>"
            + "<body style=\"margin:0;height:100vh;display:flex;align-items:center;justify-content:center;"
            + "background:#0f1217;color:#e9ecf2;font:24px/1.5 Georgia,serif;text-align:center\">"
            + "<div style=\"max-width:34em;padding:2em\"><h1 style=\"font-size:36px;margin:0 0 .5em\">"
            + "Nem érem el a Lemezkatalógust</h1>"
            + "<p>Ellenőrizd a tévé internetkapcsolatát, majd nyomd meg az OK gombot az újrapróbáláshoz.</p>"
            + "</div></body></html>";
        web.loadDataWithBaseURL(null, html, "text/html", "utf-8", null);
    }

    private void retry() {
        offline = false;
        historyCleared = false;
        web.loadUrl(PAGE);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int code = e.getKeyCode();
        boolean ok = code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER;
        if (offline && ok) {
            if (e.getAction() == KeyEvent.ACTION_UP) retry();
            return true;
        }
        // Back steps back inside the catalogue (one folder up) while there is somewhere to go.
        if (code == KeyEvent.KEYCODE_BACK && !offline && web.canGoBack()) {
            if (e.getAction() == KeyEvent.ACTION_UP) web.goBack();
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    @Override
    protected void onPause() {
        CookieManager.getInstance().flush(); // keep the sign-in
        web.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
