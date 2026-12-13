package com.beta.expedition.android.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.beta.expedition.android.ExpeditionApp;
import com.beta.expedition.android.api.ApiClient;
import com.beta.expedition.android.data.SessionManager;
import com.beta.expedition.android.databinding.ActivityLoginBinding;
import com.beta.expedition.android.model.LoginRequest;
import com.beta.expedition.android.model.LoginResponse;
import com.beta.expedition.android.ui.main.MainActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private SessionManager sessionManager;
    private ApiClient apiClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = ExpeditionApp.getInstance().getSessionManager();
        apiClient = ExpeditionApp.getInstance().getApiClient();

        if (sessionManager.isLoggedIn() && sessionManager.getUser() != null) {
            openMain();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        binding.btnRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        binding.btnServerSettings.setOnClickListener(v -> showServerDialog());
    }

    private void attemptLogin() {
        String nickname = textOf(binding.etNickname);
        String password = textOf(binding.etPassword);

        if (nickname.isEmpty() || password.isEmpty()) {
            showError("Введите никнейм и пароль");
            return;
        }

        setLoading(true);
        apiClient.getApi().login(new LoginRequest(nickname, password)).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse body = response.body();
                    sessionManager.saveSession(body.token(), body.user());
                    openMain();
                } else {
                    showError(apiClient.extractError(response));
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                setLoading(false);
                showError(apiClient.extractThrowable(t));
            }
        });
    }

    private void showServerDialog() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(sessionManager.getBaseUrl());
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad / 2, pad, pad / 2);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Адрес сервера")
                .setMessage("Для эмулятора используйте http://10.0.2.2:8080, для устройства — IP компьютера в локальной сети.")
                .setView(input)
                .setPositiveButton("Сохранить", (d, w) -> {
                    String url = input.getText().toString().trim();
                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                        Toast.makeText(this, "URL должен начинаться с http:// или https://", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    sessionManager.setBaseUrl(url);
                    apiClient.rebuild();
                    Toast.makeText(this, "Сохранено: " + sessionManager.getBaseUrl(), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void openMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean loading) {
        binding.btnLogin.setEnabled(!loading);
        binding.btnLogin.setText(loading ? "Вход..." : "Войти");
        if (loading) {
            binding.tvError.setVisibility(View.GONE);
        }
    }

    private void showError(String msg) {
        binding.tvError.setText(msg);
        binding.tvError.setVisibility(View.VISIBLE);
    }

    private static String textOf(EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
