package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.NumberFormat;
import java.util.Locale;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.common.SessionManager;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.FrontofficeActivity;

/** Mockup 01 · Mapa. Liga os botões do ecrã às bottom sheets. */
public class MapFragment extends Fragment {

    private static final int PONTOS_PROXIMO_NIVEL = 1500;
    private static final long DURACAO_ANIMACAO = 250;

    public MapFragment() {
        // Construtor vazio obrigatório para Fragments
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mostrarPontos(view);

        // Botão "Tempos" → abre a lista de chegadas
        view.findViewById(R.id.btn_times).setOnClickListener(v ->
                new ArrivalsBottomSheet().show(getChildFragmentManager(), "arrivals"));

        // Botão de sair → pede confirmação e volta ao login
        view.findViewById(R.id.btn_logout).setOnClickListener(v ->
                ((FrontofficeActivity) requireActivity()).confirmarLogout());

        // Cartão dos pontos → salta para o separador Carteira
        view.findViewById(R.id.card_points).setOnClickListener(v -> {
            BottomNavigationView nav = requireActivity().findViewById(R.id.fo_bottom_nav);
            if (nav != null) nav.setSelectedItemId(R.id.nav_fo_wallet);
        });

        // Os 5 cartões do carrossel → abrem o reporte já com o tipo escolhido
        ligarCartao(view, R.id.card_report_atraso, CreateReportBottomSheet.TIPO_ATRASO);
        ligarCartao(view, R.id.card_report_lotacao, CreateReportBottomSheet.TIPO_LOTACAO);
        ligarCartao(view, R.id.card_report_inseguranca, CreateReportBottomSheet.TIPO_INSEGURANCA);
        ligarCartao(view, R.id.card_report_limpeza, CreateReportBottomSheet.TIPO_LIMPEZA);
        ligarCartao(view, R.id.card_report_conducao, CreateReportBottomSheet.TIPO_CONDUCAO);

        configurarReporteRapido(view);
    }

    /**
     * Botão do raio → o carrossel desce e sai do ecrã, e o botão desce junto com ele.
     * Ao tocar outra vez, os dois sobem. O botão está no fundo (marginBottom 16dp)
     * e é empurrado para cima pela altura do carrossel quando este está aberto.
     */
    private void configurarReporteRapido(View view) {
        View carrossel = view.findViewById(R.id.layout_quick_report);
        View fab = view.findViewById(R.id.fab_quick_report);

        // Posição inicial: carrossel aberto, botão por cima dele
        carrossel.post(() -> fab.setTranslationY(-carrossel.getHeight()));

        fab.setOnClickListener(v -> {
            float altura = carrossel.getHeight();
            if (carrossel.getVisibility() == View.VISIBLE) {
                // Fechar: os dois descem
                carrossel.animate().translationY(altura).setDuration(DURACAO_ANIMACAO)
                        .withEndAction(() -> carrossel.setVisibility(View.INVISIBLE)).start();
                fab.animate().translationY(0).setDuration(DURACAO_ANIMACAO).start();
            } else {
                // Abrir: os dois sobem
                carrossel.setVisibility(View.VISIBLE);
                carrossel.animate().translationY(0).setDuration(DURACAO_ANIMACAO).withEndAction(null).start();
                fab.animate().translationY(-altura).setDuration(DURACAO_ANIMACAO).start();
            }
        });
    }

    /** Mostra os U-Points da conta (uma conta nova começa com 0). */
    private void mostrarPontos(View view) {
        int pontos = new SessionManager(requireContext()).getPoints();
        NumberFormat fmt = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-PT"));

        ((TextView) view.findViewById(R.id.tv_points)).setText(fmt.format(pontos));
        ((LinearProgressIndicator) view.findViewById(R.id.progress_points))
                .setProgress(Math.min(pontos, PONTOS_PROXIMO_NIVEL));

        int falta = PONTOS_PROXIMO_NIVEL - pontos;
        ((TextView) view.findViewById(R.id.tv_points_next)).setText(falta > 0
                ? getString(R.string.fo_points_missing, fmt.format(falta))
                : getString(R.string.fo_level_reached));
    }

    private void ligarCartao(View root, int idCartao, String tipo) {
        root.findViewById(idCartao).setOnClickListener(v ->
                CreateReportBottomSheet.newInstance(tipo).show(getChildFragmentManager(), "create_report"));
    }
}
