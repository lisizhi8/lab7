package swust.edu.lab6.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import swust.edu.lab6.model.News;
import swust.edu.lab6.repository.NewsRepository;

public class NewsListViewModel extends AndroidViewModel {
    private final NewsRepository repository;

    public NewsListViewModel(@NonNull Application application) {
        super(application);
        repository = NewsRepository.getInstance(application);
    }

    public LiveData<List<News>> getNewsList() {
        return repository.getNewsList();
    }

    public LiveData<Boolean> getIsLoading() {
        return repository.getIsLoading();
    }

    public LiveData<String> getErrorMessage() {
        return repository.getErrorMessage();
    }

    public String getRawJson() {
        return repository.getRawJson();
    }

    public void loadNewsFromCache() {
        repository.loadNewsFromCache(getApplication());
    }

    public void fetchNews(int num) {
        repository.fetchNewsFromNetwork(getApplication(), num);
    }

    public void fetchAndSaveNewsHtml(String url, String title) {
        repository.fetchAndSaveNewsHtml(getApplication(), url, title);
    }
}