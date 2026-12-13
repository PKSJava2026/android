package com.beta.expedition.android.api;

import com.beta.expedition.android.data.SessionManager;
import com.beta.expedition.android.model.ApiError;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

public class ApiClient {
    private final SessionManager sessionManager;
    private Runnable onUnauthorizedListener;
    private String currentBaseUrl;
    private ExpeditionApi api;

    public ApiClient(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
        rebuild();
    }

    public void setOnUnauthorizedListener(Runnable listener) {
        this.onUnauthorizedListener = listener;
    }

    public synchronized ExpeditionApi getApi() {
        String configured = sessionManager.getBaseUrl();
        if (api == null || !configured.equals(currentBaseUrl)) {
            rebuild();
        }
        return api;
    }

    public synchronized void rebuild() {
        currentBaseUrl = sessionManager.getBaseUrl();

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BASIC);

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    Request original = chain.request();
                    Request.Builder builder = original.newBuilder();
                    String token = sessionManager.getToken();
                    if (token != null && !token.isBlank()) {
                        builder.header("Authorization", "Bearer " + token);
                    }
                    okhttp3.Response response = chain.proceed(builder.build());
                    if (response.code() == 401 && !original.url().encodedPath().startsWith("/api/auth/")) {
                        sessionManager.clearSession();
                        if (onUnauthorizedListener != null) {
                            onUnauthorizedListener.run();
                        }
                    }
                    return response;
                })
                .addInterceptor(logging)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(currentBaseUrl + "/")
                .client(client)
                .addConverterFactory(JacksonConverterFactory.create(sessionManager.getMapper()))
                .build();

        api = retrofit.create(ExpeditionApi.class);
    }

    public String extractError(Response<?> response) {
        if (response == null) {
            return "Неизвестная ошибка сети";
        }
        try (ResponseBody errorBody = response.errorBody()) {
            if (errorBody != null) {
                String raw = errorBody.string();
                if (!raw.isBlank()) {
                    try {
                        ApiError parsed = sessionManager.getMapper().readValue(raw, ApiError.class);
                        if (parsed != null && parsed.message() != null && !parsed.message().isBlank()) {
                            return parsed.message();
                        }
                    } catch (Exception ignored) {
                        return raw;
                    }
                }
            }
        } catch (IOException ignored) {
        }
        return "Ошибка сервера: HTTP " + response.code();
    }

    public String extractThrowable(Throwable t) {
        if (t == null) {
            return "Ошибка подключения";
        }
        String msg = t.getLocalizedMessage();
        return (msg == null || msg.isBlank()) ? "Не удалось подключиться к серверу" : msg;
    }
}
