package swust.edu.lab6.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import swust.edu.lab6.R;
import swust.edu.lab6.database.NewsDatabase;
import swust.edu.lab6.utils.SPUtils;

public class SettingsFragment extends Fragment {
    private static final String TAG = "SettingsFragment";
    private TextView tvCacheCount;
    private Button btnClearCache;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();
    private boolean isFragmentActive = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView");
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        tvCacheCount = view.findViewById(R.id.tv_cache_count);
        btnClearCache = view.findViewById(R.id.btn_clear_cache);

        loadCacheCount();

        btnClearCache.setOnClickListener(v -> clearCache());

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated");
        isFragmentActive = true;
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
        isFragmentActive = true;
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    public void onDestroyView() {
        Log.d(TAG, "onDestroyView");
        isFragmentActive = false;
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        Log.d(TAG, "onDestroy");
        super.onDestroy();
    }

    private void loadCacheCount() {
        Log.d(TAG, "loadCacheCount: isFragmentActive=" + isFragmentActive);
        ioExecutor.execute(() -> {
            try {
                int count = NewsDatabase.getInstance(requireContext()).newsDao().getCount();
                Log.d(TAG, "loadCacheCount: count=" + count);
                
                if (isFragmentActive && getActivity() != null && !getActivity().isFinishing()) {
                    getActivity().runOnUiThread(() -> {
                        if (isFragmentActive && tvCacheCount != null) {
                            tvCacheCount.setText(String.format("已缓存新闻数量：%d", count));
                        }
                    });
                }
            } catch (Exception e) {
                Log.e(TAG, "loadCacheCount error", e);
            }
        });
    }

    private void clearCache() {
        Log.d(TAG, "clearCache: isFragmentActive=" + isFragmentActive);
        ioExecutor.execute(() -> {
            try {
                NewsDatabase.getInstance(requireContext()).newsDao().deleteAll();
                SPUtils.clearCachedNewsIds(requireContext());
                Log.d(TAG, "clearCache: cache cleared");

                if (isFragmentActive && getActivity() != null && !getActivity().isFinishing()) {
                    getActivity().runOnUiThread(() -> {
                        if (isFragmentActive && getContext() != null) {
                            Toast.makeText(getContext(), "缓存已清理", Toast.LENGTH_SHORT).show();
                            loadCacheCount();
                        }
                    });
                }
            } catch (Exception e) {
                Log.e(TAG, "clearCache error", e);
            }
        });
    }

    @Override
    public void onDetach() {
        Log.d(TAG, "onDetach");
        isFragmentActive = false;
        super.onDetach();
    }
}