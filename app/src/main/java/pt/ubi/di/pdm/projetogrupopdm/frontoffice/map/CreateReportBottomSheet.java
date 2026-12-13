package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.util.Log;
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

import java.util.List;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.api.ReportsApi;
import pt.ubi.di.pdm.projetogrupopdm.api.SupabaseClient;
import pt.ubi.di.pdm.projetogrupopdm.api.dto.ReportRequest;
import pt.ubi.di.pdm.projetogrupopdm.common.SessionManager;
import pt.ubi.di.pdm.projetogrupopdm.common.model.Report;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Mockup 04 · Reporte rápido. Recebe o tipo escolhido no carrossel e a paragem atual. */
public class CreateReportBottomSheet extends BottomSheetDialogFragment {

    public static final String TIPO_ATRASO = "atraso";
    public static final String TIPO_LOTACAO = "lotacao";
    public static final String TIPO_INSEGURANCA = "inseguranca";
    public static final String TIPO_LIMPEZA = "limpeza";
    public static final String TIPO_CONDUCAO = "conducao";

    private static final String ARG_TIPO = "tipo";
    private static final String ARG_PARAGEM_ID = "paragem_id";

    public static CreateReportBottomSheet newInstance(String tipo) {
        return newInstance(tipo, 8L); // Valor por omissão caso não seja passada paragem
    }

    public static CreateReportBottomSheet newInstance(String tipo, long paragemId) {
        CreateReportBottomSheet sheet = new CreateReportBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_TIPO, tipo);
        args.putLong(ARG_PARAGEM_ID, paragemId);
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
        long paragemIdAtual = getArguments() != null ? getArguments().getLong(ARG_PARAGEM_ID, 8L) : 8L;

        TextView tvTipo = view.findViewById(R.id.tv_report_type);
        ImageView ivIcone = view.findViewById(R.id.iv_report_icon);
        TextInputEditText etNota = view.findViewById(R.id.et_note);

        // Texto, ícone, cor e ID correspondente na tabela tipos_reporte do Supabase
        int texto, icone, cor;
        long tipoIdSelecionado;
        switch (tipo) {
            case TIPO_LOTACAO:
                texto = R.string.fo_type_lotacao;
                icone = R.drawable.ic_fo_users;
                cor = R.color.fo_type_lotacao;
                tipoIdSelecionado = 2L;
                break;
            case TIPO_INSEGURANCA:
                texto = R.string.fo_type_inseguranca;
                icone = R.drawable.ic_fo_shield;
                cor = R.color.fo_type_inseguranca;
                tipoIdSelecionado = 3L;
                break;
            case TIPO_LIMPEZA:
                texto = R.string.fo_type_limpeza;
                icone = R.drawable.ic_fo_sparkles;
                cor = R.color.fo_type_limpeza;
                tipoIdSelecionado = 4L;
                break;
            case TIPO_CONDUCAO:
                texto = R.string.fo_type_conducao;
                icone = R.drawable.ic_fo_thumbs;
                cor = R.color.fo_type_conducao;
                tipoIdSelecionado = 5L;
                break;
            default:
                texto = R.string.fo_type_atraso;
                icone = R.drawable.ic_fo_clock;
                cor = R.color.fo_type_atraso;
                tipoIdSelecionado = 1L;
                break;
        }
        tvTipo.setText(texto);
        ivIcone.setImageResource(icone);
        ivIcone.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), cor)));

        View btnSend = view.findViewById(R.id.btn_send_report);
        btnSend.setOnClickListener(v -> {
            Editable e = etNota.getText();
            String nota = e != null ? e.toString().trim() : "";

            if (paragemIdAtual <= 0 || tipoIdSelecionado <= 0) {
                Toast.makeText(requireContext(), "Seleciona a paragem e o tipo de reporte.", Toast.LENGTH_SHORT).show();
                return;
            }

            SessionManager session = new SessionManager(requireContext());
            String userId = session.getUserId();
            if (userId == null || userId.isEmpty()) {
                Toast.makeText(requireContext(), "Sessão inválida. Inicia sessão novamente.", Toast.LENGTH_SHORT).show();
                return;
            }

            btnSend.setEnabled(false);

            ReportRequest request = new ReportRequest(userId, paragemIdAtual, tipoIdSelecionado, nota);
            ReportsApi api = SupabaseClient.getClient(requireContext()).create(ReportsApi.class);
            //aqui envia o reporte
            api.criarReporte("*", request).enqueue(new Callback<List<Report>>() {
                @Override
                public void onResponse(@NonNull Call<List<Report>> call,
                                       @NonNull Response<List<Report>> response) {
                    if (!isAdded()) return;

                    if (response.isSuccessful()) {
                        Toast.makeText(requireContext(), R.string.fo_toast_report_sent, Toast.LENGTH_SHORT).show();
                        getParentFragmentManager().setFragmentResult("reporte_criado", new Bundle());
                        dismiss();
                    } else {
                        btnSend.setEnabled(true);
                        String detalheErro = "";
                        try {
                            if (response.errorBody() != null) {
                                detalheErro = response.errorBody().string();
                            }
                        } catch (Exception ignored) { }
                        Log.e("CreateReport", "Erro Supabase (" + response.code() + "): " + detalheErro);
                        Toast.makeText(requireContext(), "Erro ao enviar (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<List<Report>> call, @NonNull Throwable t) {
                    if (!isAdded()) return;
                    btnSend.setEnabled(true);
                    Log.e("CreateReport", "Falha de rede", t);
                    Toast.makeText(requireContext(), "Sem ligação ao servidor.", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}