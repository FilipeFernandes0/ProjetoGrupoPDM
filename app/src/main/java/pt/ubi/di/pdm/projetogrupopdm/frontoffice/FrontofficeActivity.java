package pt.ubi.di.pdm.projetogrupopdm.frontoffice;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.map.MapFragment;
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
            } else if (id == R.id.nav_fo_wallet) {
                mostrarFragment(new WalletFragment());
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
}