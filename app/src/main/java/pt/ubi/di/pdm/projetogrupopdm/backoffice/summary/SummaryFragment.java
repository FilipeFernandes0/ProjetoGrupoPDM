package pt.ubi.di.pdm.projetogrupopdm.backoffice.summary;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.SummaryStats;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.viewModel.BackofficeViewModel;

public class SummaryFragment extends Fragment {

    private static final int COLOR_POSITIVE = Color.parseColor("#0A6B4F");
    private static final int COLOR_NEGATIVE = Color.parseColor("#DC2626");
    private static final int COLOR_NEUTRAL = Color.parseColor("#64748B");

    private BackofficeViewModel viewModel;

    // KPIs
    private TextView tvTotalReports, tvReportsDelta;
    private TextView tvAvgDelay, tvDelayDelta;
    private TextView tvPraiseRatio, tvPraiseDelta;
    private TextView tvActiveUsers, tvUsersDelta;

    // Distribuição por tipo
    private TextView tvCountAtraso, tvCountLotacao, tvCountInseguranca, tvCountLimpeza, tvCountElogio;
    private ProgressBar pbAtraso, pbLotacao, pbInseguranca, pbLimpeza, pbElogio;

    // Subtítulo da tendência
    private TextView tvTrendSubtitle;

    //Grafico das tendencias
    private TrendChartView trendChartView;
    private TextView tvYMax4, tvYMax3, tvYMax2, tvYMax1;
    private android.widget.LinearLayout layoutTrendXAxis;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_summary, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        bindViews(view);

        viewModel = new ViewModelProvider(requireActivity()).get(BackofficeViewModel.class);

        viewModel.getSelectedDays().observe(getViewLifecycleOwner(), days -> {
            if (days == null) return;
            if (days == 7) {
                tvTrendSubtitle.setText("Falhas vs. elogios · últimos 7 dias");
            } else if (days == 30) {
                tvTrendSubtitle.setText("Falhas vs. elogios · últimos 30 dias");
            } else {
                tvTrendSubtitle.setText("Falhas vs. elogios · último semestre");
            }
        });

