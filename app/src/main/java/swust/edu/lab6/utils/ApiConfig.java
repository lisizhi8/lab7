package swust.edu.lab6.utils;

public class ApiConfig {
    public static final String BASE_URL = "https://apis.tianapi.com";
    public static final String API_KEY = "ed814118840b660e2fb22e0353ac44bb";
    
    public static final String NEWS_PATH = "/football/index";
    
    public static String getNewsUrl(int num) {
        return BASE_URL + NEWS_PATH + "?key=" + API_KEY + "&num=" + num;
    }
}
