package pt.ubi.di.pdm.projetogrupopdm.backoffice.tokens;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.TokenStats;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.viewModel.BackofficeViewModel;

public class TokenFragment extends Fragment {

    private BackofficeViewModel viewModel;

    // Economia de tokens
    private TextView tvTokensEmitidos, tvTokensDescontados;
    private TextView tvTaxaTroca, tvCustoReporte;
    private LinearLayout layoutTokenBars;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_token, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        bindViews(view);

        viewModel = new ViewModelProvider(requireActivity()).get(BackofficeViewModel.class);

        viewModel.getTokenStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                atualizarEcra(stats);
            }
        });
    }

    private void bindViews(View v) {
        tvTokensEmitidos = v.findViewById(R.id.tvTokensEmitidos);
        tvTokensDescontados = v.findViewById(R.id.tvTokensDescontados);
        tvTaxaTroca = v.findViewById(R.id.tvTaxaTroca);
        tvCustoReporte = v.findViewById(R.id.tvCustoReporte);
        layoutTokenBars = v.findViewById(R.id.layoutTokenBars);
    }

    private void atualizarEcra(TokenStats stats) {
        // 1. Cartões de U-Points
        tvTokensEmitidos.setText(formatLong(stats.emitidos));
        tvTokensDescontados.setText(formatLong(stats.descontados));
        tvTaxaTroca.setText(stats.taxaTroca + "%");
        tvCustoReporte.setText(String.format(Locale.forLanguageTag("pt-PT"), "≈ %.2f €", stats.custoReporte));

        // 2. Gráfico de barras duplas (S1..S6)
        renderTokenBars(stats.series);
    }

    private void renderTokenBars(List<TokenStats.TokenBucket> series) {
        float density = getResources().getDisplayMetrics().density;
        int minHeightPx = Math.round(6 * density);
        int maxHeightPx = Math.round(88 * density);

        long maxVal = 0;
        if (series != null) {
            for (TokenStats.TokenBucket b : series) {
                maxVal = Math.max(maxVal, Math.max(b.emitidos, b.descontados));
            }
        }

        int colCount = layoutTokenBars.getChildCount(); // 6 colunas (S1..S6)
        for (int i = 0; i < colCount; i++) {
            LinearLayout col = (LinearLayout) layoutTokenBars.getChildAt(i);
            LinearLayout barsPair = (LinearLayout) col.getChildAt(0);
            View barEmitidos = barsPair.getChildAt(0);
            View barDescontados = barsPair.getChildAt(1);
            TextView tvLabel = (TextView) col.getChildAt(1);

            long emitidos = 0;
            long descontados = 0;
            String label = "S" + (i + 1);

            if (series != null && i < series.size()) {
                TokenStats.TokenBucket b = series.get(i);
                emitidos = b.emitidos;
                descontados = b.descontados;
                if (b.label != null && !b.label.isEmpty()) {
                    label = b.label;
                }
            }

            tvLabel.setText(label);

            int hEmitidos = minHeightPx;
            int hDescontados = minHeightPx;
            if (maxVal > 0) {
                if (emitidos > 0) {
                    hEmitidos = minHeightPx + Math.round(((float) emitidos / maxVal) * (maxHeightPx - minHeightPx));
                }
                if (descontados > 0) {
                    hDescontados = minHeightPx + Math.round(((float) descontados / maxVal) * (maxHeightPx - minHeightPx));
                }
            }

            ViewGroup.LayoutParams lpE = barEmitidos.getLayoutParams();
            lpE.height = hEmitidos;
            barEmitidos.setLayoutParams(lpE);

            ViewGroup.LayoutParams lpD = barDescontados.getLayoutParams();
            lpD.height = hDescontados;
            barDescontados.setLayoutParams(lpD);
        }
    }

    private String formatLong(long value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("pt-PT"));
        symbols.setGroupingSeparator(' ');
        DecimalFormat df = new DecimalFormat("#,###", symbols);
        return df.format(value);
    }
}