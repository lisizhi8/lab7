package swust.edu.lab6.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface NewsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(NewsEntity news);

    @Delete
    void delete(NewsEntity news);

    @Query("DELETE FROM cached_news")
    void deleteAll();

    @Query("SELECT * FROM cached_news WHERE url = :url LIMIT 1")
    NewsEntity getByUrl(String url);

    @Query("SELECT COUNT(*) FROM cached_news WHERE url = :url")
    int exists(String url);

    @Query("SELECT * FROM cached_news")
    List<NewsEntity> getAll();

    @Query("SELECT COUNT(*) FROM cached_news")
    int getCount();
}