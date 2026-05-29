package swust.edu.lab6.fragment;

import android.os.Bundle;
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
    private TextView tvCacheCount;
    private Button btnClearCache;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        tvCacheCount = view.findViewById(R.id.tv_cache_count);
        btnClearCache = view.findViewById(R.id.btn_clear_cache);

        loadCacheCount();

        btnClearCache.setOnClickListener(v -> clearCache());

        return view;
    }

    private void loadCacheCount() {
        ioExecutor.execute(() -> {
            int count = NewsDatabase.getInstance(requireContext()).newsDao().getCount();
            requireActivity().runOnUiThread(() -> {
                tvCacheCount.setText(String.format("已缓存新闻数量：%d", count));
            });
        });
    }

    private void clearCache() {
        ioExecutor.execute(() -> {
            NewsDatabase.getInstance(requireContext()).newsDao().deleteAll();
            SPUtils.clearCachedNewsIds(requireContext());

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "缓存已清理", Toast.LENGTH_SHORT).show();
                loadCacheCount();
            });
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        ioExecutor.shutdown();
    }
}