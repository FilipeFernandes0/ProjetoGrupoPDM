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
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.common.SessionManager;

/** Mockup 05 · Carteira: saldo, Inquérito Flash, loja e movimentos. */
public class WalletFragment extends Fragment {

    private static final int PONTOS_PROXIMO_NIVEL = 1500;

    // TODO: o saldo e as listas devem vir do WalletRepository / Supabase.
    private int saldo;          // vem da conta: uma conta nova começa com 0
    private SessionManager sessao;
    private View tvSemMovimentos;
    private int opcaoEscolhida = -1;

    private TextView tvSaldo;
    private LinearProgressIndicator progressNivel;
    private TextView tvProximoNivel;
    private RewardsAdapter rewardsAdapter;
    private TransactionsAdapter transactionsAdapter;
    private final List<TransactionsAdapter.Movimento> movimentos = new ArrayList<>();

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

        sessao = new SessionManager(requireContext());
        saldo = sessao.getPoints();

        tvSaldo = view.findViewById(R.id.tv_wallet_points);
        progressNivel = view.findViewById(R.id.progress_level);
        tvProximoNivel = view.findViewById(R.id.tv_level_next);

        configurarInquerito(view);
        configurarLoja(view);
        configurarMovimentos(view);
        atualizarSaldo();
    }

    // ---------- Inquérito Flash ----------
    private static final int PRIMEIRA_OPCAO_INSEGURA = 3;   // índice de "Inseguro"

    private void configurarInquerito(View view) {
        ChipGroup grupoMotivos = view.findViewById(R.id.chip_group_reasons);
        Chip chipOutra = view.findViewById(R.id.chip_reason_other);
        View campoOutra = view.findViewById(R.id.til_survey_other);
        TextInputEditText etOutra = view.findViewById(R.id.et_survey_other);

        for (int i = 0; i < idsOpcoes.length; i++) {
            final int indice = i;
            view.findViewById(idsOpcoes[i]).setOnClickListener(v -> {
                opcaoEscolhida = indice;
                pintarOpcoes(view);

                // Os motivos só aparecem para "Inseguro" e "Muito inseguro"
                boolean inseguro = indice >= PRIMEIRA_OPCAO_INSEGURA;
                grupoMotivos.setVisibility(inseguro ? View.VISIBLE : View.GONE);
                if (!inseguro) {
                    grupoMotivos.clearCheck();
                    campoOutra.setVisibility(View.GONE);
                }
            });
        }
        pintarOpcoes(view);

        // "Outra" mostra/esconde o campo de texto livre (opcional)
        chipOutra.setOnCheckedChangeListener((chip, marcado) -> {
            campoOutra.setVisibility(marcado ? View.VISIBLE : View.GONE);
            if (!marcado && etOutra.getText() != null) etOutra.getText().clear();
        });

        MaterialButton btnResponder = view.findViewById(R.id.btn_survey_answer);
        btnResponder.setOnClickListener(v -> {
            if (opcaoEscolhida < 0) {
                Toast.makeText(requireContext(), R.string.fo_toast_choose_option, Toast.LENGTH_SHORT).show();
                return;
            }

            // Motivos escolhidos (pode ser mais do que um) e o texto de "Outra", se houver
            List<String> motivos = new ArrayList<>();
            for (int id : grupoMotivos.getCheckedChipIds()) {
                Chip c = view.findViewById(id);
                motivos.add(c.getText().toString());
            }
            String textoOutra = etOutra.getText() != null ? etOutra.getText().toString().trim() : "";

            // TODO: enviar para o Supabase (RespostaInqueritoRequest) com:
            //       opcaoEscolhida + 1 (1..5), motivos e textoOutra (pode ir vazio).
            adicionarPontos(50, getString(R.string.fo_tx_survey));
            btnResponder.setEnabled(false);
            btnResponder.setText(R.string.fo_survey_answered);
            Toast.makeText(requireContext(), R.string.fo_toast_survey_done, Toast.LENGTH_SHORT).show();
        });
    }

    private void pintarOpcoes(View view) {
        for (int i = 0; i < idsOpcoes.length; i++) {
            view.findViewById(idsOpcoes[i]).setBackgroundResource(
                    i == opcaoEscolhida ? R.drawable.bg_fo_option_selected : R.drawable.bg_fo_option);
        }
    }

    // ---------- Loja ----------
    private void configurarLoja(View view) {
        List<RewardsAdapter.Recompensa> lista = new ArrayList<>();
        lista.add(new RewardsAdapter.Recompensa("Bilhete grátis · Linha UBI", "Válido 30 dias", 300, R.drawable.ic_fo_ticket));
        lista.add(new RewardsAdapter.Recompensa("10% de desconto no passe mensal", "Aplicado no próximo mês", 800, R.drawable.ic_fo_coins));
        lista.add(new RewardsAdapter.Recompensa("Vale 5 € · Comércio local", "Rua Direita e Centro Histórico", 600, R.drawable.ic_fo_gift));
        lista.add(new RewardsAdapter.Recompensa("Vale 3 € · Produtos da Serra", "Queijo e enchidos locais", 400, R.drawable.ic_fo_gift));

        rewardsAdapter = new RewardsAdapter(lista, this::trocarRecompensa);
        RecyclerView rv = view.findViewById(R.id.rv_rewards);
        rv.setAdapter(rewardsAdapter);
    }

    private void trocarRecompensa(RewardsAdapter.Recompensa r) {
        if (saldo < r.custo) {
            Toast.makeText(requireContext(), R.string.fo_toast_no_points, Toast.LENGTH_SHORT).show();
            return;
        }
        // TODO: pedir a troca ao Supabase (RedeemRequest) e usar o código devolvido.
        adicionarPontos(-r.custo, r.titulo);
        RewardDialogFragment.newInstance(r.titulo, gerarCodigo(), formatar(saldo))
                .show(getChildFragmentManager(), "reward");
    }

    // ---------- Movimentos ----------
    private void configurarMovimentos(View view) {
        // TODO: ir buscar os movimentos da conta ao Supabase. Conta nova = lista vazia.
        tvSemMovimentos = view.findViewById(R.id.tv_moves_empty);

        transactionsAdapter = new TransactionsAdapter(movimentos);
        RecyclerView rv = view.findViewById(R.id.rv_transactions);
        rv.setAdapter(transactionsAdapter);
    }

    // ---------- Saldo ----------
    private void adicionarPontos(int pontos, String descricao) {
        saldo += pontos;
        movimentos.add(0, new TransactionsAdapter.Movimento(descricao, getString(R.string.fo_tx_now), pontos));
        transactionsAdapter.notifyItemInserted(0);
        sessao.savePoints(saldo);
        atualizarSaldo();
    }

    private void atualizarSaldo() {
        tvSaldo.setText(formatar(saldo));
        progressNivel.setProgress(Math.min(saldo, PONTOS_PROXIMO_NIVEL));
        int falta = PONTOS_PROXIMO_NIVEL - saldo;
        tvProximoNivel.setText(falta > 0
                ? getString(R.string.fo_level_missing, formatar(falta))
                : getString(R.string.fo_level_reached));
        rewardsAdapter.setSaldo(saldo);
        tvSemMovimentos.setVisibility(movimentos.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private String formatar(int valor) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-PT")).format(valor);
    }

    private String gerarCodigo() {
        String letras = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        Random r = new Random();
        StringBuilder sb = new StringBuilder("UT-");
        for (int i = 0; i < 5; i++) sb.append(letras.charAt(r.nextInt(letras.length())));
        return sb.toString();
    }
}
