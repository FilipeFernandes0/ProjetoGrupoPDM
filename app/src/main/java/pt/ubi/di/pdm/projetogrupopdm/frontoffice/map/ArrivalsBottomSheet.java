package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;

import pt.ubi.di.pdm.projetogrupopdm.R;

/** Mockup 02 · Chegadas estimadas. Dados vindos do MapViewModel. */
public class ArrivalsBottomSheet extends BottomSheetDialogFragment {

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottomsheet_fo_arrivals, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MapViewModel viewModel = new ViewModelProvider(requireActivity()).get(MapViewModel.class);

        view.findViewById(R.id.btn_close).setOnClickListener(v -> dismiss());

        ArrivalsAdapter adapter = new ArrivalsAdapter(new ArrayList<>());
        RecyclerView rv = view.findViewById(R.id.rv_arrivals);
        rv.setAdapter(adapter);

        View aviso = view.findViewById(R.id.layout_delay_notice);

        viewModel.getChegadas().observe(getViewLifecycleOwner(), adapter::setItens);
        viewModel.getHaAtraso().observe(getViewLifecycleOwner(), atraso ->
                aviso.setVisibility(atraso ? View.VISIBLE : View.GONE));
    }
}
