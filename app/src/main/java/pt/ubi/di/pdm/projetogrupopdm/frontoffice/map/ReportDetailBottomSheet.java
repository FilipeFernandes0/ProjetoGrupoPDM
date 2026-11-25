package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import pt.ubi.di.pdm.projetogrupopdm.R;

/** Mockup 03 · Detalhe de um alerta. Dados e ações no MapViewModel. */
public class ReportDetailBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_ID = "id_alerta";

    public static ReportDetailBottomSheet newInstance(long idAlerta) {
        ReportDetailBottomSheet sheet = new ReportDetailBottomSheet();
        Bundle args = new Bundle();
        args.putLong(ARG_ID, idAlerta);
        sheet.setArguments(args);
        return sheet;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottomsheet_fo_report_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MapViewModel viewModel = new ViewModelProvider(requireActivity()).get(MapViewModel.class);
        long id = requireArguments().getLong(ARG_ID);

        ImageView ivIcone = view.findViewById(R.id.iv_type_icon);
        TextView tvTitulo = view.findViewById(R.id.tv_type_title);
        TextView tvLocal = view.findViewById(R.id.tv_location);
        TextView tvTexto = view.findViewById(R.id.tv_description);
        TextView tvIniciais = view.findViewById(R.id.tv_author_initials);
        TextView tvAutor = view.findViewById(R.id.tv_author);
        TextView tvConfirmacoes = view.findViewById(R.id.tv_confirmations);
        View selo = view.findViewById(R.id.tv_verified);
        View blocoProgresso = view.findViewById(R.id.layout_verify_progress);
        TextView tvFaltam = view.findViewById(R.id.tv_verify_hint);
        LinearProgressIndicator progresso = view.findViewById(R.id.progress_verify);
        MaterialButton btnConfirmar = view.findViewById(R.id.btn_confirm);

        btnConfirmar.setOnClickListener(v -> viewModel.confirmarAlerta(id));
        view.findViewById(R.id.btn_dismiss).setOnClickListener(v -> viewModel.marcarResolvido(id));

        // Sempre que a lista de alertas muda (ex.: nova confirmação), volta a desenhar
        viewModel.getAlertas().observe(getViewLifecycleOwner(), lista -> {
            MapViewModel.Alerta a = viewModel.procurarAlerta(id);
            if (a == null) return;

            tvTitulo.setText(TipoReporteUi.texto(a.tipo));
            ivIcone.setImageResource(TipoReporteUi.icone(a.tipo));
            ivIcone.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), TipoReporteUi.cor(a.tipo))));
            tvLocal.setText(getString(R.string.fo_location_ago, a.paragem, a.quando));
            tvTexto.setText(a.texto);
            tvIniciais.setText(a.iniciais);
            tvAutor.setText(a.autor);
            tvConfirmacoes.setText(getString(R.string.fo_confirmations, a.confirmacoes));

            selo.setVisibility(a.verificado ? View.VISIBLE : View.GONE);
            blocoProgresso.setVisibility(a.verificado ? View.GONE : View.VISIBLE);
            int faltam = Math.max(0, MapViewModel.CONFIRMACOES_PARA_VERIFICAR - a.confirmacoes);
            tvFaltam.setText(getString(R.string.fo_verify_missing, faltam));
            progresso.setMax(MapViewModel.CONFIRMACOES_PARA_VERIFICAR);
            progresso.setProgress(Math.min(a.confirmacoes, MapViewModel.CONFIRMACOES_PARA_VERIFICAR));

            boolean podeConfirmar = !a.meu && !viewModel.jaConfirmou(a.id);
            btnConfirmar.setEnabled(podeConfirmar);
            btnConfirmar.setAlpha(podeConfirmar ? 1f : 0.5f);
            if (viewModel.jaConfirmou(a.id)) btnConfirmar.setText(R.string.fo_confirmed);
        });

        viewModel.getFecharFolha().observe(getViewLifecycleOwner(), evento -> {
            if (evento.obterSeNaoTratado() != null) dismiss();
        });
    }
}
