package pt.ubi.di.pdm.projetogrupopdm.frontoffice.profile;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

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
import pt.ubi.di.pdm.projetogrupopdm.common.auth.AuthRepository;
import pt.ubi.di.pdm.projetogrupopdm.common.model.User;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.FrontofficeActivity;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.RepoCallback;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.WalletRepository;

/**
 * Perfil do cidadão: dados da sessão, estatísticas de reportes e preferências vindas da BD.
 */
public class ProfileFragment extends Fragment {

    private SessionManager sessao;
    private AuthRepository authRepository;
    private WalletRepository walletRepository;

    private TextView tvPontos;
    private TextView tvTotalReportes;
    private TextView tvValidados;
    private TextView tvPendentes;
    private TextView tvTaxaUtil;
    private LinearProgressIndicator progressTaxa;

    private MaterialSwitch switchLocalizacao;

    private boolean aCarregarPerfil = false;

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

        sessao = new SessionManager(requireContext());
        authRepository = new AuthRepository(requireContext());
        walletRepository = new WalletRepository(requireContext());

        String nome = sessao.getNome();
        String email = sessao.getEmail();

        ((TextView) view.findViewById(R.id.tv_profile_name)).setText(
                TextUtils.isEmpty(nome) ? getString(R.string.fo_profile_no_name) : nome);
        ((TextView) view.findViewById(R.id.tv_profile_email)).setText(email != null ? email : "");
        ((TextView) view.findViewById(R.id.tv_profile_initials)).setText(iniciais(nome));

        tvPontos = view.findViewById(R.id.tv_profile_points);
        tvPontos.setText(formatar(sessao.getPoints()));

        tvTotalReportes = view.findViewById(R.id.tv_profile_reports);
        tvValidados = view.findViewById(R.id.tv_stats_validated);
        tvPendentes = view.findViewById(R.id.tv_stats_pending);
        tvTaxaUtil = view.findViewById(R.id.tv_stats_rate);
        progressTaxa = view.findViewById(R.id.progress_stats_rate);

        switchLocalizacao = view.findViewById(R.id.switch_location);

        limparEstatisticasEnquantoCarrega();
        configurarSwitchLocalizacao();
        carregarPerfil();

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

    /** Vai buscar os pontos e a preferência partilhar_localizacao do perfil ao Supabase. */
    private void carregarPerfil() {
        walletRepository.getProfile(new RepoCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isAdded()) return;
                sessao.savePoints(user.getUPoints());
                tvPontos.setText(formatar(user.getUPoints()));
                switchLocalizacao.setChecked(user.isPartilharLocalizacao());
            }

            @Override
            public void onError(String message) {
                // Mantém os valores atuais em caso de falha de rede
            }
        });
    }

    private void configurarSwitchLocalizacao() {
        switchLocalizacao.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (aCarregarPerfil) return;

            authRepository.atualizarPartilharLocalizacao(isChecked, new AuthRepository.RegisterCallback() {
                @Override
                public void onSuccess() {
                    if (!isAdded()) return;
                    String msg = isChecked
                            ? "Partilha de localização ativada"
                            : "Partilha de localização desativada";
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    if (!isAdded()) return;
                    aCarregarPerfil = true;
                    switchLocalizacao.setChecked(!isChecked);
                    aCarregarPerfil = false;
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                }
            });
        });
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