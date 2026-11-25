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
import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.HeatmapStats;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.TokenStats;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.viewModel.BackofficeViewModel;

public class TokenFragment extends Fragment {

    private BackofficeViewModel viewModel;

    // Economia de tokens
    private TextView tvTokensEmitidos, tvTokensDescontados;
    private TextView tvTaxaTroca, tvCustoReporte;
    private LinearLayout layoutTokenBars;

    // Inquérito Flash
    private TextView tvSurveyTitle, tvSurveySubtitle;
    private LinearLayout layoutSurveyColumns;

    // Recomendações automáticas
    private TextView tvRec1, tvRec2;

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
                atualizarEcra(stats, viewModel.getHeatmapStats().getValue());
            }
        });

        viewModel.getHeatmapStats().observe(getViewLifecycleOwner(), heatmap -> {
            TokenStats tokens = viewModel.getTokenStats().getValue();
            if (tokens != null) {
                atualizarRecomendacoes(tokens, heatmap);
            }
        });
    }

    private void bindViews(View v) {
        tvTokensEmitidos = v.findViewById(R.id.tvTokensEmitidos);
        tvTokensDescontados = v.findViewById(R.id.tvTokensDescontados);
        tvTaxaTroca = v.findViewById(R.id.tvTaxaTroca);
        tvCustoReporte = v.findViewById(R.id.tvCustoReporte);
        layoutTokenBars = v.findViewById(R.id.layoutTokenBars);

        tvSurveyTitle = v.findViewById(R.id.tvSurveyTitle);
        tvSurveySubtitle = v.findViewById(R.id.tvSurveySubtitle);
        layoutSurveyColumns = v.findViewById(R.id.layoutSurveyColumns);

        tvRec1 = v.findViewById(R.id.tvRec1);
        tvRec2 = v.findViewById(R.id.tvRec2);
    }

    private void atualizarEcra(TokenStats stats, @Nullable HeatmapStats heatmap) {
        // 1. Cartões de U-Points
        tvTokensEmitidos.setText(formatLong(stats.emitidos));
        tvTokensDescontados.setText(formatLong(stats.descontados));
        tvTaxaTroca.setText(stats.taxaTroca + "%");
        tvCustoReporte.setText(String.format(Locale.forLanguageTag("pt-PT"), "≈ %.2f €", stats.custoReporte));

        // 2. Gráfico de barras duplas (S1..S6)
        renderTokenBars(stats.series);

        // 3. Inquérito Flash
        String titulo = (stats.surveyTitle != null && !stats.surveyTitle.isEmpty())
                ? stats.surveyTitle
                : "Inquérito Flash";
        if (stats.surveyParagem != null && !stats.surveyParagem.isEmpty()) {
            titulo += " · " + stats.surveyParagem;
        }
        tvSurveyTitle.setText(titulo);
        tvSurveySubtitle.setText("Respostas anónimas · n = " + formatLong(stats.surveyTotal));

        renderSurveyColumns(stats.surveyOptions);

        // 4. Recomendações automáticas
        atualizarRecomendacoes(stats, heatmap);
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

    private void renderSurveyColumns(List<TokenStats.SurveyOption> options) {
        float density = getResources().getDisplayMetrics().density;
        int minHeightPx = Math.round(6 * density);
        int maxHeightPx = Math.round(84 * density);

        int maxPct = 0;
        if (options != null) {
            for (TokenStats.SurveyOption opt : options) {
                maxPct = Math.max(maxPct, opt.pct);
            }
        }

        int colCount = layoutSurveyColumns.getChildCount(); // 5 colunas de sentimento
        for (int i = 0; i < colCount; i++) {
            LinearLayout col = (LinearLayout) layoutSurveyColumns.getChildAt(i);
            View bar = col.getChildAt(0);
            TextView tvPct = (TextView) col.getChildAt(2);

            int pct = (options != null && i < options.size()) ? options.get(i).pct : 0;
            tvPct.setText(pct + "%");

            int hBar = minHeightPx;
            if (maxPct > 0 && pct > 0) {
                hBar = minHeightPx + Math.round(((float) pct / maxPct) * (maxHeightPx - minHeightPx));
            }

            ViewGroup.LayoutParams lp = bar.getLayoutParams();
            lp.height = hBar;
            bar.setLayoutParams(lp);
        }
    }

    private void atualizarRecomendacoes(TokenStats tokens, @Nullable HeatmapStats heatmap) {
        // Recomendação 1: baseada na paragem e hora mais críticas do Heatmap
        if (heatmap != null && heatmap.stops != null && !heatmap.stops.isEmpty() && heatmap.stops.get(0).count > 0) {
            String topStop = heatmap.stops.get(0).nome;
            int peakHour = 8;
            int maxH = 0;
            if (heatmap.hours != null) {
                for (HeatmapStats.HourStat h : heatmap.hours) {
                    if (h.count > maxH) {
                        maxH = h.count;
                        peakHour = h.hora;
                    }
                }
            }
            tvRec1.setText("Reforçar a frequência da Linha UBI às " + peakHour + "h junto a " + topStop + ".");
        } else {
            tvRec1.setText("Sem picos de queixas registados no período selecionado.");
        }

        // Recomendação 2: baseada no Inquérito Flash ou na taxa de troca de tokens
        int insegurancaPct = 0;
        if (tokens.surveyOptions != null && tokens.surveyOptions.size() >= 5) {
            insegurancaPct = tokens.surveyOptions.get(3).pct + tokens.surveyOptions.get(4).pct;
        }

        if (tokens.surveyTotal > 0 && insegurancaPct >= 40) {
            String local = (tokens.surveyParagem != null && !tokens.surveyParagem.isEmpty())
                    ? "na paragem " + tokens.surveyParagem
                    : "nas paragens críticas";
            tvRec2.setText("Avaliar iluminação e vigilância " + local + " (" + insegurancaPct + "% reportam insegurança).");
        } else if (tokens.emitidos > 0 && tokens.taxaTroca < 25) {
            tvRec2.setText("Taxa de troca de U-Points baixa (" + tokens.taxaTroca + "%): adicionar novas recompensas de parceiros.");
        } else if (tokens.emitidos > 0) {
            tvRec2.setText("Economia de U-Points equilibrada com " + tokens.taxaTroca + "% dos pontos emitidos já descontados.");
        } else {
            tvRec2.setText("A aguardar respostas ao inquérito flash e movimentação de U-Points.");
        }
    }

    private String formatLong(long value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("pt-PT"));
        symbols.setGroupingSeparator(' ');
        DecimalFormat df = new DecimalFormat("#,###", symbols);
        return df.format(value);
    }
}