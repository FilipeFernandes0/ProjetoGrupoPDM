package pt.ubi.di.pdm.projetogrupopdm.frontoffice.profile;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.NumberFormat;
import java.util.Locale;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.common.SessionManager;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.FrontofficeActivity;

/**
 * Perfil do cidadão: dados da sessão, estatísticas de reportes e preferências vindas da BD.
 */
public class ProfileFragment extends Fragment {

    private TextView tvTotalReportes;
    private TextView tvValidados;
    private TextView tvPendentes;
    private TextView tvTaxaUtil;
    private LinearProgressIndicator progressTaxa;

    private MaterialSwitch switchLocalizacao;
    private MaterialSwitch switchNotificacoes;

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

        aplicarInsetsTopo(view);

        SessionManager sessao = new SessionManager(requireContext());
        String nome = sessao.getNome();
        String email = sessao.getEmail();

        ((TextView) view.findViewById(R.id.tv_profile_name)).setText(
                TextUtils.isEmpty(nome) ? getString(R.string.fo_profile_no_name) : nome);
        ((TextView) view.findViewById(R.id.tv_profile_email)).setText(email != null ? email : "");
        ((TextView) view.findViewById(R.id.tv_profile_initials)).setText(iniciais(nome));
        ((TextView) view.findViewById(R.id.tv_profile_points)).setText(formatar(sessao.getPoints()));

        tvTotalReportes = view.findViewById(R.id.tv_profile_reports);
        tvValidados = view.findViewById(R.id.tv_stats_validated);
        tvPendentes = view.findViewById(R.id.tv_stats_pending);
        tvTaxaUtil = view.findViewById(R.id.tv_stats_rate);
        progressTaxa = view.findViewById(R.id.progress_stats_rate);

        switchLocalizacao = view.findViewById(R.id.switch_location);
        switchNotificacoes = view.findViewById(R.id.switch_notifications);

        // Estado inicial neutro enquanto a BD responde
        limparEstatisticasEnquantoCarrega();
        configurarSwitches();
        carregarPerfilEEstatisticas();

        view.findViewById(R.id.btn_profile_logout).setOnClickListener(v ->
                ((FrontofficeActivity) requireActivity()).confirmarLogout());
    }

    private void aplicarInsetsTopo(View rootView) {
        View header = rootView.findViewById(R.id.profile_header);
        if (header == null) return;
        int baseTop = header.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(header, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(v.getPaddingLeft(), baseTop + bars.top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
    }

    private void limparEstatisticasEnquantoCarrega() {
        tvTotalReportes.setText("—");
        tvValidados.setText("—");
        tvPendentes.setText("—");
        tvTaxaUtil.setText("—");
        progressTaxa.setProgress(0);
    }

    /** Vai buscar os reportes e preferências reais do utilizador ao Supabase. */
    private void carregarPerfilEEstatisticas() {
        // TODO: Ligar ao ProfileRepository / Supabase:
        //       1. Consultar tabela 'reports' filtrada por user_id == sessao.getUserId():
        //          - total = lista.size()
        //          - validados = contagem com estado validado/resolvido
        //          - pendentes = contagem com estado pendente/em análise
        //          -> chamar atualizarEstatisticasReportes(total, validados, pendentes);
        //       2. Consultar 'profiles' para preencher switchLocalizacao.setChecked(profile.isPartilharLocalizacao())
    }

    /** Atualiza os contadores e a barra de taxa útil com dados reais vindos da BD. */
    public void atualizarEstatisticasReportes(int total, int validados, int pendentes) {
        tvTotalReportes.setText(formatar(total));
        tvValidados.setText(formatar(validados));
        tvPendentes.setText(formatar(pendentes));

        int taxa = total > 0 ? Math.round((validados * 100f) / total) : 0;
        tvTaxaUtil.setText(taxa + "%");
        progressTaxa.setProgress(taxa);
    }

    private void configurarSwitches() {
        switchLocalizacao.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!buttonView.isPressed()) return;
            // TODO: Atualizar coluna 'partilhar_localizacao' na tabela 'profiles' do Supabase
        });

        switchNotificacoes.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!buttonView.isPressed()) return;
            // TODO: Guardar preferência de notificações (SessionManager / Supabase)
        });
    }

    private String formatar(int valor) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-PT")).format(valor);
    }

    private String iniciais(String nome) {
        if (TextUtils.isEmpty(nome)) return "?";
        String[] partes = nome.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        sb.append(partes[0].charAt(0));
        if (partes.length > 1) sb.append(partes[partes.length - 1].charAt(0));
        return sb.toString().toUpperCase(Locale.ROOT);
    }
}