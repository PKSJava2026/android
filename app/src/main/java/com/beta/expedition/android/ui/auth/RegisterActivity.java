package com.beta.expedition.android.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.beta.expedition.android.ExpeditionApp;
import com.beta.expedition.android.api.ApiClient;
import com.beta.expedition.android.databinding.ActivityRegisterBinding;
import com.beta.expedition.android.model.EmailCodeRequest;
import com.beta.expedition.android.model.RegisterRequest;
import com.beta.expedition.android.model.Role;
import com.beta.expedition.android.model.UserDto;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private ApiClient apiClient;
    private Role selectedRole = Role.CUSTOMER;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        apiClient = ExpeditionApp.getInstance().getApiClient();

        String[] roles = new String[]{Role.CUSTOMER.getLabel(), Role.CARRIER.getLabel()};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roles);
        binding.actvRole.setAdapter(adapter);
        binding.actvRole.setText(Role.CUSTOMER.getLabel(), false);
        binding.actvRole.setOnItemClickListener((parent, view, position, id) ->
                selectedRole = position == 0 ? Role.CUSTOMER : Role.CARRIER);

        binding.btnSendCode.setOnClickListener(v -> sendCode());
        binding.btnRegister.setOnClickListener(v -> submitRegister());
        binding.btnBackToLogin.setOnClickListener(v -> finish());
    }

    private void sendCode() {
        String nickname = textOf(binding.etNickname);
        String email = textOf(binding.etEmail);
        String password = textOf(binding.etPassword);
        String confirm = textOf(binding.etConfirmPassword);

        if (nickname.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("Заполните никнейм, email и пароль");
            return;
        }
        if (!password.equals(confirm)) {
            showError("Пароли не совпадают");
            return;
        }

        binding.btnSendCode.setEnabled(false);
        binding.tvError.setVisibility(View.GONE);

        apiClient.getApi().sendEmailCode(new EmailCodeRequest(email)).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                binding.btnSendCode.setEnabled(true);
                if (response.isSuccessful()) {
                    binding.layoutCodeStep.setVisibility(View.VISIBLE);
                    binding.btnRegister.setVisibility(View.VISIBLE);
                    binding.btnSendCode.setText("Отправить код повторно");
                    binding.tvStepSubtitle.setText("Шаг 2 из 2: введите 6-значный код из письма");
                    Toast.makeText(RegisterActivity.this, "Код отправлен на " + email, Toast.LENGTH_SHORT).show();
                } else {
                    showError(apiClient.extractError(response));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                binding.btnSendCode.setEnabled(true);
                showError(apiClient.extractThrowable(t));
            }
        });
    }

    private void submitRegister() {
        String nickname = textOf(binding.etNickname);
        String email = textOf(binding.etEmail);
        String password = textOf(binding.etPassword);
        String confirm = textOf(binding.etConfirmPassword);
        String code = textOf(binding.etCode);

        if (nickname.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("Заполните все поля");
            return;
        }
        if (!password.equals(confirm)) {
            showError("Пароли не совпадают");
            return;
        }
        if (code.length() != 6) {
            showError("Введите 6-значный код подтверждения");
            return;
        }

        binding.btnRegister.setEnabled(false);
        binding.tvError.setVisibility(View.GONE);

        RegisterRequest req = new RegisterRequest(nickname, email, password, selectedRole, code);
        apiClient.getApi().register(req).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                binding.btnRegister.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(RegisterActivity.this, "Регистрация успешна! Войдите в аккаунт.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    showError(apiClient.extractError(response));
                }
            }

            @Override
            public void onFailure(Call<UserDto> call, Throwable t) {
                binding.btnRegister.setEnabled(true);
                showError(apiClient.extractThrowable(t));
            }
        });
    }

    private void showError(String msg) {
        binding.tvError.setText(msg);
        binding.tvError.setVisibility(View.VISIBLE);
    }

    private static String textOf(EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
