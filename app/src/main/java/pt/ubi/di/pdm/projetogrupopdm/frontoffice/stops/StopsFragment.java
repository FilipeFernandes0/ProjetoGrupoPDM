package pt.ubi.di.pdm.projetogrupopdm.frontoffice.stops;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Paragens;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.MapRepository;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.RepoCallback;

public class StopsFragment extends Fragment {

    private MapRepository mapRepository;
    private StopsAdapter adapter;
    private TextInputEditText etSearch;
    private TextView tvEmpty;

    public StopsFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stops, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        aplicarInsetsTopo(view);

        mapRepository = new MapRepository(requireContext());
        etSearch = view.findViewById(R.id.et_search_stop);
        tvEmpty = view.findViewById(R.id.tv_stops_empty);
        RecyclerView rvStops = view.findViewById(R.id.rv_stops);

        adapter = new StopsAdapter(paragem -> {
            // TODO: Ao clicar numa paragem, abrir o BottomSheet de chegadas em tempo real
            //       ou navegar para o MapFragment centrado em (paragem.getLatitude(), paragem.getLongitude())
        });
        rvStops.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filtrar(s != null ? s.toString() : "");
                atualizarEstadoVazio();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        carregarParagens();
    }

    private void aplicarInsetsTopo(View rootView) {
        View container = rootView.findViewById(R.id.stops_content_container);
        if (container == null) return;
        int baseTop = container.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(container, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(v.getPaddingLeft(), baseTop + bars.top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
    }

    private void carregarParagens() {

        mapRepository.getStops(new RepoCallback<List<Paragens>>() {
            @Override
            public void onSuccess(List<Paragens> stops) {
                if (!isAdded()) return;
                String termoAtual = etSearch.getText() != null ? etSearch.getText().toString() : "";
                adapter.setParagens(stops, termoAtual);
                atualizarEstadoVazio();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                atualizarEstadoVazio();
            }
        });
    }

    private void atualizarEstadoVazio() {
        if (tvEmpty != null && adapter != null) {
            tvEmpty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        }
    }
}