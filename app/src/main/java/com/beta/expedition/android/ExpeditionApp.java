package com.beta.expedition.android;

import android.app.Application;

import com.beta.expedition.android.api.ApiClient;
import com.beta.expedition.android.data.SessionManager;

public class ExpeditionApp extends Application {
    private static ExpeditionApp instance;
    private SessionManager sessionManager;
    private ApiClient apiClient;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        sessionManager = new SessionManager(this);
        apiClient = new ApiClient(sessionManager);
    }

    public static ExpeditionApp getInstance() {
        return instance;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }
}
