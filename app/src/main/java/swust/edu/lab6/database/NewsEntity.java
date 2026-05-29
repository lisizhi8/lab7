package swust.edu.lab6.database;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "cached_news")
public class NewsEntity {
    @PrimaryKey
    @NonNull
    private String url;

    private String title;

    private String contentHtml;

    private long updateTime;

    public NewsEntity() {
    }

    @Ignore
    public NewsEntity(@NonNull String url, String title, String contentHtml) {
        this.url = url;
        this.title = title;
        this.contentHtml = contentHtml;
        this.updateTime = System.currentTimeMillis();
    }

    @NonNull
    public String getUrl() {
        return url;
    }

    public void setUrl(@NonNull String url) {
        this.url = url;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContentHtml() {
        return contentHtml;
    }

    public void setContentHtml(String contentHtml) {
        this.contentHtml = contentHtml;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }
}