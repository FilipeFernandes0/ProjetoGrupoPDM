package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.wallet.WalletViewModel;

/** Mockup 01 · Mapa. Só trata do ecrã; os dados vêm do MapViewModel e do WalletViewModel. */
public class MapFragment extends Fragment {

    private MapViewModel mapViewModel;
    private WalletViewModel walletViewModel;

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

        // Âmbito da Activity: as folhas e a Carteira usam as mesmas instâncias
        mapViewModel = new ViewModelProvider(requireActivity()).get(MapViewModel.class);
        walletViewModel = new ViewModelProvider(requireActivity()).get(WalletViewModel.class);

        ligarCliques(view);
        observar(view);
    }

    // ---------- Cliques → ViewModel / folhas ----------
    private void ligarCliques(View view) {
        view.findViewById(R.id.btn_times).setOnClickListener(v ->
                new ArrivalsBottomSheet().show(getChildFragmentManager(), "arrivals"));

        view.findViewById(R.id.card_points).setOnClickListener(v -> {
            BottomNavigationView nav = requireActivity().findViewById(R.id.fo_bottom_nav);
            if (nav != null) nav.setSelectedItemId(R.id.nav_fo_wallet);
        });

        ligarCartao(view, R.id.card_report_atraso, TipoReporteUi.ATRASO);
        ligarCartao(view, R.id.card_report_lotacao, TipoReporteUi.LOTACAO);
        ligarCartao(view, R.id.card_report_inseguranca, TipoReporteUi.INSEGURANCA);
        ligarCartao(view, R.id.card_report_limpeza, TipoReporteUi.LIMPEZA);
        ligarCartao(view, R.id.card_report_conducao, TipoReporteUi.CONDUCAO);

        view.findViewById(R.id.fab_quick_report).setOnClickListener(v -> mapViewModel.alternarCarrossel());

        // TEMPORÁRIO para testar o Detalhe do alerta enquanto não há marcadores no mapa:
        // pressão longa no mapa abre o alerta 2 (Lotação esgotada).
        view.findViewById(R.id.map_container).setOnLongClickListener(v -> {
            abrirAlerta(2);
            return true;
        });
    }

    private void ligarCartao(View root, int idCartao, String tipo) {
        root.findViewById(idCartao).setOnClickListener(v ->
                CreateReportBottomSheet.newInstance(tipo).show(getChildFragmentManager(), "create_report"));
    }

    /** Chamar isto quando se tocar num marcador de alerta no mapa. */
    public void abrirAlerta(long idAlerta) {
        ReportDetailBottomSheet.newInstance(idAlerta).show(getChildFragmentManager(), "report_detail");
    }

    // ---------- ViewModels → ecrã ----------
    private void observar(View view) {
        TextView tvPontos = view.findViewById(R.id.tv_points);
        TextView tvProximo = view.findViewById(R.id.tv_points_next);
        LinearProgressIndicator progresso = view.findViewById(R.id.progress_points);
        TextView tvParagem = view.findViewById(R.id.tv_current_stop);
        View carrossel = view.findViewById(R.id.layout_quick_report);

        // Saldo vem da Carteira: assim o cartão e a Carteira mostram sempre o mesmo valor
        walletViewModel.getSaldo().observe(getViewLifecycleOwner(), saldo -> {
            tvPontos.setText(WalletViewModel.formatar(saldo));
            progresso.setProgress(Math.min(saldo, WalletViewModel.PONTOS_PROXIMO_NIVEL));
            int falta = WalletViewModel.PONTOS_PROXIMO_NIVEL - saldo;
            tvProximo.setText(falta > 0
                    ? getString(R.string.fo_points_missing, WalletViewModel.formatar(falta))
                    : getString(R.string.fo_level_reached));
        });

        mapViewModel.getParagemAtual().observe(getViewLifecycleOwner(), tvParagem::setText);

        mapViewModel.getCarrosselVisivel().observe(getViewLifecycleOwner(), visivel ->
                carrossel.setVisibility(visivel ? View.VISIBLE : View.GONE));

        // Pontos ganhos no mapa (reportar, confirmar) → vão para a Carteira
        mapViewModel.getPontosGanhos().observe(getViewLifecycleOwner(), evento -> {
            MapViewModel.Ganho g = evento.obterSeNaoTratado();
            if (g != null) walletViewModel.registarGanho(g.pontos, g.descricao);
        });

        mapViewModel.getMensagem().observe(getViewLifecycleOwner(), evento -> {
            Integer textoId = evento.obterSeNaoTratado();
            if (textoId != null) Toast.makeText(requireContext(), textoId, Toast.LENGTH_SHORT).show();
        });

        // TODO (quando houver mapa): observar mapViewModel.getAlertas() e desenhar um
        //       marcador por alerta; ao tocar num marcador chamar abrirAlerta(alerta.id).
    }
}
