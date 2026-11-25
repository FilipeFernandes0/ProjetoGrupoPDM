package pt.ubi.di.pdm.projetogrupopdm.frontoffice.wallet;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import pt.ubi.di.pdm.projetogrupopdm.R;

/** Mockup 06 · Recompensa ativada (sobe de baixo depois de trocar pontos). */
public class RewardDialogFragment extends BottomSheetDialogFragment {

    private static final String ARG_TITULO = "titulo";
    private static final String ARG_CODIGO = "codigo";
    private static final String ARG_SALDO = "saldo";

    public static RewardDialogFragment newInstance(String titulo, String codigo, String saldoDepois) {
        RewardDialogFragment f = new RewardDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TITULO, titulo);
        args.putString(ARG_CODIGO, codigo);
        args.putString(ARG_SALDO, saldoDepois);
        f.setArguments(args);
        return f;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_fo_reward, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle a = requireArguments();

        ((TextView) view.findViewById(R.id.tv_reward_name)).setText(a.getString(ARG_TITULO));
        ((TextView) view.findViewById(R.id.tv_reward_code)).setText(a.getString(ARG_CODIGO));
        ((TextView) view.findViewById(R.id.tv_balance_after))
                .setText(getString(R.string.fo_points_with_unit, a.getString(ARG_SALDO)));

        view.findViewById(R.id.btn_close_reward).setOnClickListener(v -> dismiss());
    }
}
