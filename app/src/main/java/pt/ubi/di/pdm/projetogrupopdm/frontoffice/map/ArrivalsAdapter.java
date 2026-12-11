package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetogrupopdm.R;

public class ArrivalsAdapter extends RecyclerView.Adapter<ArrivalsAdapter.ArrivalViewHolder> {

    public static class ArrivalItem {
        public final String linhaCodigo;
        public final String linhaNome;
        public final String linhaCor;
        public final String horaTeorica;
        public final String horaReal;
        public final int minutosFalta;
        public final boolean temAtraso;

        public ArrivalItem(String linhaCodigo, String linhaNome, String linhaCor,
                           String horaTeorica, String horaReal, int minutosFalta, boolean temAtraso) {
            this.linhaCodigo = linhaCodigo;
            this.linhaNome = linhaNome;
            this.linhaCor = linhaCor;
            this.horaTeorica = horaTeorica;
            this.horaReal = horaReal;
            this.minutosFalta = minutosFalta;
            this.temAtraso = temAtraso;
        }
    }

    private List<ArrivalItem> items = new ArrayList<>();

    public void setItems(List<ArrivalItem> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ArrivalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_fo_arrival, parent, false);
        return new ArrivalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ArrivalViewHolder holder, int position) {
        ArrivalItem item = items.get(position);

        holder.tvStopName.setText("Linha " + item.linhaCodigo + " · " + item.linhaNome);

        if (holder.dotView != null && holder.dotView.getBackground() instanceof GradientDrawable) {
            try {
                ((GradientDrawable) holder.dotView.getBackground().mutate())
                        .setColor(Color.parseColor(item.linhaCor));
            } catch (Exception ignored) {
            }
        }

        if (item.temAtraso) {
            holder.tvTheoreticalTime.setVisibility(View.VISIBLE);
            holder.tvTheoreticalTime.setText(item.horaTeorica);
            holder.tvTheoreticalTime.setPaintFlags(
                    holder.tvTheoreticalTime.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvRealTime.setText(item.horaReal + " (atraso)");
        } else {
            holder.tvTheoreticalTime.setVisibility(View.GONE);
            holder.tvTheoreticalTime.setPaintFlags(
                    holder.tvTheoreticalTime.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvRealTime.setText(item.horaTeorica);
        }

        if (item.minutosFalta <= 0) {
            holder.tvEta.setText("A chegar");
        } else if (item.minutosFalta < 60) {
            holder.tvEta.setText("daqui a " + item.minutosFalta + " min");
        } else {
            int h = item.minutosFalta / 60;
            int m = item.minutosFalta % 60;
            holder.tvEta.setText(m > 0 ? "daqui a " + h + "h " + m + "m" : "daqui a " + h + "h");
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ArrivalViewHolder extends RecyclerView.ViewHolder {
        final View dotView;
        final TextView tvStopName;
        final TextView tvTheoreticalTime;
        final TextView tvRealTime;
        final TextView tvEta;

        ArrivalViewHolder(@NonNull View itemView) {
            super(itemView);
            dotView = ((ViewGroup) itemView).getChildAt(0);
            tvStopName = itemView.findViewById(R.id.tv_stop_name);
            tvTheoreticalTime = itemView.findViewById(R.id.tv_theoretical_time);
            tvRealTime = itemView.findViewById(R.id.tv_real_time);
            tvEta = itemView.findViewById(R.id.tv_eta);
        }
    }
}