        viewModel.getSummaryStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                atualizarEcra(stats);
            }
        });
    }

    private void bindViews(View v) {
        tvTotalReports = v.findViewById(R.id.tvTotalReports);
        tvReportsDelta = v.findViewById(R.id.tvReportsDelta);
        tvAvgDelay = v.findViewById(R.id.tvAvgDelay);
        tvDelayDelta = v.findViewById(R.id.tvDelayDelta);
        tvPraiseRatio = v.findViewById(R.id.tvPraiseRatio);
        tvPraiseDelta = v.findViewById(R.id.tvPraiseDelta);
        tvActiveUsers = v.findViewById(R.id.tvActiveUsers);
        tvUsersDelta = v.findViewById(R.id.tvUsersDelta);

        tvCountAtraso = v.findViewById(R.id.tvCountAtraso);
        tvCountLotacao = v.findViewById(R.id.tvCountLotacao);
        tvCountInseguranca = v.findViewById(R.id.tvCountInseguranca);
        tvCountLimpeza = v.findViewById(R.id.tvCountLimpeza);
        tvCountElogio = v.findViewById(R.id.tvCountElogio);

        pbAtraso = v.findViewById(R.id.pbAtraso);
        pbLotacao = v.findViewById(R.id.pbLotacao);
        pbInseguranca = v.findViewById(R.id.pbInseguranca);
        pbLimpeza = v.findViewById(R.id.pbLimpeza);
        pbElogio = v.findViewById(R.id.pbElogio);

        tvTrendSubtitle = v.findViewById(R.id.tvTrendSubtitle);

        trendChartView = v.findViewById(R.id.trendChartView);
        tvYMax4 = v.findViewById(R.id.tvYMax4);
        tvYMax3 = v.findViewById(R.id.tvYMax3);
        tvYMax2 = v.findViewById(R.id.tvYMax2);
        tvYMax1 = v.findViewById(R.id.tvYMax1);
        layoutTrendXAxis = v.findViewById(R.id.layoutTrendXAxis);
    }

    private void atualizarEcra(SummaryStats stats) {
        // 1. Reportes totais (subir reportes = alerta vermelho; descer = verde)
        tvTotalReports.setText(formatInt(stats.totalReports));
        aplicarDeltaPercentual(tvReportsDelta, stats.totalReports, stats.prevTotalReports, true, " vs anterior");

        // 2. Atraso médio (descer atraso = verde; subir = vermelho)
        tvAvgDelay.setText(formatDecimal(stats.avgDelay) + " min");
        double diffDelay = stats.avgDelay - stats.prevAvgDelay;
        if (Math.abs(diffDelay) < 0.05) {
            tvDelayDelta.setText("→ 0,0 min");
            tvDelayDelta.setTextColor(COLOR_NEUTRAL);
        } else if (diffDelay < 0) {
            tvDelayDelta.setText("↘ " + formatDecimal(diffDelay) + " min");
            tvDelayDelta.setTextColor(COLOR_POSITIVE);
        } else {
            tvDelayDelta.setText("↗ +" + formatDecimal(diffDelay) + " min");
            tvDelayDelta.setTextColor(COLOR_NEGATIVE);
        }

        // 3. Rácio de elogios (subir elogios = verde)
        tvPraiseRatio.setText(stats.praiseRatio + "%");
        int diffPraise = stats.praiseRatio - stats.prevPraiseRatio;
        if (diffPraise == 0) {
            tvPraiseDelta.setText("→ 0 p.p.");
            tvPraiseDelta.setTextColor(COLOR_NEUTRAL);
        } else if (diffPraise > 0) {
            tvPraiseDelta.setText("↗ +" + diffPraise + " p.p.");
            tvPraiseDelta.setTextColor(COLOR_POSITIVE);
        } else {
            tvPraiseDelta.setText("↘ " + diffPraise + " p.p.");
            tvPraiseDelta.setTextColor(COLOR_NEGATIVE);
        }

        // 4. Utilizadores ativos (subir utilizadores = verde)
        tvActiveUsers.setText(formatInt(stats.activeUsers));
        aplicarDeltaPercentual(tvUsersDelta, stats.activeUsers, stats.prevActiveUsers, false, "");

        // 5. Barras por tipo de reporte
        int atraso = 0, lotacao = 0, inseguranca = 0, limpeza = 0, elogio = 0;

        if (stats.byType != null) {
            for (SummaryStats.TypeCount item : stats.byType) {
                if (item.nome == null) continue;
                String nome = item.nome.toLowerCase(Locale.ROOT);
                if (nome.contains("atraso")) {
                    atraso += item.count;
                } else if (nome.contains("lota")) {
                    lotacao += item.count;
                } else if (nome.contains("insegur")) {
                    inseguranca += item.count;
                } else if (nome.contains("limp")) {
                    limpeza += item.count;
                } else if (item.isPraise || nome.contains("elogio") || nome.contains("condu")) {
                    elogio += item.count;
                }
            }
        }

        int max = Math.max(1, Math.max(atraso, Math.max(lotacao, Math.max(inseguranca, Math.max(limpeza, elogio)))));

        tvCountAtraso.setText(formatInt(atraso));
        pbAtraso.setProgress((atraso * 100) / max);

        tvCountLotacao.setText(formatInt(lotacao));
        pbLotacao.setProgress((lotacao * 100) / max);

        tvCountInseguranca.setText(formatInt(inseguranca));
        pbInseguranca.setProgress((inseguranca * 100) / max);

        tvCountLimpeza.setText(formatInt(limpeza));
        pbLimpeza.setProgress((limpeza * 100) / max);

        tvCountElogio.setText(formatInt(elogio));
        pbElogio.setProgress((elogio * 100) / max);

        int maxTrend = 0;
        if (stats.trend != null) {
            for (int i = 0; i < stats.trend.size(); i++) {
                SummaryStats.TrendPoint p = stats.trend.get(i);
                maxTrend = Math.max(maxTrend, Math.max(p.falhas, p.elogios));
                if (i < layoutTrendXAxis.getChildCount()) {
                    ((TextView) layoutTrendXAxis.getChildAt(i)).setText(p.label);
                }
            }
        }
    // Arredonda o topo do eixo Y para um múltiplo de 4 (mínimo 4)
        int yTop = Math.max(4, ((maxTrend + 3) / 4) * 4);
        tvYMax4.setText(String.valueOf(yTop));
        tvYMax3.setText(String.valueOf((yTop * 3) / 4));
        tvYMax2.setText(String.valueOf(yTop / 2));
        tvYMax1.setText(String.valueOf(yTop / 4));
        trendChartView.setData(stats.trend, yTop);
    }

    private void aplicarDeltaPercentual(TextView tv, int atual, int anterior, boolean subirEhMau, String sufixo) {
        if (anterior <= 0) {
            if (atual > 0) {
                tv.setText("↗ Novo" + sufixo);
                tv.setTextColor(subirEhMau ? COLOR_NEGATIVE : COLOR_POSITIVE);
            } else {
                tv.setText("→ 0%" + sufixo);
                tv.setTextColor(COLOR_NEUTRAL);
            }
            return;
        }

        int pct = Math.round(((atual - anterior) * 100f) / anterior);
        if (pct == 0) {
            tv.setText("→ 0%" + sufixo);
            tv.setTextColor(COLOR_NEUTRAL);
        } else if (pct > 0) {
            tv.setText("↗ +" + pct + "%" + sufixo);
            tv.setTextColor(subirEhMau ? COLOR_NEGATIVE : COLOR_POSITIVE);
        } else {
            tv.setText("↘ " + pct + "%" + sufixo);
            tv.setTextColor(subirEhMau ? COLOR_POSITIVE : COLOR_NEGATIVE);
        }
    }

    private String formatInt(int value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("pt-PT"));
        symbols.setGroupingSeparator(' ');
        DecimalFormat df = new DecimalFormat("#,###", symbols);
        return df.format(value);
    }

    private String formatDecimal(double value) {
        return String.format(Locale.forLanguageTag("pt-PT"), "%.1f", value);
    }
}