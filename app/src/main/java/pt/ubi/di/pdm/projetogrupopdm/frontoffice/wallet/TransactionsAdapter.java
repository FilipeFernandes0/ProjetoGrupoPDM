package pt.ubi.di.pdm.projetogrupopdm.frontoffice.wallet;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetogrupopdm.R;

/** Linhas dos movimentos de pontos (layout item_fo_transaction). */
public class TransactionsAdapter extends RecyclerView.Adapter<TransactionsAdapter.VH> {

    public static class Movimento {
        final String descricao;
        final String quando;
        final int pontos;   // positivo = ganho, negativo = gasto

        public Movimento(String descricao, String quando, int pontos) {
            this.descricao = descricao;
            this.quando = quando;
            this.pontos = pontos;
        }
    }

    private final List<Movimento> itens = new ArrayList<>();

    public TransactionsAdapter(List<Movimento> itens) {
        this.itens.addAll(itens);
    }

    /** Substitui a lista de movimentos (chamado quando o ViewModel muda). */
    public void setItens(List<Movimento> novos) {
        itens.clear();
        if (novos != null) itens.addAll(novos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fo_transaction, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Movimento m = itens.get(position);
        Context ctx = h.itemView.getContext();
        boolean ganho = m.pontos > 0;

        h.tvDescricao.setText(m.descricao);
        h.tvQuando.setText(m.quando);
        h.tvPontos.setText(ganho ? "+" + m.pontos : "−" + Math.abs(m.pontos));

        int cor = ContextCompat.getColor(ctx, ganho ? R.color.fo_emerald_dark : R.color.fo_text_secondary);
        h.tvPontos.setTextColor(cor);
        h.ivIcone.setImageResource(ganho ? R.drawable.ic_fo_trend : R.drawable.ic_fo_gift);
        h.ivIcone.setBackgroundResource(ganho ? R.drawable.bg_fo_circle_soft : R.drawable.bg_fo_circle_grey);
        h.ivIcone.setImageTintList(ColorStateList.valueOf(cor));
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView ivIcone;
        final TextView tvDescricao, tvQuando, tvPontos;

        VH(@NonNull View v) {
            super(v);
            ivIcone = v.findViewById(R.id.iv_tx_icon);
            tvDescricao = v.findViewById(R.id.tv_tx_label);
            tvQuando = v.findViewById(R.id.tv_tx_date);
            tvPontos = v.findViewById(R.id.tv_tx_points);
        }
    }
}
