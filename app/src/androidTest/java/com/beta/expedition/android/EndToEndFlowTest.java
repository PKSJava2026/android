package com.beta.expedition.android;

import android.view.View;

import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.NoMatchingViewException;
import androidx.test.espresso.ViewInteraction;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.beta.expedition.android.ui.auth.LoginActivity;
import com.beta.expedition.android.ui.main.MainActivity;
import com.beta.expedition.android.ui.main.Section;

import org.hamcrest.Matcher;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;

@RunWith(AndroidJUnit4.class)
public class EndToEndFlowTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Before
    public void resetSession() {
        ExpeditionApp.getInstance().getSessionManager().clearSession();
    }

    @Test
    public void fullMultiRoleEndToEndFlow() {
        // 1. Admin logs in and appoints forwarder1
        login("admin", "admin");
        waitForDisplayed(withId(R.id.bottomNav));

        openSectionViaDrawer(Section.FORWARDERS);
        waitForDisplayed(withId(R.id.fabAdd));
        onView(withId(R.id.fabAdd)).perform(click());

        onView(withId(R.id.etNickname)).perform(replaceText("forwarder1"), closeSoftKeyboard());
        onView(withId(R.id.etEmail)).perform(replaceText("forwarder1@example.com"), closeSoftKeyboard());
        onView(withId(R.id.etPassword)).perform(replaceText("pass1234"), closeSoftKeyboard());
        onView(withId(R.id.etConfirmPassword)).perform(replaceText("pass1234"), closeSoftKeyboard());
        onView(withId(R.id.btnCreate)).perform(click());

        waitForDisplayed(withText("forwarder1"));
        logoutViaProfile();

        // 2. Customer logs in and creates an order
        login("customer1", "admin");
        waitForDisplayed(withId(R.id.fabAdd));
        onView(withId(R.id.fabAdd)).perform(click());

        onView(withId(R.id.etCargo)).perform(replaceText("Электроника 10 паллет"), closeSoftKeyboard());
        onView(withId(R.id.etWeight)).perform(replaceText("1200"), closeSoftKeyboard());
        onView(withId(R.id.etVolume)).perform(replaceText("15.5"), closeSoftKeyboard());
        onView(withId(R.id.etOrigin)).perform(replaceText("Москва"), closeSoftKeyboard());
        onView(withId(R.id.etDestination)).perform(replaceText("Санкт-Петербург"), closeSoftKeyboard());
        onView(withId(R.id.etDesiredDate)).perform(click());
        onView(withText("OK")).perform(click());
        onView(withId(R.id.btnSave)).perform(scrollTo(), click());

        waitForDisplayed(withText("Электроника 10 паллет"));
        logoutViaProfile();

        // 3. Newly appointed forwarder1 logs in and offers a customer contract
        login("forwarder1", "pass1234");
        waitForDisplayed(withText("Электроника 10 паллет"));

        openSectionViaDrawer(Section.CONTRACTS);
        waitForDisplayed(withId(R.id.fabAdd));
        onView(withId(R.id.fabAdd)).perform(click());

        waitForDisplayed(withId(R.id.actvOrder));
        sleep(500);
        onView(withId(R.id.actvOrder)).perform(click());
        onView(withText(containsString("Электроника 10 паллет"))).inRoot(isPlatformPopup()).perform(click());

        onView(withId(R.id.actvCounterparty)).perform(click());
        onView(withText(containsString("customer1"))).inRoot(isPlatformPopup()).perform(click());

        onView(withId(R.id.etPrice)).perform(replaceText("85000"), closeSoftKeyboard());
        onView(withId(R.id.etTerms)).perform(replaceText("Доставка за 2 дня"), closeSoftKeyboard());
        onView(withId(R.id.etStartDate)).perform(click());
        onView(withText("OK")).perform(click());
        onView(withId(R.id.etEndDate)).perform(click());
        onView(withText("OK")).perform(click());
        onView(withId(R.id.btnSave)).perform(scrollTo(), click());

        waitForDisplayed(withText(containsString("customer1")));
        logoutViaProfile();

        // 4. Customer accepts the contract
        login("customer1", "admin");
        openSectionViaDrawer(Section.CONTRACTS);
        waitForDisplayed(withText(containsString("85 000")));
        onView(withText(containsString("85 000"))).perform(click());
        waitForDisplayed(withText("Принять договор"));
        onView(withText("Принять договор")).perform(click());
        waitForDisplayed(withText("Активен"));
        logoutViaProfile();

        // 5. Carrier submits cooperation request
        login("carrier1", "admin");
        openSectionViaDrawer(Section.COOPERATION);
        waitForDisplayed(withId(R.id.fabAdd));
        onView(withId(R.id.fabAdd)).perform(click());
        onView(withId(R.id.etVehicleInfo)).perform(replaceText("Volvo FH16 20т"), closeSoftKeyboard());
        onView(withId(R.id.etDescription)).perform(replaceText("Готов к рейсу МСК-СПБ"), closeSoftKeyboard());
        onView(withId(R.id.btnSubmit)).perform(click());
        waitForDisplayed(withText("Volvo FH16 20т"));
        logoutViaProfile();

        // 6. Admin creates carrier contract from cooperation request, marks order delivered, checks stats & DB tables
        login("admin", "admin");
        openSectionViaDrawer(Section.COOPERATION);
        waitForDisplayed(withText("Volvo FH16 20т"));
        onView(withText("Volvo FH16 20т")).perform(click());
        waitForDisplayed(withText("Оформить договор"));
        onView(withText("Оформить договор")).perform(click());

        waitForDisplayed(withId(R.id.actvOrder));
        sleep(500);
        onView(withId(R.id.actvOrder)).perform(click());
        onView(withText(containsString("Электроника 10 паллет"))).inRoot(isPlatformPopup()).perform(click());
        onView(withId(R.id.etPrice)).perform(replaceText("65000"), closeSoftKeyboard());
        onView(withId(R.id.etTerms)).perform(replaceText("Оплата по факту"), closeSoftKeyboard());
        onView(withId(R.id.etStartDate)).perform(click());
        onView(withText("OK")).perform(click());
        onView(withId(R.id.etEndDate)).perform(click());
        onView(withText("OK")).perform(click());
        onView(withId(R.id.btnSave)).perform(scrollTo(), click());
        sleep(500);
        logoutViaProfile();

        // 7. Carrier accepts carrier contract
        login("carrier1", "admin");
        openSectionViaDrawer(Section.CONTRACTS);
        waitForDisplayed(withText(containsString("65 000")));
        onView(withText(containsString("65 000"))).perform(click());
        waitForDisplayed(withText("Принять договор"));
        onView(withText("Принять договор")).perform(click());
        waitForDisplayed(withText("Активен"));
        logoutViaProfile();

        // 8. Admin transitions order CONTRACTED -> IN_TRANSIT -> DELIVERED, checks stats, DB tables & notifications
        login("admin", "admin");
        openSectionViaDrawer(Section.REQUESTS);
        waitForDisplayed(withText("Электроника 10 паллет"));
        onView(withText("Электроника 10 паллет")).perform(click());
        waitForDisplayed(withText("Изменить статус"));
        onView(withText("Изменить статус")).perform(click());
        onView(withText("В пути")).perform(click());
        onView(withText("Сохранить")).perform(click());
        waitForDisplayed(withText("В пути"));

        onView(withText("Электроника 10 паллет")).perform(click());
        waitForDisplayed(withText("Изменить статус"));
        onView(withText("Изменить статус")).perform(click());
        onView(withText("Доставлена")).perform(click());
        onView(withText("Сохранить")).perform(click());
        waitForDisplayed(withText("Доставлена"));

        openSectionViaDrawer(Section.STATISTICS);
        waitForDisplayed(withText("Всего заявок"));

        openSectionViaDrawer(Section.DATABASE_TABLES);
        waitForDisplayed(withText(containsString("Строк:")));

        openSectionViaDrawer(Section.NOTIFICATIONS);
        waitForDisplayed(withId(R.id.btnMarkAllRead));
        logoutViaProfile();

        // 9. Customer rates the delivered order
        login("customer1", "admin");
        openSectionViaDrawer(Section.RATE_ORDERS);
        waitForDisplayed(withText("Электроника 10 паллет"));
        onView(withText("Электроника 10 паллет")).perform(click());
        waitForDisplayed(withId(R.id.etComment));
        onView(withId(R.id.etComment)).perform(replaceText("Отличная доставка!"), closeSoftKeyboard());
        onView(withId(R.id.btnSubmit)).perform(click());
        waitForDisplayed(withText("Нет доставленных заявок для оценки"));
        logoutViaProfile();

        // 10. Forwarder checks My Rating
        login("forwarder1", "pass1234");
        openSectionViaDrawer(Section.MY_RATING);
        waitForDisplayed(withText("Оценок: 1"));
        logoutViaProfile();
    }

    private void login(String nickname, String password) {
        waitForDisplayed(withId(R.id.etNickname));
        onView(withId(R.id.etNickname)).perform(replaceText(nickname), closeSoftKeyboard());
        onView(withId(R.id.etPassword)).perform(replaceText(password), closeSoftKeyboard());
        onView(withId(R.id.btnLogin)).perform(click());
    }

    private void logoutViaProfile() {
        openSectionViaDrawer(Section.PROFILE);
        waitForDisplayed(withId(R.id.btnLogout));
        onView(withId(R.id.btnLogout)).perform(scrollTo(), click());
        waitForDisplayed(withId(R.id.btnLogin));
    }

    private void openSectionViaDrawer(Section section) {
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            android.app.Activity activity = getCurrentActivity();
            if (activity instanceof MainActivity main) {
                DrawerLayout drawer = main.findViewById(R.id.drawerLayout);
                if (drawer != null && drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawers();
                }
                main.openSection(section);
            }
        });
    }

    private android.app.Activity getCurrentActivity() {
        final android.app.Activity[] holder = new android.app.Activity[1];
        java.util.Collection<android.app.Activity> resumed =
                androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance()
                        .getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED);
        if (!resumed.isEmpty()) {
            holder[0] = resumed.iterator().next();
        }
        return holder[0];
    }

    private void waitForDisplayed(Matcher<View> matcher) {
        long deadline = System.currentTimeMillis() + 10_000;
        while (true) {
            try {
                ViewInteraction vi = onView(matcher);
                vi.check(matches(isDisplayed()));
                return;
            } catch (AssertionError | NoMatchingViewException e) {
                if (System.currentTimeMillis() > deadline) {
                    throw e;
                }
                sleep(250);
            }
        }
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }
}
