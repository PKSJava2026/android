package com.beta.expedition.android.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.beta.expedition.android.model.UserDto;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class SessionManager {
    private static final String PREFS_NAME = "expedition_prefs";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_USER = "auth_user";
    private static final String KEY_BASE_URL = "server_base_url";
    public static final String DEFAULT_BASE_URL = "http://10.0.2.2:8080";

    private final SharedPreferences prefs;
    private final ObjectMapper mapper;
    private UserDto cachedUser;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.mapper = createMapper();
    }

    public static ObjectMapper createMapper() {
        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());
        om.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        om.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        om.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        return om;
    }

    public ObjectMapper getMapper() {
        return mapper;
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public void saveSession(String token, UserDto user) {
        this.cachedUser = user;
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_TOKEN, token);
        try {
            editor.putString(KEY_USER, mapper.writeValueAsString(user));
        } catch (Exception ignored) {
        }
        editor.apply();
    }

    public void updateUser(UserDto user) {
        this.cachedUser = user;
        try {
            prefs.edit().putString(KEY_USER, mapper.writeValueAsString(user)).apply();
        } catch (Exception ignored) {
        }
    }

    public UserDto getUser() {
        if (cachedUser != null) {
            return cachedUser;
        }
        String json = prefs.getString(KEY_USER, null);
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            cachedUser = mapper.readValue(json, UserDto.class);
            return cachedUser;
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isLoggedIn() {
        return getToken() != null && !getToken().isBlank();
    }

    public void clearSession() {
        cachedUser = null;
        prefs.edit().remove(KEY_TOKEN).remove(KEY_USER).apply();
    }

    public String getBaseUrl() {
        String url = prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL);
        if (url == null || url.isBlank()) {
            return DEFAULT_BASE_URL;
        }
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public void setBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            prefs.edit().remove(KEY_BASE_URL).apply();
            return;
        }
        String trimmed = baseUrl.trim();
        if (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        prefs.edit().putString(KEY_BASE_URL, trimmed).apply();
    }
}
