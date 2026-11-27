package pt.ubi.di.pdm.projetogrupopdm.frontoffice.profile;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.text.NumberFormat;
import java.util.Locale;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.common.SessionManager;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.FrontofficeActivity;

/**
 * Perfil do cidadão: mostra o nome, o email e os U-Points da conta com sessão iniciada.
 * Uma conta acabada de criar começa com tudo a 0.
 * TODO: contar os reportes e inquéritos do utilizador no Supabase;
 *       gravar os interruptores (ex.: partilhar_localizacao).
 */
public class ProfileFragment extends Fragment {

    public ProfileFragment() {
        // Construtor vazio obrigatório para Fragments
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SessionManager sessao = new SessionManager(requireContext());
        String nome = sessao.getNome();
        String email = sessao.getEmail();

        ((TextView) view.findViewById(R.id.tv_profile_name)).setText(
                TextUtils.isEmpty(nome) ? getString(R.string.fo_profile_no_name) : nome);
        ((TextView) view.findViewById(R.id.tv_profile_email)).setText(email != null ? email : "");
        ((TextView) view.findViewById(R.id.tv_profile_initials)).setText(iniciais(nome));
        ((TextView) view.findViewById(R.id.tv_profile_points)).setText(
                NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-PT")).format(sessao.getPoints()));

        // Ainda não há contagens no Supabase → conta nova = 0
        ((TextView) view.findViewById(R.id.tv_profile_reports)).setText("0");
        ((TextView) view.findViewById(R.id.tv_profile_surveys)).setText("0");

        view.findViewById(R.id.btn_profile_logout).setOnClickListener(v ->
                ((FrontofficeActivity) requireActivity()).confirmarLogout());
    }

    /** "Gustavo Silva" → "GS"; "Gustavo" → "G"; sem nome → "?". */
    private String iniciais(String nome) {
        if (TextUtils.isEmpty(nome)) return "?";
        String[] partes = nome.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        sb.append(partes[0].charAt(0));
        if (partes.length > 1) sb.append(partes[partes.length - 1].charAt(0));
        return sb.toString().toUpperCase(Locale.ROOT);
    }
}
