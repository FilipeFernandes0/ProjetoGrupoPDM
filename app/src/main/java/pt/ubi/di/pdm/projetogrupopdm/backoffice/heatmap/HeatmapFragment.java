package pt.ubi.di.pdm.projetogrupopdm.backoffice.heatmap;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.HeatmapStats;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.viewModel.BackofficeViewModel;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Linha;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.LinhaParagem;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Paragens;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.MapRepository;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.RepoCallback;

public class HeatmapFragment extends Fragment {

    private BackofficeViewModel viewModel;
    private MapRepository mapRepository;

    private TextView chipTodas, chipAtrasos, chipLotacao, chipInseguranca;

    private LinearLayout layoutHeatmapLines;
    private LinesHeatmapView linesHeatmapView;
    private final List<LinesHeatmapView.LinhaComPercurso> linhasCarregadas = new ArrayList<>();
    private Long selectedHeatmapLineId = null;

    private TextView tvTopStop1Name, tvTopStop1Pct;
    private TextView tvTopStop2Name, tvTopStop2Pct;
    private TextView tvTopStop3Name, tvTopStop3Pct;

    private LinearLayout layoutStopChips;
    private LinearLayout layoutHourlyBars;
    private TextView tvHourDetail;

    private String selectedStopName = "Todas as paragens";
    private int selectedHour = 8;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_heatmap, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mapRepository = new MapRepository(requireContext());
        bindViews(view);
        setupFilterChips();
        carregarLinhasReais();

        viewModel = new ViewModelProvider(requireActivity()).get(BackofficeViewModel.class);

        viewModel.getSelectedTipoFilter().observe(getViewLifecycleOwner(), tipo ->
                atualizarEstiloFiltros(tipo != null ? tipo : "Todas"));

