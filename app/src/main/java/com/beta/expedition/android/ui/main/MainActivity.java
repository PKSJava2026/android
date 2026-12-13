package com.beta.expedition.android.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.beta.expedition.android.ExpeditionApp;
import com.beta.expedition.android.R;
import com.beta.expedition.android.api.ApiClient;
import com.beta.expedition.android.data.SessionManager;
import com.beta.expedition.android.databinding.ActivityMainBinding;
import com.beta.expedition.android.model.Role;
import com.beta.expedition.android.model.UnreadCountResponse;
import com.beta.expedition.android.model.UserDto;
import com.beta.expedition.android.ui.auth.LoginActivity;
import com.beta.expedition.android.ui.contracts.ContractsFragment;
import com.beta.expedition.android.ui.cooperation.CooperationFragment;
import com.beta.expedition.android.ui.forwarders.ForwardersFragment;
import com.beta.expedition.android.ui.notifications.NotificationsFragment;
import com.beta.expedition.android.ui.orders.OrdersFragment;
import com.beta.expedition.android.ui.profile.ProfileFragment;
import com.beta.expedition.android.ui.ratings.MyRatingFragment;
import com.beta.expedition.android.ui.ratings.RateOrdersFragment;
import com.beta.expedition.android.ui.statistics.StatisticsFragment;
import com.beta.expedition.android.ui.tables.DatabaseTablesFragment;
import com.google.android.material.badge.BadgeDrawable;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private SessionManager sessionManager;
    private ApiClient apiClient;
    private Section currentSection;
    private List<Section> allowedSections;
    private List<Section> bottomTabs;

    private final Handler pollHandler = new Handler(Looper.getMainLooper());
    private final Runnable pollRunnable = new Runnable() {
        @Override
        public void run() {
            refreshUnreadCount();
            pollHandler.postDelayed(this, 30_000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = ExpeditionApp.getInstance().getSessionManager();
        apiClient = ExpeditionApp.getInstance().getApiClient();

        if (!sessionManager.isLoggedIn() || sessionManager.getUser() == null) {
            redirectToLogin();
            return;
        }

        apiClient.setOnUnauthorizedListener(() -> runOnUiThread(this::redirectToLogin));

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            binding.toolbar.setPadding(bars.left, bars.top, bars.right, 0);
            binding.bottomNav.setPadding(bars.left, 0, bars.right, bars.bottom);
            binding.navigationView.setPadding(0, bars.top, 0, bars.bottom);
            return windowInsets;
        });

        UserDto user = sessionManager.getUser();
        setupNavigation(user);

        binding.toolbar.setNavigationOnClickListener(v ->
                binding.drawerLayout.openDrawer(GravityCompat.START));

        binding.btnDrawerLogout.setOnClickListener(v -> logout());

        if (savedInstanceState == null && !allowedSections.isEmpty()) {
            openSection(allowedSections.get(0));
        }

        validateCurrentUser();
    }

    @Override
    protected void onResume() {
        super.onResume();
        pollHandler.removeCallbacks(pollRunnable);
        pollHandler.post(pollRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        pollHandler.removeCallbacks(pollRunnable);
    }

    private void setupNavigation(UserDto user) {
        Role role = user.role();
        allowedSections = Section.sectionsForRole(role);
        bottomTabs = Section.bottomTabsForRole(role);

        View header = binding.navigationView.getHeaderView(0);
        TextView tvAvatar = header.findViewById(R.id.tvAvatar);
        TextView tvNickname = header.findViewById(R.id.tvUserNickname);
        TextView tvRole = header.findViewById(R.id.tvUserRole);

        String nick = user.nickname() != null && !user.nickname().isEmpty() ? user.nickname() : "?";
        tvAvatar.setText(nick.substring(0, 1).toUpperCase(Locale.ROOT));
        tvNickname.setText(nick);
        tvRole.setText(role != null ? role.getLabel() : "");

        Menu drawerMenu = binding.navigationView.getMenu();
        drawerMenu.clear();
        for (Section s : allowedSections) {
            MenuItem item = drawerMenu.add(Menu.NONE, s.ordinal(), Menu.NONE, s.getTitle());
            item.setIcon(s.getIconRes());
            item.setCheckable(true);
        }

        binding.navigationView.setNavigationItemSelectedListener(item -> {
            Section selected = Section.values()[item.getItemId()];
            openSection(selected);
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        Menu bottomMenu = binding.bottomNav.getMenu();
        bottomMenu.clear();
        for (Section s : bottomTabs) {
            MenuItem item = bottomMenu.add(Menu.NONE, s.ordinal(), Menu.NONE, s.getTitle());
            item.setIcon(s.getIconRes());
        }

        binding.bottomNav.setOnItemSelectedListener(item -> {
            Section selected = Section.values()[item.getItemId()];
            if (selected != currentSection) {
                openSection(selected);
            }
            return true;
        });
    }

    public void openSection(Section section) {
        currentSection = section;
        binding.toolbar.setTitle(section.getTitle());

        Menu drawerMenu = binding.navigationView.getMenu();
        for (int i = 0; i < drawerMenu.size(); i++) {
            MenuItem mi = drawerMenu.getItem(i);
            mi.setChecked(mi.getItemId() == section.ordinal());
        }

        if (bottomTabs.contains(section)) {
            binding.bottomNav.getMenu().findItem(section.ordinal()).setChecked(true);
        }

        Fragment fragment = createFragment(section);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    private Fragment createFragment(Section section) {
        return switch (section) {
            case REQUESTS -> new OrdersFragment();
            case CONTRACTS -> new ContractsFragment();
            case COOPERATION -> new CooperationFragment();
            case NOTIFICATIONS -> new NotificationsFragment();
            case RATE_ORDERS -> new RateOrdersFragment();
            case MY_RATING -> new MyRatingFragment();
            case STATISTICS -> new StatisticsFragment();
            case FORWARDERS -> new ForwardersFragment();
            case DATABASE_TABLES -> new DatabaseTablesFragment();
            case PROFILE -> new ProfileFragment();
        };
    }

    public void refreshUnreadCount() {
        apiClient.getApi().getUnreadCount().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<UnreadCountResponse> call, Response<UnreadCountResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    updateNotificationBadge(response.body().count());
                }
            }

            @Override
            public void onFailure(Call<UnreadCountResponse> call, Throwable t) {
            }
        });
    }

    private void updateNotificationBadge(long count) {
        if (binding == null) {
            return;
        }
        if (bottomTabs.contains(Section.NOTIFICATIONS)) {
            int itemId = Section.NOTIFICATIONS.ordinal();
            if (count > 0) {
                BadgeDrawable badge = binding.bottomNav.getOrCreateBadge(itemId);
                badge.setVisible(true);
                badge.setNumber((int) Math.min(count, 99));
                badge.setBackgroundColor(getColor(R.color.danger));
                badge.setBadgeTextColor(getColor(R.color.bg_white));
            } else {
                binding.bottomNav.removeBadge(itemId);
            }
        }
    }

    private void validateCurrentUser() {
        apiClient.getApi().me().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    sessionManager.updateUser(response.body());
                }
            }

            @Override
            public void onFailure(Call<UserDto> call, Throwable t) {
            }
        });
    }

    public void logout() {
        sessionManager.clearSession();
        redirectToLogin();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
