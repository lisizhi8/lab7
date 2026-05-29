package swust.edu.lab6.repository;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Response;
import swust.edu.lab6.database.NewsDatabase;
import swust.edu.lab6.database.NewsEntity;
import swust.edu.lab6.model.News;
import swust.edu.lab6.model.NewsResponse;
import swust.edu.lab6.network.NewsApi;
import swust.edu.lab6.network.RetrofitClient;
import swust.edu.lab6.utils.ApiConfig;
import swust.edu.lab6.utils.SPUtils;

public class NewsRepository {
    private static final String TAG = "NewsApp";

    private static NewsRepository instance;
    private final NewsApi newsApi;
    private final ExecutorService ioExecutor;

    private final MutableLiveData<List<News>> newsListLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private String rawJson;

    private NewsRepository(Context context) {
        newsApi = RetrofitClient.getClient().create(NewsApi.class);
        ioExecutor = Executors.newFixedThreadPool(4);
    }

    public static synchronized NewsRepository getInstance(Context context) {
        if (instance == null) {
            instance = new NewsRepository(context.getApplicationContext());
        }
        return instance;
    }

    public LiveData<List<News>> getNewsList() {
        return newsListLiveData;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public String getRawJson() {
        return rawJson;
    }

    public void loadNewsFromCache(Context context) {
        ioExecutor.execute(() -> {
            List<News> cachedList = SPUtils.getNewsList(context);
            if (cachedList != null && !cachedList.isEmpty()) {
                newsListLiveData.postValue(cachedList);
            }
        });
    }

    public void fetchNewsFromNetwork(Context context, int num) {
        isLoading.postValue(true);

        ioExecutor.execute(() -> {
            try {
                Response<NewsResponse> response = newsApi.getNews(ApiConfig.API_KEY, num).execute();

                if (response.isSuccessful() && response.body() != null) {
                    NewsResponse newsResponse = response.body();

                    if (newsResponse.getCode() == 200 && newsResponse.getResult() != null && newsResponse.getResult().getNewslist() != null) {
                        List<News> newsList = newsResponse.getResult().getNewslist();
                        SPUtils.saveNewsList(context, newsList);
                        newsListLiveData.postValue(newsList);
                        errorMessage.postValue(null);
                    } else {
                        errorMessage.postValue("获取新闻失败");
                    }
                } else {
                    errorMessage.postValue("获取新闻失败");
                }
            } catch (Exception e) {
                Log.e(TAG, "网络请求失败", e);
                errorMessage.postValue("网络错误: " + e.getMessage());
            } finally {
                isLoading.postValue(false);
            }
        });
    }

    public void fetchAndSaveNewsHtml(Context context, String url, String title) {
        ioExecutor.execute(() -> {
            try {
                okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
                okhttp3.Request request = new okhttp3.Request.Builder()
                        .url(url)
                        .build();

                okhttp3.Response response = client.newCall(request).execute();
                if (response.isSuccessful() && response.body() != null) {
                    String html = response.body().string();
                    if (html != null && html.length() > 100) {
                        NewsEntity newsEntity = new NewsEntity(url, title, html);
                        NewsDatabase.getInstance(context).newsDao().insert(newsEntity);
                        SPUtils.setNewsCollected(context, url, true);
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "获取HTML失败", e);
            }
        });
    }
}