        viewModel.getHeatmapStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                atualizarEcra(stats);
            }
        });
    }

    private void bindViews(View v) {
        chipTodas = v.findViewById(R.id.chipTodas);
        chipAtrasos = v.findViewById(R.id.chipAtrasos);
        chipLotacao = v.findViewById(R.id.chipLotacao);
        chipInseguranca = v.findViewById(R.id.chipInseguranca);

        layoutHeatmapLines = v.findViewById(R.id.layoutHeatmapLines);
        linesHeatmapView = v.findViewById(R.id.linesHeatmapView);

        tvTopStop1Name = v.findViewById(R.id.tvTopStop1Name);
        tvTopStop1Pct = v.findViewById(R.id.tvTopStop1Pct);
        tvTopStop2Name = v.findViewById(R.id.tvTopStop2Name);
        tvTopStop2Pct = v.findViewById(R.id.tvTopStop2Pct);
        tvTopStop3Name = v.findViewById(R.id.tvTopStop3Name);
        tvTopStop3Pct = v.findViewById(R.id.tvTopStop3Pct);

        layoutStopChips = v.findViewById(R.id.layoutStopChips);
        layoutHourlyBars = v.findViewById(R.id.layoutHourlyBars);
        tvHourDetail = v.findViewById(R.id.tvHourDetail);
    }

    private void carregarLinhasReais() {
        mapRepository.getLines(new RepoCallback<List<Linha>>() {
            @Override
            public void onSuccess(List<Linha> linhas) {
                if (!isAdded() || linhas == null) return;
                linhasCarregadas.clear();

                for (Linha l : linhas) {
                    mapRepository.getLineStops(l.getId(), "IDA", new RepoCallback<List<LinhaParagem>>() {
                        @Override
                        public void onSuccess(List<LinhaParagem> percurso) {
                            if (!isAdded() || percurso == null) return;
                            List<Paragens> stops = new ArrayList<>();
                            for (LinhaParagem lp : percurso) {
                                if (lp.getParagem() != null) {
                                    stops.add(lp.getParagem());
                                }
                            }
                            linhasCarregadas.add(new LinesHeatmapView.LinhaComPercurso(l, stops));
                            linhasCarregadas.sort((a, b) -> Long.compare(a.linha.getId(), b.linha.getId()));

                            // Seleciona a Linha 11 por defeito (ou a primeira disponível caso ainda não tenha carregado)
                            if (selectedHeatmapLineId == null || "11".equals(l.getCodigo())) {
                                for (LinesHeatmapView.LinhaComPercurso item : linhasCarregadas) {
                                    if ("11".equals(item.linha.getCodigo())) {
                                        selectedHeatmapLineId = item.linha.getId();
                                        break;
                                    }
                                }
                                if (selectedHeatmapLineId == null && !linhasCarregadas.isEmpty()) {
                                    selectedHeatmapLineId = linhasCarregadas.get(0).linha.getId();
                                }
                            }

                            linesHeatmapView.setLinhas(linhasCarregadas);
                            linesHeatmapView.setFiltroLinhaId(selectedHeatmapLineId);
                            renderLineChips();
                        }

                        @Override
                        public void onError(String message) {
                        }
                    });
                }
            }

            @Override
            public void onError(String message) {
            }
        });
    }

    private void renderLineChips() {
        if (layoutHeatmapLines == null) return;
        layoutHeatmapLines.removeAllViews();
        float density = getResources().getDisplayMetrics().density;

        for (int i = 0; i < linhasCarregadas.size(); i++) {
            LinesHeatmapView.LinhaComPercurso item = linhasCarregadas.get(i);
            boolean selected = selectedHeatmapLineId != null && selectedHeatmapLineId == item.linha.getId();
            TextView chip = criarChipParagem("Linha " + item.linha.getCodigo(), selected, i > 0, density);
            chip.setOnClickListener(v -> {
                selectedHeatmapLineId = item.linha.getId();
                linesHeatmapView.setFiltroLinhaId(selectedHeatmapLineId);
                renderLineChips();
            });
            layoutHeatmapLines.addView(chip);
        }
    }

    private void setupFilterChips() {
        chipTodas.setOnClickListener(v -> viewModel.setTipoFilter("Todas"));
        chipAtrasos.setOnClickListener(v -> viewModel.setTipoFilter("Atrasos"));
        chipLotacao.setOnClickListener(v -> viewModel.setTipoFilter("Lotação"));
        chipInseguranca.setOnClickListener(v -> viewModel.setTipoFilter("Insegurança"));
    }

    private void atualizarEstiloFiltros(String ativo) {
        aplicarEstiloChip(chipTodas, "Todas".equalsIgnoreCase(ativo));
        aplicarEstiloChip(chipAtrasos, "Atrasos".equalsIgnoreCase(ativo));
        aplicarEstiloChip(chipLotacao, "Lotação".equalsIgnoreCase(ativo));
        aplicarEstiloChip(chipInseguranca, "Insegurança".equalsIgnoreCase(ativo));
    }

    private void aplicarEstiloChip(TextView chip, boolean selected) {
        if (selected) {
            chip.setBackgroundResource(R.drawable.bg_chip_selected);
            chip.setTextColor(Color.WHITE);
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip_unselected);
            chip.setTextColor(Color.parseColor("#0B2545"));
        }
    }

    private void atualizarEcra(HeatmapStats stats) {
        List<HeatmapStats.StopStat> stops = stats.stops != null ? stats.stops : new ArrayList<>();

        Map<Long, Integer> pctMap = new HashMap<>();
        for (HeatmapStats.StopStat s : stops) {
            pctMap.put(s.id, s.pct);
        }
        if (linesHeatmapView != null) {
            linesHeatmapView.setIntensidades(pctMap);
        }

        preencherTopStop(tvTopStop1Name, tvTopStop1Pct, stops, 0);
        preencherTopStop(tvTopStop2Name, tvTopStop2Pct, stops, 1);
        preencherTopStop(tvTopStop3Name, tvTopStop3Pct, stops, 2);

        Long activeParagemId = viewModel.getSelectedParagemId().getValue();
        renderStopChips(stops, activeParagemId);

        List<HeatmapStats.HourStat> hourly = stats.hours != null ? stats.hours : new ArrayList<>();
        int peakHour = 8;
        int maxCount = 0;
        for (HeatmapStats.HourStat h : hourly) {
            if (h.count > maxCount) {
                maxCount = h.count;
                peakHour = h.hora;
            }
        }
        selectedHour = peakHour;

        renderHourlyBars(hourly, maxCount);
        atualizarDetalheHora(hourly, selectedHour);
    }

    private void preencherTopStop(TextView tvName, TextView tvPct, List<HeatmapStats.StopStat> stops, int idx) {
        if (idx < stops.size()) {
            HeatmapStats.StopStat s = stops.get(idx);
            tvName.setText(s.nome != null ? s.nome : "—");
            tvPct.setText(s.pct + "%");
        } else {
            tvName.setText("—");
            tvPct.setText("0%");
        }
    }

    private void renderStopChips(List<HeatmapStats.StopStat> stops, Long activeParagemId) {
        layoutStopChips.removeAllViews();
        float density = getResources().getDisplayMetrics().density;

        TextView allChip = criarChipParagem("Todas", activeParagemId == null, false, density);
        if (activeParagemId == null) selectedStopName = "Todas as paragens";
        allChip.setOnClickListener(v -> viewModel.setParagemId(null));
        layoutStopChips.addView(allChip);

        for (HeatmapStats.StopStat stop : stops) {
            boolean isSelected = activeParagemId != null && activeParagemId == stop.id;
            if (isSelected && stop.nome != null) {
                selectedStopName = stop.nome;
            }
            TextView chip = criarChipParagem(stop.nome, isSelected, true, density);
            chip.setOnClickListener(v -> viewModel.setParagemId(stop.id));
            layoutStopChips.addView(chip);
        }
    }

    private TextView criarChipParagem(String texto, boolean selected, boolean withLeftMargin, float density) {
        TextView tv = new TextView(requireContext());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        if (withLeftMargin) {
            params.setMarginStart(Math.round(8 * density));
        }
        tv.setLayoutParams(params);
        tv.setPadding(Math.round(16 * density), Math.round(8 * density), Math.round(16 * density), Math.round(8 * density));
        tv.setText(texto);
        tv.setTextSize(13f);
        tv.setTypeface(null, Typeface.BOLD);
        aplicarEstiloChip(tv, selected);
        return tv;
    }

    private void renderHourlyBars(List<HeatmapStats.HourStat> hourly, int maxCount) {
        float density = getResources().getDisplayMetrics().density;
        int minHeightPx = Math.round(8 * density);
        int maxHeightPx = Math.round(108 * density);

        int childCount = layoutHourlyBars.getChildCount();
        for (int i = 0; i < childCount; i++) {
            final int hour = 7 + i;
            int count = 0;
            for (HeatmapStats.HourStat h : hourly) {
                if (h.hora == hour) {
                    count = h.count;
                    break;
                }
            }

            LinearLayout col = (LinearLayout) layoutHourlyBars.getChildAt(i);
            View bar = col.getChildAt(0);
            TextView label = (TextView) col.getChildAt(1);

            int barHeight = minHeightPx;
            if (maxCount > 0 && count > 0) {
                barHeight = minHeightPx + Math.round(((float) count / maxCount) * (maxHeightPx - minHeightPx));
            }

            ViewGroup.LayoutParams lp = bar.getLayoutParams();
            lp.height = barHeight;
            lp.width = Math.round((hour == selectedHour ? 15 : 14) * density);
            bar.setLayoutParams(lp);

            bar.setBackgroundTintList(ColorStateList.valueOf(getCorSeveridade(count, maxCount)));

            if (hour == selectedHour) {
                label.setTextColor(Color.parseColor("#0B2545"));
                label.setTypeface(null, Typeface.BOLD);
            } else {
                label.setTextColor(Color.parseColor("#64748B"));
                label.setTypeface(null, Typeface.NORMAL);
            }

            col.setOnClickListener(v -> {
                selectedHour = hour;
                renderHourlyBars(hourly, maxCount);
                atualizarDetalheHora(hourly, hour);
            });
        }
    }

    private int getCorSeveridade(int count, int maxCount) {
        if (count <= 0 || maxCount <= 0) return Color.parseColor("#E2E8F0");
        float ratio = (float) count / maxCount;
        if (ratio >= 0.85f) return Color.parseColor("#C83214");
        if (ratio >= 0.65f) return Color.parseColor("#EA580C");
        if (ratio >= 0.45f) return Color.parseColor("#F97316");
        if (ratio >= 0.25f) return Color.parseColor("#FBBF24");
        return Color.parseColor("#FDE047");
    }

    private void atualizarDetalheHora(List<HeatmapStats.HourStat> hourly, int hour) {
        int count = 0;
        int maxCount = 0;
        for (HeatmapStats.HourStat h : hourly) {
            if (h.hora == hour) count = h.count;
            if (h.count > maxCount) maxCount = h.count;
        }

        if (count == 0) {
            tvHourDetail.setText(selectedStopName + " · " + hour + "h: sem reportes registados neste horário.");
            return;
        }

        String nivel;
        float ratio = maxCount > 0 ? (float) count / maxCount : 0f;
        if (ratio >= 0.80f) {
            nivel = "nível crítico";
        } else if (ratio >= 0.45f) {
            nivel = "nível moderado";
        } else {
            nivel = "nível baixo";
        }

        String sufixo = count == 1 ? " reporte" : " reportes";
        tvHourDetail.setText(selectedStopName + " · " + hour + "h: " + count + sufixo + " (" + nivel + ").");
    }
}