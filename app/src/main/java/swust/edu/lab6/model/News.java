package swust.edu.lab6.model;

import com.google.gson.annotations.SerializedName;

public class News {
    private String title;
    
    @SerializedName("description")
    private String content;
    
    private String source;
    
    @SerializedName("ctime")
    private String time;
    
    @SerializedName("picUrl")
    private String picUrl;
    
    private String url;

    public News() {}

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getPicUrl() {
        return picUrl;
    }

    public void setPicUrl(String picUrl) {
        this.picUrl = picUrl;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
