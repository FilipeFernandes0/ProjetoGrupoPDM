package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputEditText;

import pt.ubi.di.pdm.projetogrupopdm.R;

/** Mockup 04 · Reporte rápido. Recebe o tipo escolhido no carrossel. */
public class CreateReportBottomSheet extends BottomSheetDialogFragment {

    public static final String TIPO_ATRASO = "atraso";
    public static final String TIPO_LOTACAO = "lotacao";
    public static final String TIPO_INSEGURANCA = "inseguranca";
    public static final String TIPO_LIMPEZA = "limpeza";
    public static final String TIPO_CONDUCAO = "conducao";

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

        String tipo = getArguments() != null ? getArguments().getString(ARG_TIPO, TIPO_ATRASO) : TIPO_ATRASO;

        TextView tvTipo = view.findViewById(R.id.tv_report_type);
        ImageView ivIcone = view.findViewById(R.id.iv_report_icon);
        TextInputEditText etNota = view.findViewById(R.id.et_note);

        // Texto, ícone e cor conforme o tipo
        int texto, icone, cor;
        switch (tipo) {
            case TIPO_LOTACAO:
                texto = R.string.fo_type_lotacao; icone = R.drawable.ic_fo_users; cor = R.color.fo_type_lotacao; break;
            case TIPO_INSEGURANCA:
                texto = R.string.fo_type_inseguranca; icone = R.drawable.ic_fo_shield; cor = R.color.fo_type_inseguranca; break;
            case TIPO_LIMPEZA:
                texto = R.string.fo_type_limpeza; icone = R.drawable.ic_fo_sparkles; cor = R.color.fo_type_limpeza; break;
            case TIPO_CONDUCAO:
                texto = R.string.fo_type_conducao; icone = R.drawable.ic_fo_thumbs; cor = R.color.fo_type_conducao; break;
            default:
                texto = R.string.fo_type_atraso; icone = R.drawable.ic_fo_clock; cor = R.color.fo_type_atraso; break;
        }
        tvTipo.setText(texto);
        ivIcone.setImageResource(icone);
        ivIcone.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), cor)));

        view.findViewById(R.id.btn_send_report).setOnClickListener(v -> {
            Editable e = etNota.getText();
            String nota = e != null ? e.toString().trim() : "";

            // TODO: enviar para o Supabase (ReportsApi / MapRepository) com tipo, nota,
            //       rota e paragem atual. Por agora só confirma ao utilizador.
            Toast.makeText(requireContext(), R.string.fo_toast_report_sent, Toast.LENGTH_SHORT).show();
            dismiss();
        });
    }
}
