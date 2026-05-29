package swust.edu.lab6.fragment;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import swust.edu.lab6.NewsDetailActivity;
import swust.edu.lab6.R;
import swust.edu.lab6.adapter.NewsAdapter;
import swust.edu.lab6.model.News;
import swust.edu.lab6.utils.SPUtils;
import swust.edu.lab6.viewmodel.NewsListViewModel;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

public class NewsListFragment extends Fragment {
    private static final String TAG = "NewsListFragment";

    private NewsListViewModel viewModel;
    private NewsAdapter newsAdapter;
    private RecyclerView rvNews;
    private ProgressBar progressBar;
    private OnJsonReceivedListener listener;
    private boolean isFirstResume = true;

    public interface OnJsonReceivedListener {
        void onJsonReceived(String json);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        Log.d(TAG, "onAttach");
        if (context instanceof OnJsonReceivedListener) {
            listener = (OnJsonReceivedListener) context;
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView");
        View view = inflater.inflate(R.layout.fragment_news_list, container, false);

        rvNews = view.findViewById(R.id.rv_news);
        progressBar = view.findViewById(R.id.progress_bar);

        rvNews.setLayoutManager(new LinearLayoutManager(getContext()));
        newsAdapter = new NewsAdapter();
        rvNews.setAdapter(newsAdapter);

        newsAdapter.setOnItemClickListener(news -> {
            Log.d(TAG, "onItemClick: url=" + news.getUrl());
            Intent intent = new Intent(getContext(), NewsDetailActivity.class);
            intent.putExtra(NewsDetailActivity.EXTRA_URL, news.getUrl());
            intent.putExtra(NewsDetailActivity.EXTRA_NEWS_ID, md5(news.getUrl()));
            intent.putExtra(NewsDetailActivity.EXTRA_TITLE, news.getTitle());
            startActivity(intent);
        });

        viewModel = new ViewModelProvider(this).get(NewsListViewModel.class);

        viewModel.getNewsList().observe(getViewLifecycleOwner(), newsList -> {
            Log.d(TAG, "newsList changed: size=" + (newsList != null ? newsList.size() : 0));
            if (newsList != null && !newsList.isEmpty()) {
                newsAdapter.submitList(newsList);
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            Log.d(TAG, "isLoading: " + isLoading);
            if (isLoading) {
                progressBar.setVisibility(View.VISIBLE);
            } else {
                progressBar.setVisibility(View.GONE);
            }
            rvNews.setVisibility(View.VISIBLE);
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Log.e(TAG, "error: " + error);
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated");
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: isFirstResume=" + isFirstResume);

        if (isFirstResume) {
            isFirstResume = false;
            try {
                if (SPUtils.hasNewsList(requireContext())) {
                    Log.d(TAG, "hasNewsList in SP");
                    progressBar.setVisibility(View.GONE);
                    rvNews.setVisibility(View.VISIBLE);
                    viewModel.loadNewsFromCache();
                } else {
                    Log.d(TAG, "noNewsList in SP, fetching...");
                    viewModel.fetchNews(10);
                }
            } catch (Exception e) {
                Log.e(TAG, "onResume error", e);
            }
        }
        
        try {
            List<News> currentList = newsAdapter.getCurrentList();
            Log.d(TAG, "currentList size=" + currentList.size());
            newsAdapter.notifyDataSetChanged();
        } catch (Exception e) {
            Log.e(TAG, "notifyDataSetChanged error", e);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    public void onDestroyView() {
        Log.d(TAG, "onDestroyView");
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        Log.d(TAG, "onDestroy");
        super.onDestroy();
    }

    @Override
    public void onDetach() {
        Log.d(TAG, "onDetach");
        listener = null;
        super.onDetach();
    }

    private String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : messageDigest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            Log.e(TAG, "md5 error", e);
            throw new RuntimeException(e);
        }
    }
}