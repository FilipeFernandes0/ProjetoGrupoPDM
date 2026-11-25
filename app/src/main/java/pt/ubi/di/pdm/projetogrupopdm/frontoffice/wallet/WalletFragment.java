package pt.ubi.di.pdm.projetogrupopdm.frontoffice.wallet;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetogrupopdm.R;

/**
 * Mockup 05 · Carteira.
 * Só trata do ECRÃ: mostra o que o WalletViewModel tem e avisa-o dos cliques.
 */
public class WalletFragment extends Fragment {

    private WalletViewModel viewModel;

    private TextView tvSaldo;
    private LinearProgressIndicator progressNivel;
    private TextView tvProximoNivel;
    private ChipGroup grupoMotivos;
    private View campoOutra;
    private TextInputEditText etOutra;
    private MaterialButton btnResponder;
    private RewardsAdapter rewardsAdapter;
    private TransactionsAdapter transactionsAdapter;

    private final int[] idsOpcoes = {
            R.id.opt_survey_1, R.id.opt_survey_2, R.id.opt_survey_3, R.id.opt_survey_4, R.id.opt_survey_5
    };

    public WalletFragment() {
        // Construtor vazio obrigatório para Fragments
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wallet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Âmbito da Activity: partilhado com o MapFragment (cartão de pontos)
        viewModel = new ViewModelProvider(requireActivity()).get(WalletViewModel.class);

        ligarViews(view);
        ligarCliques(view);
        observar(view);
    }

    // ---------- 1) Encontrar as views ----------
    private void ligarViews(View view) {
        tvSaldo = view.findViewById(R.id.tv_wallet_points);
        progressNivel = view.findViewById(R.id.progress_level);
        tvProximoNivel = view.findViewById(R.id.tv_level_next);
        grupoMotivos = view.findViewById(R.id.chip_group_reasons);
        campoOutra = view.findViewById(R.id.til_survey_other);
        etOutra = view.findViewById(R.id.et_survey_other);
        btnResponder = view.findViewById(R.id.btn_survey_answer);

        rewardsAdapter = new RewardsAdapter(new ArrayList<>(), r -> viewModel.trocarRecompensa(r));
        RecyclerView rvLoja = view.findViewById(R.id.rv_rewards);
        rvLoja.setAdapter(rewardsAdapter);

        transactionsAdapter = new TransactionsAdapter(new ArrayList<>());
        RecyclerView rvMov = view.findViewById(R.id.rv_transactions);
        rvMov.setAdapter(transactionsAdapter);
    }

    // ---------- 2) Cliques → ViewModel ----------
    private void ligarCliques(View view) {
        for (int i = 0; i < idsOpcoes.length; i++) {
            final int indice = i;
            view.findViewById(idsOpcoes[i]).setOnClickListener(v -> viewModel.escolherOpcao(indice));
        }

        Chip chipOutra = view.findViewById(R.id.chip_reason_other);
        chipOutra.setOnCheckedChangeListener((chip, marcado) -> {
            campoOutra.setVisibility(marcado ? View.VISIBLE : View.GONE);
            if (!marcado && etOutra.getText() != null) etOutra.getText().clear();
        });

        btnResponder.setOnClickListener(v -> {
            List<String> motivos = new ArrayList<>();
            for (int id : grupoMotivos.getCheckedChipIds()) {
                Chip c = view.findViewById(id);
                motivos.add(c.getText().toString());
            }
            String texto = etOutra.getText() != null ? etOutra.getText().toString().trim() : "";
            viewModel.responderInquerito(motivos, texto);
        });
    }

    // ---------- 3) ViewModel → ecrã ----------
    private void observar(View view) {
        viewModel.getSaldo().observe(getViewLifecycleOwner(), saldo -> {
            tvSaldo.setText(WalletViewModel.formatar(saldo));
            progressNivel.setProgress(Math.min(saldo, WalletViewModel.PONTOS_PROXIMO_NIVEL));
            int falta = WalletViewModel.PONTOS_PROXIMO_NIVEL - saldo;
            tvProximoNivel.setText(falta > 0
                    ? getString(R.string.fo_level_missing, WalletViewModel.formatar(falta))
                    : getString(R.string.fo_level_reached));
            rewardsAdapter.setSaldo(saldo);
        });

        viewModel.getRecompensas().observe(getViewLifecycleOwner(), rewardsAdapter::setItens);
        viewModel.getMovimentos().observe(getViewLifecycleOwner(), transactionsAdapter::setItens);

        viewModel.getOpcaoEscolhida().observe(getViewLifecycleOwner(), opcao -> {
            for (int i = 0; i < idsOpcoes.length; i++) {
                view.findViewById(idsOpcoes[i]).setBackgroundResource(
                        i == opcao ? R.drawable.bg_fo_option_selected : R.drawable.bg_fo_option);
            }
            // Os motivos só aparecem para "Inseguro" e "Muito inseguro"
            boolean inseguro = opcao >= WalletViewModel.PRIMEIRA_OPCAO_INSEGURA;
            grupoMotivos.setVisibility(inseguro ? View.VISIBLE : View.GONE);
            if (!inseguro) {
                grupoMotivos.clearCheck();
                campoOutra.setVisibility(View.GONE);
            }
        });

        viewModel.getInqueritoRespondido().observe(getViewLifecycleOwner(), respondido -> {
            btnResponder.setEnabled(!respondido);
            btnResponder.setText(respondido ? R.string.fo_survey_answered : R.string.fo_btn_answer);
        });

        viewModel.getMensagem().observe(getViewLifecycleOwner(), evento -> {
            Integer textoId = evento.obterSeNaoTratado();
            if (textoId != null) Toast.makeText(requireContext(), textoId, Toast.LENGTH_SHORT).show();
        });

        viewModel.getRecompensaAtivada().observe(getViewLifecycleOwner(), evento -> {
            WalletViewModel.RecompensaAtivada r = evento.obterSeNaoTratado();
            if (r != null) {
                RewardDialogFragment.newInstance(r.titulo, r.codigo, r.saldoDepois)
                        .show(getChildFragmentManager(), "reward");
            }
        });
    }
}
