package swust.edu.lab6.fragment;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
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

public class NewsListFragment extends Fragment {
    private static final String TAG = "NewsApp";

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
        if (context instanceof OnJsonReceivedListener) {
            listener = (OnJsonReceivedListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_news_list, container, false);

        rvNews = view.findViewById(R.id.rv_news);
        progressBar = view.findViewById(R.id.progress_bar);

        rvNews.setLayoutManager(new LinearLayoutManager(getContext()));
        newsAdapter = new NewsAdapter();
        rvNews.setAdapter(newsAdapter);

        newsAdapter.setOnItemClickListener(news -> {
            Intent intent = new Intent(getContext(), NewsDetailActivity.class);
            intent.putExtra(NewsDetailActivity.EXTRA_URL, news.getUrl());
            intent.putExtra(NewsDetailActivity.EXTRA_NEWS_ID, md5(news.getUrl()));
            intent.putExtra(NewsDetailActivity.EXTRA_TITLE, news.getTitle());
            startActivity(intent);
        });

        viewModel = new ViewModelProvider(this).get(NewsListViewModel.class);

        viewModel.getNewsList().observe(getViewLifecycleOwner(), newsList -> {
            if (newsList != null && !newsList.isEmpty()) {
                newsAdapter.submitList(newsList);
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading) {
                progressBar.setVisibility(View.VISIBLE);
            } else {
                progressBar.setVisibility(View.GONE);
            }
            rvNews.setVisibility(View.VISIBLE);
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (isFirstResume) {
            isFirstResume = false;
            if (SPUtils.hasNewsList(requireContext())) {
                progressBar.setVisibility(View.GONE);
                rvNews.setVisibility(View.VISIBLE);
                viewModel.loadNewsFromCache();
            } else {
                viewModel.fetchNews(10);
            }
        }
        newsAdapter.notifyDataSetChanged();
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
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }
}