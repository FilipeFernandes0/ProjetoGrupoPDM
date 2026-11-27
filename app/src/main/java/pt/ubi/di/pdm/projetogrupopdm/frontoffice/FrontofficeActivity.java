package pt.ubi.di.pdm.projetogrupopdm.frontoffice;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.common.SessionManager;
import pt.ubi.di.pdm.projetogrupopdm.common.auth.LoginActivity;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.map.MapFragment;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.profile.ProfileFragment;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.stops.StopsFragment;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.wallet.WalletFragment;

public class FrontofficeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_frontoffice);

        // Margem para a barra de estado (topo). O fundo fica para a BottomNavigationView,
        // que já trata sozinha da barra de navegação do sistema.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        BottomNavigationView bottomNav = findViewById(R.id.fo_bottom_nav);

        // Ao abrir pela primeira vez, mostra o Mapa
        if (savedInstanceState == null) {
            mostrarFragment(new MapFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_fo_map) {
                mostrarFragment(new MapFragment());
                return true;
            } else if (id == R.id.nav_fo_stops) {
                mostrarFragment(new StopsFragment());
                return true;
            } else if (id == R.id.nav_fo_wallet) {
                mostrarFragment(new WalletFragment());
                return true;
            } else if (id == R.id.nav_fo_profile) {
                mostrarFragment(new ProfileFragment());
                return true;
            }
            return false;
        });
    }

    private void mostrarFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fo_fragment_container, fragment)
                .commit();
    }

    /** Pergunta se quer mesmo sair; se sim, apaga a sessão e volta ao login. */
    public void confirmarLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.fo_logout_title)
                .setMessage(R.string.fo_logout_message)
                .setNegativeButton(R.string.fo_cancel, null)
                .setPositiveButton(R.string.fo_logout, (d, w) -> {
                    new SessionManager(this).clearSession();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }
}
