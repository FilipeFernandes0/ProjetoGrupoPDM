package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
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
import com.google.android.material.textfield.TextInputEditText;

import pt.ubi.di.pdm.projetogrupopdm.R;

/** Mockup 04 · Reporte rápido. Envia através do MapViewModel. */
public class CreateReportBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_TIPO = "tipo";

    public static CreateReportBottomSheet newInstance(String tipo) {
        CreateReportBottomSheet sheet = new CreateReportBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_TIPO, tipo);
        sheet.setArguments(args);
        return sheet;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottomsheet_fo_create_report, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MapViewModel viewModel = new ViewModelProvider(requireActivity()).get(MapViewModel.class);

        String tipo = requireArguments().getString(ARG_TIPO, TipoReporteUi.ATRASO);

        TextView tvTipo = view.findViewById(R.id.tv_report_type);
        ImageView ivIcone = view.findViewById(R.id.iv_report_icon);
        TextView tvParagem = view.findViewById(R.id.tv_context_stop);
        TextInputEditText etNota = view.findViewById(R.id.et_note);

        tvTipo.setText(TipoReporteUi.texto(tipo));
        ivIcone.setImageResource(TipoReporteUi.icone(tipo));
        ivIcone.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), TipoReporteUi.cor(tipo))));

        viewModel.getParagemAtual().observe(getViewLifecycleOwner(), paragem ->
                tvParagem.setText(getString(R.string.fo_context_stop_format, paragem)));

        view.findViewById(R.id.btn_send_report).setOnClickListener(v -> {
            Editable e = etNota.getText();
            viewModel.enviarReporte(tipo, e != null ? e.toString().trim() : "");
        });

        // O ViewModel avisa quando a folha deve fechar (reporte enviado com sucesso)
        viewModel.getFecharFolha().observe(getViewLifecycleOwner(), evento -> {
            if (evento.obterSeNaoTratado() != null) dismiss();
        });
    }
}
