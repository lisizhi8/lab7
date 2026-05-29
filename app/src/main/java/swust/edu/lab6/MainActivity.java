package swust.edu.lab6;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.os.Bundle;
import android.view.MenuItem;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import swust.edu.lab6.fragment.NewsListFragment;
import swust.edu.lab6.fragment.RawJsonFragment;
import swust.edu.lab6.fragment.SettingsFragment;

public class MainActivity extends AppCompatActivity implements 
        NewsListFragment.OnJsonReceivedListener, RawJsonFragment.JsonProvider {

    private String rawJson;
    private FragmentManager fragmentManager;
    private NewsListFragment newsListFragment;
    private RawJsonFragment rawJsonFragment;
    private SettingsFragment settingsFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fragmentManager = getSupportFragmentManager();
        newsListFragment = new NewsListFragment();
        rawJsonFragment = new RawJsonFragment();
        settingsFragment = new SettingsFragment();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnNavigationItemSelectedListener(this::onNavigationItemSelected);

        loadFragment(newsListFragment);
    }

    private boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.nav_news) {
            loadFragment(newsListFragment);
            return true;
        } else if (itemId == R.id.nav_raw_json) {
            loadFragment(rawJsonFragment);
            return true;
        } else if (itemId == R.id.nav_settings) {
            loadFragment(settingsFragment);
            return true;
        }
        return false;
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    @Override
    public void onJsonReceived(String json) {
        this.rawJson = json;
    }

    @Override
    public String getRawJson() {
        return rawJson;
    }
}
