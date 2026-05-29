package swust.edu.lab6.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONObject;

import swust.edu.lab6.R;

public class RawJsonFragment extends Fragment {
    private TextView tvJson;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_raw_json, container, false);
        tvJson = view.findViewById(R.id.tv_json);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateJsonDisplay();
    }

    private void updateJsonDisplay() {
        if (getActivity() instanceof JsonProvider) {
            String rawJson = ((JsonProvider) getActivity()).getRawJson();
            if (rawJson != null && !rawJson.isEmpty()) {
                String formattedJson = formatJson(rawJson);
                tvJson.setText(formattedJson);
            } else {
                tvJson.setText("暂无数据，请先切换到新闻列表获取数据");
            }
        }
    }

    private String formatJson(String rawJson) {
        try {
            JSONObject jsonObject = new JSONObject(rawJson);
            return jsonObject.toString(2);
        } catch (Exception e) {
            return rawJson;
        }
    }

    public interface JsonProvider {
        String getRawJson();
    }
}
