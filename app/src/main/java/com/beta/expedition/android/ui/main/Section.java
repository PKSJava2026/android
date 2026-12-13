package com.beta.expedition.android.ui.main;

import androidx.annotation.DrawableRes;

import com.beta.expedition.android.R;
import com.beta.expedition.android.model.Role;

import java.util.ArrayList;
import java.util.List;

public enum Section {
    REQUESTS("Заявки", R.drawable.ic_orders),
    CONTRACTS("Договоры", R.drawable.ic_contracts),
    COOPERATION("Сотрудничество", R.drawable.ic_cooperation),
    NOTIFICATIONS("Уведомления", R.drawable.ic_notifications),
    RATE_ORDERS("Оценка услуг", R.drawable.ic_star),
    MY_RATING("Мой рейтинг", R.drawable.ic_star),
    STATISTICS("Статистика", R.drawable.ic_stats),
    FORWARDERS("Экспедиторы", R.drawable.ic_forwarders),
    DATABASE_TABLES("Таблицы БД", R.drawable.ic_database),
    PROFILE("Профиль", R.drawable.ic_profile);

    private final String title;
    private final int iconRes;

    Section(String title, @DrawableRes int iconRes) {
        this.title = title;
        this.iconRes = iconRes;
    }

    public String getTitle() {
        return title;
    }

    @DrawableRes
    public int getIconRes() {
        return iconRes;
    }

    public static List<Section> sectionsForRole(Role role) {
        List<Section> list = new ArrayList<>();
        if (role == null) {
            return list;
        }
        switch (role) {
            case CUSTOMER -> {
                list.add(REQUESTS);
                list.add(CONTRACTS);
                list.add(NOTIFICATIONS);
                list.add(RATE_ORDERS);
                list.add(PROFILE);
            }
            case CARRIER -> {
                list.add(CONTRACTS);
                list.add(COOPERATION);
                list.add(NOTIFICATIONS);
                list.add(MY_RATING);
                list.add(PROFILE);
            }
            case FORWARDER -> {
                list.add(REQUESTS);
                list.add(CONTRACTS);
                list.add(COOPERATION);
                list.add(NOTIFICATIONS);
                list.add(RATE_ORDERS);
                list.add(MY_RATING);
                list.add(STATISTICS);
                list.add(DATABASE_TABLES);
                list.add(PROFILE);
            }
            case ADMIN -> {
                list.add(REQUESTS);
                list.add(CONTRACTS);
                list.add(COOPERATION);
                list.add(NOTIFICATIONS);
                list.add(RATE_ORDERS);
                list.add(MY_RATING);
                list.add(STATISTICS);
                list.add(FORWARDERS);
                list.add(DATABASE_TABLES);
                list.add(PROFILE);
            }
        }
        return list;
    }

    public static List<Section> bottomTabsForRole(Role role) {
        List<Section> all = sectionsForRole(role);
        return all.size() <= 4 ? all : all.subList(0, 4);
    }
}
