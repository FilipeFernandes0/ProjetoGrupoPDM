package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetogrupopdm.R;

/** Lista de paragens com o tempo de chegada (layout item_fo_arrival). */
public class ArrivalsAdapter extends RecyclerView.Adapter<ArrivalsAdapter.VH> {

    /** Uma linha da lista. */
    public static class Chegada {
        final String paragem;
        final String horaTeorica;
        final String horaReal;
        final String eta;
        final boolean jaPassou;

        public Chegada(String paragem, String horaTeorica, String horaReal, String eta) {
            this.paragem = paragem;
            this.horaTeorica = horaTeorica;
            this.horaReal = horaReal;
            this.eta = eta;
            this.jaPassou = false;
        }

        private Chegada(String paragem) {
            this.paragem = paragem;
            this.horaTeorica = null;
            this.horaReal = null;
            this.eta = null;
            this.jaPassou = true;
        }

        public static Chegada passou(String paragem) {
            return new Chegada(paragem);
        }

        boolean atrasado() {
            return !jaPassou && horaTeorica != null && !horaTeorica.equals(horaReal);
        }
    }

    private final List<Chegada> itens = new ArrayList<>();

    public ArrivalsAdapter(List<Chegada> itens) {
        this.itens.addAll(itens);
    }

    /** Substitui a lista (chamado quando o ViewModel muda). */
    public void setItens(List<Chegada> novas) {
        itens.clear();
        if (novas != null) itens.addAll(novas);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fo_arrival, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Chegada c = itens.get(position);
        h.tvNome.setText(c.paragem);

        if (c.jaPassou) {
            h.itemView.setAlpha(0.5f);
            h.tvTeorica.setVisibility(View.GONE);
            h.tvEta.setVisibility(View.GONE);
            h.tvReal.setText(R.string.fo_arrival_passed);
            h.tvReal.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.fo_text_secondary));
            return;
        }

        h.itemView.setAlpha(1f);
        h.tvEta.setVisibility(View.VISIBLE);
        h.tvEta.setText(c.eta);
        h.tvReal.setText(c.horaReal);

        if (c.atrasado()) {
            // Mostra o horário teórico riscado e o real a laranja
            h.tvTeorica.setVisibility(View.VISIBLE);
            h.tvTeorica.setText(c.horaTeorica);
            h.tvTeorica.setPaintFlags(h.tvTeorica.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            h.tvReal.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.fo_type_atraso));
        } else {
            h.tvTeorica.setVisibility(View.GONE);
            h.tvReal.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.fo_emerald_dark));
        }
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvNome, tvTeorica, tvReal, tvEta;

        VH(@NonNull View v) {
            super(v);
            tvNome = v.findViewById(R.id.tv_stop_name);
            tvTeorica = v.findViewById(R.id.tv_theoretical_time);
            tvReal = v.findViewById(R.id.tv_real_time);
            tvEta = v.findViewById(R.id.tv_eta);
        }
    }
}
