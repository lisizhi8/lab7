package swust.edu.lab6.datasource.remote;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.List;

import swust.edu.lab6.model.News;
import swust.edu.lab6.model.NewsResponse;
import swust.edu.lab6.model.Result;
import swust.edu.lab6.utils.ApiConfig;
import swust.edu.lab6.utils.HttpUtils;

public class NewsRemoteDataSource {
    private static NewsRemoteDataSource instance;
    private final Gson gson;

    private NewsRemoteDataSource() {
        gson = new Gson();
    }

    public static synchronized NewsRemoteDataSource getInstance() {
        if (instance == null) {
            instance = new NewsRemoteDataSource();
        }
        return instance;
    }

    public List<News> fetchNews(int num) throws IOException {
        String url = ApiConfig.getNewsUrl(num);
        String response = HttpUtils.get(url);
        NewsResponse newsResponse = gson.fromJson(response, NewsResponse.class);
        if (newsResponse.getCode() == 200) {
            Result result = newsResponse.getResult();
            if (result == null) {
                throw new IOException("API returned null result");
            }
            List<News> newslist = result.getNewslist();
            if (newslist == null) {
                throw new IOException("API returned null newslist");
            }
            return newslist;
        } else {
            throw new IOException("API error: " + newsResponse.getMsg());
        }
    }

    public String fetchNewsRawJson(int num) throws IOException {
        String url = ApiConfig.getNewsUrl(num);
        return HttpUtils.get(url);
    }
}
