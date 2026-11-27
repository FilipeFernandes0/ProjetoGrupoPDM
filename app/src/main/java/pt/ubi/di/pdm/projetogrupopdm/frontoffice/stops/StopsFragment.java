package pt.ubi.di.pdm.projetogrupopdm.frontoffice.stops;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.map.ArrivalsBottomSheet;

/** Paragens e transportes: linhas disponíveis e lista de paragens com pesquisa. */
public class StopsFragment extends Fragment {

    public StopsFragment() {
        // Construtor vazio obrigatório para Fragments
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stops, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Tocar na Linha UBI ou numa paragem → abre os tempos de chegada
        view.findViewById(R.id.card_line_ubi).setOnClickListener(v -> abrirTempos());

        StopsAdapter adapter = new StopsAdapter(dadosDemo(), p -> abrirTempos());
        RecyclerView rv = view.findViewById(R.id.rv_stops);
        rv.setAdapter(adapter);

        View vazio = view.findViewById(R.id.tv_stops_empty);
        TextInputEditText etPesquisa = view.findViewById(R.id.et_search_stop);
        etPesquisa.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void afterTextChanged(Editable s) {
                adapter.filtrar(s.toString());
                vazio.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void abrirTempos() {
        new ArrivalsBottomSheet().show(getChildFragmentManager(), "arrivals");
    }

    /**
     * Dados de demonstração.
     * TODO: substituir pelas paragens vindas do MapRepository / Supabase (tabela paragens).
     */
    private List<StopsAdapter.Paragem> dadosDemo() {
        String linha = getString(R.string.fo_line_ubi_name);
        List<StopsAdapter.Paragem> lista = new ArrayList<>();
        lista.add(new StopsAdapter.Paragem("Estação CP Covilhã", linha, "18 min"));
        lista.add(new StopsAdapter.Paragem("Serra Shopping", linha, "16 min"));
        lista.add(new StopsAdapter.Paragem("Praça do Município", linha, getString(R.string.fo_arrival_arriving)));
        lista.add(new StopsAdapter.Paragem("Pólo I · Reitoria da UBI", linha, "5 min"));
        lista.add(new StopsAdapter.Paragem("Faculdade de Engenharia (UBI)", linha, "12 min"));
        lista.add(new StopsAdapter.Paragem("Pólo III · Ciências da Saúde", linha, "15 min"));
        return lista;
    }
}
