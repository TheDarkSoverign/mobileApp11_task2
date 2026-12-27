package com.example.mobileapp11_task2;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ProgressBar;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class MainActivity extends AppCompatActivity {

    private WebView myWebView;
    private EditText editUrl;
    private ProgressBar progressBar;

    private static final String START_PAGE_HTML =
            "<!DOCTYPE html><html><head><meta charset='utf-8'>" +
                    "<meta name='viewport' content='width=device-width, initial-scale=1'>" +
                    "<style>" +
                    "body { font-family: sans-serif; background: linear-gradient(135deg, #1e3c72, #2a5298); color: white; text-align: center; padding: 30px 16px; margin: 0; min-height: 100vh; box-sizing: border-box; }" +
                    "h1 { font-size: 28px; margin-bottom: 8px; }" +
                    "p { opacity: 0.85; margin-bottom: 30px; font-size: 14px; }" +
                    ".grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; max-width: 400px; margin: 0 auto; }" +
                    ".card { background: rgba(255,255,255,0.15); border-radius: 14px; padding: 20px 10px; text-decoration: none; color: white; font-weight: bold; font-size: 16px; display: block; backdrop-filter: blur(5px); }" +
                    ".card:active { background: rgba(255,255,255,0.3); }" +
                    "</style></head><body>" +
                    "<h1>Мой Браузер</h1>" +
                    "<p>Экспресс-панель быстрого доступа</p>" +
                    "<div class='grid'>" +
                    "<a class='card' href='https://ya.ru'>Яндекс</a>" +
                    "<a class='card' href='https://vk.com'>ВКонтакте</a>" +
                    "<a class='card' href='https://fa.ru'>ФинУниверситет</a>" +
                    "<a class='card' href='https://wikipedia.org'>Википедия</a>" +
                    "</div></body></html>";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        myWebView = findViewById(R.id.webView);
        editUrl = findViewById(R.id.editUrl);
        progressBar = findViewById(R.id.progressBar);

        WebSettings settings = myWebView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        myWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (url == null || url.equals("about:blank") || url.startsWith("data:")) {
                    editUrl.setText("");
                } else if (url.contains("ya.ru/search") && url.contains("text=")) {
                    String searchQuery = android.net.Uri.parse(url).getQueryParameter("text");
                    if (searchQuery != null) {
                        editUrl.setText(searchQuery);
                    } else {
                        editUrl.setText(url);
                    }
                } else {
                    editUrl.setText(url);
                }
            }
        });


        myWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }
        });

        editUrl.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_GO) {
                onSearchClick(v);
                return true;
            }
            return false;
        });

        loadHomePage();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (myWebView.canGoBack()) {
                    myWebView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void loadHomePage() {
        myWebView.loadDataWithBaseURL(null, START_PAGE_HTML, "text/html", "UTF-8", null);
        editUrl.setText("");
    }

    public void onHomeClick(View view) {
        loadHomePage();
    }

    public void onSearchClick(View view) {
        String query = editUrl.getText().toString().trim();
        if (query.isEmpty()) {
            return;
        }

        if (query.startsWith("http://") || query.startsWith("https://")) {
            myWebView.loadUrl(query);
        } else if (query.contains(".") && !query.contains(" ")) {
            myWebView.loadUrl("https://" + query);
        } else {
            try {
                String encodedQuery = URLEncoder.encode(query, "UTF-8");
                myWebView.loadUrl("https://ya.ru/search/?text=" + encodedQuery);
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        }
    }

    public void onBackClick(View view) {
        if (myWebView.canGoBack()) {
            myWebView.goBack();
        }
    }

    public void onForwardClick(View view) {
        if (myWebView.canGoForward()) {
            myWebView.goForward();
        }
    }

    public void onRefreshClick(View view) {
        myWebView.reload();
    }
}
