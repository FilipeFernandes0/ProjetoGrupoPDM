package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import pt.ubi.di.pdm.projetogrupopdm.R;

/** Mockup 01 · Mapa. Liga os botões do ecrã às bottom sheets. */
public class MapFragment extends Fragment {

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

        // Botão "Tempos" → abre a lista de chegadas
        view.findViewById(R.id.btn_times).setOnClickListener(v ->
                new ArrivalsBottomSheet().show(getChildFragmentManager(), "arrivals"));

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

        // Botão redondo → mostra/esconde o carrossel de reporte rápido
        View carrossel = view.findViewById(R.id.layout_quick_report);
        view.findViewById(R.id.fab_quick_report).setOnClickListener(v ->
                carrossel.setVisibility(carrossel.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE));
    }

    private void ligarCartao(View root, int idCartao, String tipo) {
        root.findViewById(idCartao).setOnClickListener(v ->
                CreateReportBottomSheet.newInstance(tipo).show(getChildFragmentManager(), "create_report"));
    }
}
