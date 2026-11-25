package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetogrupopdm.R;

/** Mockup 02 · Chegadas estimadas. */
public class ArrivalsBottomSheet extends BottomSheetDialogFragment {

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottomsheet_fo_arrivals, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btn_close).setOnClickListener(v -> dismiss());

        RecyclerView rv = view.findViewById(R.id.rv_arrivals);
        rv.setAdapter(new ArrivalsAdapter(dadosDemo()));
    }

    /**
     * Dados de demonstração.
     * TODO: substituir pelos tempos vindos do MapRepository / Supabase.
     */
    private List<ArrivalsAdapter.Chegada> dadosDemo() {
        List<ArrivalsAdapter.Chegada> lista = new ArrayList<>();
        lista.add(ArrivalsAdapter.Chegada.passou("Estação CP Covilhã"));
        lista.add(ArrivalsAdapter.Chegada.passou("Serra Shopping"));
        lista.add(new ArrivalsAdapter.Chegada("Praça do Município", "17:34", "17:34", "A chegar"));
        lista.add(new ArrivalsAdapter.Chegada("Pólo I · Reitoria da UBI", "17:37", "17:37", "5 min"));
        lista.add(new ArrivalsAdapter.Chegada("Faculdade de Engenharia (UBI)", "17:40", "17:44", "12 min"));
        lista.add(new ArrivalsAdapter.Chegada("Pólo III · Ciências da Saúde", "17:43", "17:47", "15 min"));
        return lista;
    }
}
