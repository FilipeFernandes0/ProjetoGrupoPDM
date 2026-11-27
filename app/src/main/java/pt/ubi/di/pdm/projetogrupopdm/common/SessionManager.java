package pt.ubi.di.pdm.projetogrupopdm.common;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "utransit_session";
    private static final String KEY_TOKEN = "access_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_ROLE = "user_role";
    private static final String KEY_NOME = "user_nome";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_POINTS = "user_points";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveToken(String token, String userId) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_USER_ID, userId)
                .apply();
    }

    public void saveRole(String role) {
        prefs.edit()
                .putString(KEY_ROLE, role)
                .apply();
    }

    public void saveEmail(String email) {
        prefs.edit().putString(KEY_EMAIL, email).apply();
    }

    /** Dados do perfil (tabela users) para mostrar no Perfil, Mapa e Carteira. */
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

    /** Uma conta nova começa com 0 U-Points. */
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