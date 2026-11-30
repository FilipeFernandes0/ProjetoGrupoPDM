package pt.ubi.di.pdm.projetogrupopdm.frontoffice.stops;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Paragens;

public class StopsAdapter extends RecyclerView.Adapter<StopsAdapter.VH> {

    public interface OnParagemClick {
        void onClick(Paragens paragem);
    }

    private final List<Paragens> todas = new ArrayList<>();
    private final List<Paragens> visiveis = new ArrayList<>();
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

    /** Filtra por nome ou zona da paragem (ignora maiúsculas e acentos). */
    public void filtrar(String texto) {
        String procura = normalizar(texto);
        visiveis.clear();
        for (Paragens p : todas) {
            if (procura.isEmpty()
                    || normalizar(p.getNome()).contains(procura)
                    || normalizar(p.getZona()).contains(procura)) {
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

        // Mostra a zona real da paragem enquanto não existir tabela de linhas no Supabase
        String zona = p.getZona();
        if (zona != null && !zona.trim().isEmpty()) {
            h.tvSubtitulo.setVisibility(View.VISIBLE);
            h.tvSubtitulo.setText(zona);
        } else {
            h.tvSubtitulo.setVisibility(View.GONE);
        }

        h.tvProxima.setVisibility(View.GONE);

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