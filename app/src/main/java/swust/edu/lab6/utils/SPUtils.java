package swust.edu.lab6.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

import swust.edu.lab6.model.News;

public class SPUtils {
    private static final String SP_NAME = "news_cache";
    private static final String KEY_LIST_SIZE = "list_size";
    private static final String KEY_NEWS_PREFIX = "news_";
    private static final String KEY_TITLE = "_title";
    private static final String KEY_URL = "_url";
    private static final String KEY_TIME = "_time";
    private static final String KEY_SOURCE = "_source";
    private static final String KEY_PIC_URL = "_picUrl";
    private static final String KEY_COLLECTED_PREFIX = "collected_";

    private static SharedPreferences getSP(Context context) {
        return context.getApplicationContext().getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
    }

    public static void saveNewsList(Context context, List<News> newsList) {
        List<News> copyList = new ArrayList<>(newsList);
        
        SharedPreferences.Editor editor = getSP(context).edit();
        editor.putInt(KEY_LIST_SIZE, copyList.size());
        
        for (int i = 0; i < copyList.size(); i++) {
            News news = copyList.get(i);
            String prefix = KEY_NEWS_PREFIX + i;
            editor.putString(prefix + KEY_TITLE, news.getTitle());
            editor.putString(prefix + KEY_URL, news.getUrl());
            editor.putString(prefix + KEY_TIME, news.getTime());
            editor.putString(prefix + KEY_SOURCE, news.getSource());
            editor.putString(prefix + KEY_PIC_URL, news.getPicUrl());
        }
        
        editor.apply();
    }

    public static List<News> getNewsList(Context context) {
        List<News> newsList = new ArrayList<>();
        int size = getSP(context).getInt(KEY_LIST_SIZE, 0);
        
        for (int i = 0; i < size; i++) {
            String prefix = KEY_NEWS_PREFIX + i;
            String title = getSP(context).getString(prefix + KEY_TITLE, "");
            String url = getSP(context).getString(prefix + KEY_URL, "");
            String time = getSP(context).getString(prefix + KEY_TIME, "");
            String source = getSP(context).getString(prefix + KEY_SOURCE, "");
            String picUrl = getSP(context).getString(prefix + KEY_PIC_URL, "");
            
            if (!url.isEmpty()) {
                News news = new News();
                news.setTitle(title);
                news.setUrl(url);
                news.setTime(time);
                news.setSource(source);
                news.setPicUrl(picUrl);
                newsList.add(news);
            }
        }
        
        return newsList;
    }

    public static boolean hasNewsList(Context context) {
        return getSP(context).getInt(KEY_LIST_SIZE, 0) > 0;
    }

    public static void clearNewsList(Context context) {
        getSP(context).edit().remove(KEY_LIST_SIZE).apply();
        for (int i = 0; i < 100; i++) {
            String prefix = KEY_NEWS_PREFIX + i;
            getSP(context).edit().remove(prefix + KEY_TITLE).apply();
            getSP(context).edit().remove(prefix + KEY_URL).apply();
            getSP(context).edit().remove(prefix + KEY_TIME).apply();
            getSP(context).edit().remove(prefix + KEY_SOURCE).apply();
            getSP(context).edit().remove(prefix + KEY_PIC_URL).apply();
        }
    }

    public static void clearCachedNewsIds(Context context) {
        SharedPreferences.Editor editor = getSP(context).edit();
        for (String key : getSP(context).getAll().keySet()) {
            if (key.startsWith(KEY_COLLECTED_PREFIX)) {
                editor.remove(key);
            }
        }
        editor.apply();
    }

    public static void setNewsCollected(Context context, String url, boolean collected) {
        getSP(context).edit().putBoolean(KEY_COLLECTED_PREFIX + url.hashCode(), collected).apply();
    }

    public static boolean isNewsCollected(Context context, String url) {
        return getSP(context).getBoolean(KEY_COLLECTED_PREFIX + url.hashCode(), false);
    }
}