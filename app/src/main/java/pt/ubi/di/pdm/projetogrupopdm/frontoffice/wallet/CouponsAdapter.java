package pt.ubi.di.pdm.projetogrupopdm.frontoffice.wallet;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Recompensas;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Resgates;

public class CouponsAdapter extends RecyclerView.Adapter<CouponsAdapter.VH> {

    public interface OnCupaoClickListener {
        void onCupaoClick(String titulo, String codigo, String descricao);
    }

    private final List<Resgates> itens = new ArrayList<>();
    private final OnCupaoClickListener listener;

    public CouponsAdapter(OnCupaoClickListener listener) {
        this.listener = listener;
    }

    public void setItens(List<Resgates> novosCupoes) {
        itens.clear();
        if (novosCupoes != null) {
            itens.addAll(novosCupoes);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fo_coupon, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Resgates r = itens.get(position);
        Recompensas rw = r.getRecompensa();
        String titulo = rw != null && rw.getNome() != null ? rw.getNome() : "Recompensa";
        String codigo = r.getCodigo() != null ? r.getCodigo() : "";
        String descricao = rw != null && rw.getDescricao() != null ? rw.getDescricao() : "";

        h.tvTitulo.setText(titulo);
        h.tvCodigo.setText(codigo);
        h.tvDescricao.setText(descricao);

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCupaoClick(titulo, codigo, descricao);
        });
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvTitulo, tvCodigo, tvDescricao;

        VH(@NonNull View v) {
            super(v);
            tvTitulo = v.findViewById(R.id.tv_coupon_title);
            tvCodigo = v.findViewById(R.id.tv_coupon_code);
            tvDescricao = v.findViewById(R.id.tv_coupon_description);
        }
    }
}