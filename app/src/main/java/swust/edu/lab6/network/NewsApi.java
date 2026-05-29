package swust.edu.lab6.network;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;
import swust.edu.lab6.model.NewsResponse;

public interface NewsApi {
    @GET("football/index")
    Call<NewsResponse> getNews(@Query("key") String key, @Query("num") int num);
}