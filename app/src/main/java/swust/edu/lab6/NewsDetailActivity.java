package swust.edu.lab6;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import swust.edu.lab6.database.NewsDatabase;
import swust.edu.lab6.database.NewsEntity;
import swust.edu.lab6.utils.SPUtils;

public class NewsDetailActivity extends AppCompatActivity {
    private static final String TAG = "NewsApp";

    public static final String EXTRA_URL = "extra_url";
    public static final String EXTRA_NEWS_ID = "extra_news_id";
    public static final String EXTRA_TITLE = "extra_title";

    private WebView webView;
    private ProgressBar progressBar;
    private String url;
    private String title;
    private boolean isDestroyed = false;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_news_detail);

        progressBar = findViewById(R.id.progress_bar);
        View btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        url = getIntent().getStringExtra(EXTRA_URL);
        title = getIntent().getStringExtra(EXTRA_TITLE);

        if (url == null || url.isEmpty()) {
            Toast.makeText(this, "无效的新闻链接", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupWebView();
        loadNewsDetail();
    }

    private void setupWebView() {
        webView = new WebView(getApplicationContext());
        webView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        
        webSettings.setLoadsImagesAutomatically(true);
        webSettings.setBlockNetworkImage(false);
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
        webSettings.setDatabaseEnabled(true);
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }

        webView.setWebViewClient(new NewsWebViewClient());
    }

    private void loadNewsDetail() {
        progressBar.setVisibility(View.VISIBLE);

        ioExecutor.execute(() -> {
            NewsEntity cachedNews = NewsDatabase.getInstance(this).newsDao().getByUrl(url);

            runOnUiThread(() -> {
                ViewGroup container = findViewById(R.id.webview_container);
                container.addView(webView);

                if (cachedNews != null && cachedNews.getContentHtml() != null && cachedNews.getContentHtml().length() > 100) {
                    progressBar.setVisibility(View.GONE);
                    webView.loadDataWithBaseURL(getBaseUrl(url), cachedNews.getContentHtml(), "text/html", "UTF-8", null);
                } else {
                    loadAndCacheFromNetwork();
                }
            });
        });
    }

    private void loadAndCacheFromNetwork() {
        ioExecutor.execute(() -> {
            try {
                okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
                okhttp3.Request request = new okhttp3.Request.Builder()
                        .url(url)
                        .build();

                okhttp3.Response response = client.newCall(request).execute();
                if (response.isSuccessful() && response.body() != null) {
                    final String html = response.body().string();
                    
                    if (html != null && html.length() > 100) {
                        NewsEntity newsEntity = new NewsEntity(url, title, html);
                        NewsDatabase.getInstance(this).newsDao().insert(newsEntity);
                        SPUtils.setNewsCollected(this, url, true);
                        
                        runOnUiThread(() -> {
                            progressBar.setVisibility(View.GONE);
                            webView.loadDataWithBaseURL(getBaseUrl(url), html, "text/html", "UTF-8", null);
                        });
                    } else {
                        runOnUiThread(() -> {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(this, "无法加载新闻内容", Toast.LENGTH_SHORT).show();
                        });
                    }
                } else {
                    runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "网络请求失败", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "加载失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private String getBaseUrl(String fullUrl) {
        if (fullUrl == null || fullUrl.isEmpty()) {
            return null;
        }
        try {
            java.net.URL url = new java.net.URL(fullUrl);
            return url.getProtocol() + "://" + url.getHost();
        } catch (Exception e) {
            return null;
        }
    }

    private class NewsWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            return false;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            if (progressBar != null) {
                progressBar.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (!isDestroyed && webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        isDestroyed = true;
        ioExecutor.shutdown();

        if (webView != null) {
            ViewGroup parent = (ViewGroup) webView.getParent();
            if (parent != null) {
                parent.removeView(webView);
            }

            webView.stopLoading();
            webView.setWebViewClient(null);
            webView.destroy();
            webView = null;
        }

        super.onDestroy();
    }
}