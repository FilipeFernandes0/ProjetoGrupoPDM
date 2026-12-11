package pt.ubi.di.pdm.projetogrupopdm.frontoffice.stops;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Linha;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.LinhaParagem;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Paragens;

public class StopsAdapter extends RecyclerView.Adapter<StopsAdapter.VH> {

    public interface OnParagemClick {
        void onClick(Paragens paragem);
    }

    private final List<Paragens> todas = new ArrayList<>();
    private final List<Paragens> visiveis = new ArrayList<>();
    private final Map<Long, List<String>> linhasPorParagem = new HashMap<>();
    private final OnParagemClick listener;

    public StopsAdapter(OnParagemClick listener) {
        this.listener = listener;
    }

    /** Atualiza a lista com as paragens reais vindas do Supabase. */
    public void setParagens(List<Paragens> novasParagens, String filtroAtual) {
        todas.clear();
        if (novasParagens != null) {
            todas.addAll(novasParagens);
        }
        filtrar(filtroAtual);
    }

    /** Associa os códigos das linhas (10, 11, 12) a cada paragem. */
    public void setLinhasPorParagem(List<LinhaParagem> ligacoes, String filtroAtual) {
        linhasPorParagem.clear();
        if (ligacoes != null) {
            Map<Long, Set<String>> temp = new HashMap<>();
            for (LinhaParagem lp : ligacoes) {
                Linha l = lp.getLinha();
                if (l == null || l.getCodigo() == null) continue;
                temp.computeIfAbsent(lp.getParagemId(), k -> new LinkedHashSet<>()).add(l.getCodigo());
            }
            for (Map.Entry<Long, Set<String>> entry : temp.entrySet()) {
                linhasPorParagem.put(entry.getKey(), new ArrayList<>(entry.getValue()));
            }
        }
        filtrar(filtroAtual);
    }

    /** Filtra por nome, zona ou número de linha (ignora maiúsculas e acentos). */
    public void filtrar(String texto) {
        String procura = normalizar(texto);
        visiveis.clear();
        for (Paragens p : todas) {
            List<String> codigos = linhasPorParagem.get(p.getId());
            String linhasTexto = codigos != null ? TextUtils.join(" ", codigos) : "";

            if (procura.isEmpty()
                    || normalizar(p.getNome()).contains(procura)
                    || normalizar(p.getZona()).contains(procura)
                    || normalizar(linhasTexto).contains(procura)) {
                visiveis.add(p);
            }
        }
        notifyDataSetChanged();
    }

    private static String normalizar(String s) {
        if (s == null) return "";
        String semAcentos = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcentos.toLowerCase(Locale.ROOT).trim();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fo_stop, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Paragens p = visiveis.get(position);
        h.tvNome.setText(p.getNome());

        List<String> codigos = linhasPorParagem.get(p.getId());
        String zona = p.getZona();

        StringBuilder sub = new StringBuilder();
        if (codigos != null && !codigos.isEmpty()) {
            sub.append("Linhas ").append(TextUtils.join(" · ", codigos));
        }
        if (zona != null && !zona.trim().isEmpty()) {
            if (sub.length() > 0) sub.append("  •  ");
            sub.append(zona.trim());
        }

        if (sub.length() > 0) {
            h.tvSubtitulo.setVisibility(View.VISIBLE);
            h.tvSubtitulo.setText(sub.toString());
        } else {
            h.tvSubtitulo.setVisibility(View.GONE);
        }

        h.tvProxima.setVisibility(View.VISIBLE);
        h.tvProxima.setText("Horários");

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(p);
        });
    }

    @Override
    public int getItemCount() {
        return visiveis.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvNome, tvSubtitulo, tvProxima;

        VH(@NonNull View v) {
            super(v);
            tvNome = v.findViewById(R.id.tv_stop_name);
            tvSubtitulo = v.findViewById(R.id.tv_stop_lines);
            tvProxima = v.findViewById(R.id.tv_stop_eta);
        }
    }
}