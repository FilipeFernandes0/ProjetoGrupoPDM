package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.common.model.Report;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Horario;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Linha;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.LinhaParagem;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.MapRepository;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.RepoCallback;

public class ArrivalsBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_PARAGEM_ID = "paragem_id";
    private static final String ARG_PARAGEM_NOME = "paragem_nome";

    private long paragemId;
    private String paragemNome;
    private MapRepository mapRepository;
    private ArrivalsAdapter adapter;
    private View layoutDelayNotice;
    private TextView tvDelayNotice;
    private TextView tvSubtitle;

    private final List<ArrivalsAdapter.ArrivalItem> listaChegadas = new ArrayList<>();
    private boolean temAtrasoReportado = false;

    public static ArrivalsBottomSheet newInstance(long paragemId, String paragemNome) {
        ArrivalsBottomSheet sheet = new ArrivalsBottomSheet();
        Bundle args = new Bundle();
        args.putLong(ARG_PARAGEM_ID, paragemId);
        args.putString(ARG_PARAGEM_NOME, paragemNome);
        sheet.setArguments(args);
        return sheet;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            paragemId = getArguments().getLong(ARG_PARAGEM_ID, -1);
            paragemNome = getArguments().getString(ARG_PARAGEM_NOME, "Paragem");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottomsheet_fo_arrivals, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mapRepository = new MapRepository(requireContext());
        adapter = new ArrivalsAdapter();

        tvSubtitle = view.findViewById(R.id.tv_arrivals_subtitle);
        TextView tvTitle = view.findViewById(R.id.tv_arrivals_title);
        layoutDelayNotice = view.findViewById(R.id.layout_delay_notice);
        tvDelayNotice = view.findViewById(R.id.tv_delay_notice);
        RecyclerView rvArrivals = view.findViewById(R.id.rv_arrivals);

        tvTitle.setText(paragemNome);
        tvSubtitle.setText("PRÓXIMAS CHEGADAS");
        layoutDelayNotice.setVisibility(View.GONE);
        rvArrivals.setAdapter(adapter);

        view.findViewById(R.id.btn_close).setOnClickListener(v -> dismiss());

        verificarReportesDeAtraso();
        carregarChegadas();
    }

    private void verificarReportesDeAtraso() {
        mapRepository.getActiveReports(new RepoCallback<List<Report>>() {
            @Override
            public void onSuccess(List<Report> reports) {
                if (!isAdded()) return;
                for (Report r : reports) {
                    if (r.getParagemId() == paragemId && r.getTipo() != null
                            && r.getTipo().getNome() != null
                            && r.getTipo().getNome().toLowerCase(Locale.ROOT).contains("atraso")) {
                        temAtrasoReportado = true;
                        layoutDelayNotice.setVisibility(View.VISIBLE);
                        tvDelayNotice.setText("Atraso reportado pela comunidade nesta paragem (+4 min estimados).");
                        recalcularLista();
                        break;
                    }
                }
            }

            @Override
            public void onError(String message) {
            }
        });
    }

    private void carregarChegadas() {
        mapRepository.getStopLines(paragemId, new RepoCallback<List<LinhaParagem>>() {
            @Override
            public void onSuccess(List<LinhaParagem> paragemLinhas) {
                if (!isAdded()) return;

                if (paragemLinhas.isEmpty()) {
                    tvSubtitle.setText("SEM LINHAS ASSOCIADAS");
                    return;
                }

                StringBuilder sb = new StringBuilder("LINHAS: ");
                for (int i = 0; i < paragemLinhas.size(); i++) {
                    Linha l = paragemLinhas.get(i).getLinha();
                    if (l != null) {
                        if (i > 0) sb.append(" · ");
                        sb.append(l.getCodigo());
                    }
                }
                tvSubtitle.setText(sb.toString());

                for (LinhaParagem lp : paragemLinhas) {
                    Linha linha = lp.getLinha();
                    if (linha == null) continue;

                    mapRepository.getLineSchedules(linha.getId(), "IDA", new RepoCallback<List<Horario>>() {
                        @Override
                        public void onSuccess(List<Horario> horarios) {
                            if (!isAdded()) return;
                            adicionarHorariosDaLinha(linha, lp.getMinutosDesdeInicio(), horarios);
                        }

                        @Override
                        public void onError(String message) {
                        }
                    });
                }
            }

            @Override
            public void onError(String message) {
                if (isAdded()) tvSubtitle.setText("ERRO AO CARREGAR HORÁRIOS");
            }
        });
    }

    private void adicionarHorariosDaLinha(Linha linha, int offsetMinutos, List<Horario> horarios) {
        Calendar now = Calendar.getInstance();
        int agoraMinutos = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        String cor = (linha.getCor() != null && !linha.getCor().isEmpty()) ? linha.getCor() : "#10B981";

        int adicionados = 0;
        for (Horario h : horarios) {
            int partidaMin = parseHoraParaMinutos(h.getHoraPartida());
            if (partidaMin < 0) continue;

            int passagemMin = partidaMin + offsetMinutos;
            int falta = passagemMin - agoraMinutos;

            if (falta >= -1 && adicionados < 3) {
                int atraso = temAtrasoReportado ? 4 : 0;
                listaChegadas.add(new ArrivalsAdapter.ArrivalItem(
                        linha.getCodigo(),
                        linha.getNome(),
                        cor,
                        formatarMinutosParaHora(passagemMin),
                        formatarMinutosParaHora(passagemMin + atraso),
                        Math.max(0, falta + atraso),
                        temAtrasoReportado
                ));
                adicionados++;
            }
        }

        if (adicionados == 0 && !horarios.isEmpty()) {
            for (int i = 0; i < Math.min(2, horarios.size()); i++) {
                int partidaMin = parseHoraParaMinutos(horarios.get(i).getHoraPartida());
                if (partidaMin < 0) continue;
                int passagemMin = partidaMin + offsetMinutos;
                int faltaAmanha = (24 * 60 - agoraMinutos) + passagemMin;
                listaChegadas.add(new ArrivalsAdapter.ArrivalItem(
                        linha.getCodigo(),
                        linha.getNome(),
                        cor,
                        formatarMinutosParaHora(passagemMin),
                        formatarMinutosParaHora(passagemMin),
                        faltaAmanha,
                        false
                ));
            }
        }

        recalcularLista();
    }

    private void recalcularLista() {
        Collections.sort(listaChegadas, Comparator.comparingInt(a -> a.minutosFalta));
        adapter.setItems(new ArrayList<>(listaChegadas));
    }

    private int parseHoraParaMinutos(String hora) {
        if (hora == null || !hora.contains(":")) return -1;
        try {
            String[] parts = hora.split(":");
            return Integer.parseInt(parts[0].trim()) * 60 + Integer.parseInt(parts[1].trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private String formatarMinutosParaHora(int totalMinutos) {
        int m = ((totalMinutos % (24 * 60)) + (24 * 60)) % (24 * 60);
        return String.format(Locale.getDefault(), "%02d:%02d", m / 60, m % 60);
    }
}