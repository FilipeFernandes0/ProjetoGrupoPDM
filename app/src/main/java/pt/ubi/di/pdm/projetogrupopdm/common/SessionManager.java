package pt.ubi.di.pdm.projetogrupopdm.common;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public class SessionManager {
    private static final String PREF_NAME = "utransit_session_secure";
    private static final String KEY_TOKEN = "access_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_ROLE = "user_role";
    private static final String KEY_NOME = "user_nome";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_POINTS = "user_points";

    // Singleton: evita reabrir o Keystore/disco a cada chamada
    private static volatile SharedPreferences sharedPrefsInstance;
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = getInstance(context.getApplicationContext());
    }

    private static SharedPreferences getInstance(Context appCtx) {
        if (sharedPrefsInstance == null) {
            synchronized (SessionManager.class) {
                if (sharedPrefsInstance == null) {
                    sharedPrefsInstance = createEncryptedPrefs(appCtx);
                }
            }
        }
        return sharedPrefsInstance;
    }

    private static SharedPreferences createEncryptedPrefs(Context appCtx) {
        try {
            return buildEncrypted(appCtx);
        } catch (Exception e) {
            // Se a chave do Keystore corromper, limpa o ficheiro e tenta recriar uma vez
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    appCtx.deleteSharedPreferences(PREF_NAME);
                } else {
                    appCtx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().clear().commit();
                }
                return buildEncrypted(appCtx);
            } catch (Exception fallbackEx) {
                return appCtx.getSharedPreferences(PREF_NAME + "_fallback", Context.MODE_PRIVATE);
            }
        }
    }

    private static SharedPreferences buildEncrypted(Context appCtx) throws Exception {
        MasterKey masterKey = new MasterKey.Builder(appCtx)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        return EncryptedSharedPreferences.create(
                appCtx,
                PREF_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    public void saveToken(String token, String userId) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_USER_ID, userId)
                .apply();
    }

    public void saveRole(String role) {
        prefs.edit().putString(KEY_ROLE, role).apply();
    }

    public void saveEmail(String email) {
        prefs.edit().putString(KEY_EMAIL, email).apply();
    }

    public void saveProfile(String nome, String email, int points) {
        SharedPreferences.Editor e = prefs.edit().putString(KEY_NOME, nome).putInt(KEY_POINTS, points);
        if (email != null) e.putString(KEY_EMAIL, email);
        e.apply();
    }

    public void savePoints(int points) {
        prefs.edit().putInt(KEY_POINTS, points).apply();
    }

    public String getNome() {
        return prefs.getString(KEY_NOME, null);
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, null);
    }

    public int getPoints() {
        return prefs.getInt(KEY_POINTS, 0);
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getUserId() {
        return prefs.getString(KEY_USER_ID, null);
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, "cidadao");
    }

    public boolean isLoggedIn() {
        return getToken() != null && !getToken().isEmpty();
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}