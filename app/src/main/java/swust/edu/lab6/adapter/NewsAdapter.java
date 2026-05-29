package swust.edu.lab6.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

import swust.edu.lab6.R;
import swust.edu.lab6.model.News;
import swust.edu.lab6.utils.SPUtils;

public class NewsAdapter extends ListAdapter<News, NewsAdapter.NewsViewHolder> {

    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(News news);
    }

    private static final DiffUtil.ItemCallback<News> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<News>() {
                @Override
                public boolean areItemsTheSame(@NonNull News oldItem, @NonNull News newItem) {
                    return oldItem.getUrl().equals(newItem.getUrl());
                }

                @Override
                public boolean areContentsTheSame(@NonNull News oldItem, @NonNull News newItem) {
                    return oldItem.getTitle().equals(newItem.getTitle()) &&
                            oldItem.getTime().equals(newItem.getTime());
                }
            };

    public NewsAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_news, parent, false);
        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
        News news = getItem(position);

        holder.tvTitle.setText(news.getTitle());
        holder.tvCtime.setText(news.getTime() != null ? news.getTime() : "");

        boolean isCached = SPUtils.isNewsCollected(holder.itemView.getContext(), news.getUrl());
        holder.tvCached.setVisibility(isCached ? View.VISIBLE : View.GONE);

        if (isCached) {
            holder.tvTitle.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.text_secondary));
        } else {
            holder.tvTitle.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.text_primary));
        }

        if (news.getPicUrl() != null && !news.getPicUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(news.getPicUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .into(holder.ivPic);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(news);
            }
        });
    }

    static class NewsViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvCtime;
        TextView tvCached;
        ImageView ivPic;

        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvCtime = itemView.findViewById(R.id.tv_source_time);
            tvCached = itemView.findViewById(R.id.tv_cached);
            ivPic = itemView.findViewById(R.id.iv_pic);
        }
    }
}