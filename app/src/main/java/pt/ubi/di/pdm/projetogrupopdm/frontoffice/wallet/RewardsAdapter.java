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

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetogrupopdm.R;

/** Cartões da loja de recompensas (layout item_fo_reward), em grelha de 2. */
public class RewardsAdapter extends RecyclerView.Adapter<RewardsAdapter.VH> {

    public static class Recompensa {
        final long id;
        final String titulo;
        final String subtitulo;
        final int custo;
        final int icone;

        public Recompensa(long id, String titulo, String subtitulo, int custo, int icone) {
            this.id = id;
            this.titulo = titulo;
            this.subtitulo = subtitulo;
            this.custo = custo;
            this.icone = icone;
        }
    }

    public interface OnTrocarListener {
        void onTrocar(Recompensa recompensa);
    }

    private final List<Recompensa> itens = new ArrayList<>();
    private final OnTrocarListener listener;
    private int saldo = 0;

    public RewardsAdapter(OnTrocarListener listener) {
        this.listener = listener;
    }

    /** Atualiza a lista com as recompensas reais vindas do Supabase. */
    public void setItens(List<Recompensa> novasRecompensas) {
        itens.clear();
        if (novasRecompensas != null) {
            itens.addAll(novasRecompensas);
        }
        notifyDataSetChanged();
    }

    /** Atualiza o saldo para ativar/desativar os botões. */
    public void setSaldo(int saldo) {
        this.saldo = saldo;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fo_reward, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Recompensa r = itens.get(position);
        Context ctx = h.itemView.getContext();

        h.tvTitulo.setText(r.titulo);
        h.tvSubtitulo.setText(r.subtitulo);
        h.ivIcone.setImageResource(r.icone);
        h.btnTrocar.setText(String.valueOf(r.custo));

        boolean chega = saldo >= r.custo;
        h.btnTrocar.setEnabled(chega);
        h.btnTrocar.setAlpha(1f);

        int corFundo = ContextCompat.getColor(ctx, chega ? R.color.fo_emerald_dark : R.color.fo_border);
        int corConteudo = ContextCompat.getColor(ctx, chega ? R.color.fo_surface : R.color.fo_text_secondary);

        h.btnTrocar.setBackgroundTintList(ColorStateList.valueOf(corFundo));
        h.btnTrocar.setTextColor(corConteudo);
        h.btnTrocar.setIconTint(ColorStateList.valueOf(corConteudo));

        h.btnTrocar.setOnClickListener(v -> {
            if (listener != null) listener.onTrocar(r);
        });
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView ivIcone;
        final TextView tvTitulo, tvSubtitulo;
        final MaterialButton btnTrocar;

        VH(@NonNull View v) {
            super(v);
            ivIcone = v.findViewById(R.id.iv_reward_icon);
            tvTitulo = v.findViewById(R.id.tv_reward_title);
            tvSubtitulo = v.findViewById(R.id.tv_reward_subtitle);
            btnTrocar = v.findViewById(R.id.btn_redeem);
        }
    }
}