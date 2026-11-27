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

/** Lista de paragens (layout item_fo_stop), com filtro pelo nome. */
public class StopsAdapter extends RecyclerView.Adapter<StopsAdapter.VH> {

    public static class Paragem {
        final String nome;
        final String linhas;
        final String proxima;

        public Paragem(String nome, String linhas, String proxima) {
            this.nome = nome;
            this.linhas = linhas;
            this.proxima = proxima;
        }
    }

    public interface OnParagemClick {
        void onClick(Paragem p);
    }

    private final List<Paragem> todas;
    private final List<Paragem> visiveis = new ArrayList<>();
    private final OnParagemClick listener;

    public StopsAdapter(List<Paragem> todas, OnParagemClick listener) {
        this.todas = todas;
        this.listener = listener;
        visiveis.addAll(todas);
    }

    /** Mostra só as paragens cujo nome contém o texto (ignora maiúsculas e acentos). */
    public void filtrar(String texto) {
        String procura = normalizar(texto);
        visiveis.clear();
        for (Paragem p : todas) {
            if (procura.isEmpty() || normalizar(p.nome).contains(procura)) visiveis.add(p);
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
        Paragem p = visiveis.get(position);
        h.tvNome.setText(p.nome);
        h.tvLinhas.setText(p.linhas);
        h.tvProxima.setText(p.proxima);
        h.itemView.setOnClickListener(v -> listener.onClick(p));
    }

    @Override
    public int getItemCount() {
        return visiveis.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvNome, tvLinhas, tvProxima;

        VH(@NonNull View v) {
            super(v);
            tvNome = v.findViewById(R.id.tv_stop_name);
            tvLinhas = v.findViewById(R.id.tv_stop_lines);
            tvProxima = v.findViewById(R.id.tv_stop_eta);
        }
    }
}
