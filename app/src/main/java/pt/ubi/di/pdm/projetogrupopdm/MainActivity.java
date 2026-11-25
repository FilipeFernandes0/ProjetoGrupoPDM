package pt.ubi.di.pdm.projetogrupopdm;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import pt.ubi.di.pdm.projetogrupopdm.backoffice.BackofficeActivity;
import pt.ubi.di.pdm.projetogrupopdm.common.SessionManager;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.FrontofficeActivity;

/**
 * Ecrã "encaminhador": não mostra nada, só decide para onde ir
 * conforme o perfil (câmara → Backoffice, cidadão → Frontoffice).
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager sessionManager = new SessionManager(this);

        String role = getIntent().getStringExtra("USER_ROLE");
        if (role == null) {
            role = sessionManager.getRole();
        }

        Class<?> destino = "camara".equalsIgnoreCase(role)
                ? BackofficeActivity.class
                : FrontofficeActivity.class;

        Intent intent = new Intent(this, destino);
        intent.putExtra("USER_ROLE", role);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}