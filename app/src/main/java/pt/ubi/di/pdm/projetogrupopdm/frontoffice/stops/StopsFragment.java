package pt.ubi.di.pdm.projetogrupopdm.frontoffice.stops;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.map.ArrivalsBottomSheet;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.map.MapFragment;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Linha;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.LinhaParagem;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Paragens;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.MapRepository;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.RepoCallback;

public class StopsFragment extends Fragment {

    private MapRepository mapRepository;
    private StopsAdapter adapter;
    private TextInputEditText etSearch;
    private TextView tvEmpty;
    private View sectionTransports;
    private LinearLayout llLinesContainer;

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
        sectionTransports = view.findViewById(R.id.section_transports);
        llLinesContainer = view.findViewById(R.id.ll_lines_container);
        RecyclerView rvStops = view.findViewById(R.id.rv_stops);

        adapter = new StopsAdapter(paragem -> {
            ArrivalsBottomSheet sheet = ArrivalsBottomSheet.newInstance(paragem.getId(), paragem.getNome());
            sheet.show(getChildFragmentManager(), "arrivals_sheet");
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

        carregarLinhas();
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

    private void carregarLinhas() {
        mapRepository.getLines(new RepoCallback<List<Linha>>() {
            @Override
            public void onSuccess(List<Linha> linhas) {
                if (!isAdded() || linhas == null || linhas.isEmpty()) return;

                sectionTransports.setVisibility(View.VISIBLE);
                llLinesContainer.removeAllViews();

                for (Linha linha : linhas) {
                    llLinesContainer.addView(criarCartaoLinha(linha));
                }
            }

            @Override
            public void onError(String message) {
            }
        });
    }

    private View criarCartaoLinha(Linha linha) {
        float d = getResources().getDisplayMetrics().density;
        String corHex = (linha.getCor() != null && !linha.getCor().isEmpty()) ? linha.getCor() : "#047857";
        int corLinha = Color.parseColor(corHex);

        MaterialCardView card = new MaterialCardView(requireContext());
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = (int) (10 * d);
        card.setLayoutParams(cardLp);
        card.setRadius(18 * d);
        card.setCardElevation(0);
        card.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.fo_surface));
        card.setStrokeColor(ContextCompat.getColor(requireContext(), R.color.fo_border));
        card.setStrokeWidth((int) (1 * d));

        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int) (14 * d), (int) (14 * d), (int) (14 * d), (int) (14 * d));

        ImageView icon = new ImageView(requireContext());
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams((int) (42 * d), (int) (42 * d));
        icon.setLayoutParams(iconLp);
        icon.setBackgroundResource(R.drawable.bg_fo_circle_navy);
        icon.setBackgroundTintList(ColorStateList.valueOf(corLinha));
        icon.setPadding((int) (10 * d), (int) (10 * d), (int) (10 * d), (int) (10 * d));
        icon.setImageResource(R.drawable.ic_fo_bus);
        icon.setImageTintList(ColorStateList.valueOf(Color.WHITE));
        row.addView(icon);

        LinearLayout info = new LinearLayout(requireContext());
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        infoLp.setMarginStart((int) (12 * d));
        info.setLayoutParams(infoLp);
        info.setOrientation(LinearLayout.VERTICAL);

        TextView tvTitle = new TextView(requireContext());
        tvTitle.setText("Linha " + linha.getCodigo());
        tvTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.fo_text));
        tvTitle.setTextSize(15f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        info.addView(tvTitle);

        TextView tvRoute = new TextView(requireContext());
        tvRoute.setText(linha.getNome());
        tvRoute.setTextColor(ContextCompat.getColor(requireContext(), R.color.fo_text_secondary));
        tvRoute.setTextSize(12f);
        info.addView(tvRoute);

        row.addView(info);

        TextView badge = new TextView(requireContext());
        badge.setText("Ver mapa");
        badge.setBackgroundResource(R.drawable.bg_fo_pill_emerald);
        badge.setPadding((int) (10 * d), (int) (4 * d), (int) (10 * d), (int) (4 * d));
        badge.setTextColor(ContextCompat.getColor(requireContext(), R.color.fo_emerald_dark));
        badge.setTextSize(11f);
        badge.setTypeface(null, Typeface.BOLD);
        row.addView(badge);

        card.addView(row);
        card.setOnClickListener(v -> {
            MapFragment.abrirComLinha(linha);
            BottomNavigationView nav = requireActivity().findViewById(R.id.fo_bottom_nav);
            if (nav != null) {
                nav.setSelectedItemId(R.id.nav_fo_map);
            }
        });
        return card;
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

        mapRepository.getAllStopLines(new RepoCallback<List<LinhaParagem>>() {
            @Override
            public void onSuccess(List<LinhaParagem> ligacoes) {
                if (!isAdded()) return;
                String termoAtual = etSearch.getText() != null ? etSearch.getText().toString() : "";
                adapter.setLinhasPorParagem(ligacoes, termoAtual);
            }

            @Override
            public void onError(String message) {
            }
        });
    }

    private void atualizarEstadoVazio() {
        if (tvEmpty != null && adapter != null) {
            tvEmpty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        }
    }
}