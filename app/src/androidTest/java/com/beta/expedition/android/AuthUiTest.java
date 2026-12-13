package com.beta.expedition.android;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.beta.expedition.android.ui.auth.LoginActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class AuthUiTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void emptyLoginShowsValidationError() {
        onView(withId(R.id.btnLogin)).perform(click());
        onView(withId(R.id.tvError))
                .check(matches(isDisplayed()))
                .check(matches(withText("Введите никнейм и пароль")));
    }

    @Test
    public void serverSettingsDialogOpensAndCloses() {
        onView(withId(R.id.btnServerSettings)).perform(click());
        onView(withText("Адрес сервера")).check(matches(isDisplayed()));
        onView(withText("Отмена")).perform(click());
    }

    @Test
    public void navigatesToRegisterAndValidatesPasswordMismatch() {
        onView(withId(R.id.btnRegister)).perform(click());
        onView(withText("Регистрация")).check(matches(isDisplayed()));

        onView(withId(R.id.etNickname)).perform(replaceText("tester"), closeSoftKeyboard());
        onView(withId(R.id.etEmail)).perform(replaceText("tester@example.com"), closeSoftKeyboard());
        onView(withId(R.id.etPassword)).perform(replaceText("pass123"), closeSoftKeyboard());
        onView(withId(R.id.etConfirmPassword)).perform(replaceText("pass456"), closeSoftKeyboard());

        onView(withId(R.id.btnSendCode)).perform(click());
        onView(withId(R.id.tvError))
                .check(matches(isDisplayed()))
                .check(matches(withText("Пароли не совпадают")));
    }
}
