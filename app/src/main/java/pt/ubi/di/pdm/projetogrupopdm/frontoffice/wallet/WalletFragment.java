package pt.ubi.di.pdm.projetogrupopdm.frontoffice.wallet;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.Locale;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.common.SessionManager;

/** Carteira: saldo de U-Points, loja de recompensas e movimentos vindos da BD. */
public class WalletFragment extends Fragment {

    private int saldo;
    private SessionManager sessao;

    private TextView tvSaldo;
    private View tvSemMovimentos;
    private RewardsAdapter rewardsAdapter;
    private TransactionsAdapter transactionsAdapter;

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

        aplicarInsetsTopo(view);

        sessao = new SessionManager(requireContext());
        saldo = sessao.getPoints();

        tvSaldo = view.findViewById(R.id.tv_wallet_points);
        tvSemMovimentos = view.findViewById(R.id.tv_moves_empty);

        configurarLoja(view);
        configurarMovimentos(view);
        atualizarUI();
        carregarDadosCarteira();
    }

    private void aplicarInsetsTopo(View rootView) {
        View header = rootView.findViewById(R.id.wallet_header);
        if (header == null) return;
        int baseTop = header.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(header, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(v.getPaddingLeft(), baseTop + bars.top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
    }

    /** Vai buscar saldo, recompensas e movimentos reais ao Supabase. */
    private void carregarDadosCarteira() {
        // TODO: Ligar ao WalletRepository / Supabase:
        //       1. Atualizar saldo real do perfil (profiles.pontos) -> saldo = ...; atualizarUI();
        //       2. Carregar recompensas ativas (tabela 'recompensas') -> rewardsAdapter.setItens(...)
        //       3. Carregar movimentos do utilizador (tabela 'point_transactions') -> transactionsAdapter.setItens(...)
    }

    private void configurarLoja(View view) {
        rewardsAdapter = new RewardsAdapter(this::trocarRecompensa);
        RecyclerView rv = view.findViewById(R.id.rv_rewards);
        rv.setAdapter(rewardsAdapter);
    }

    private void trocarRecompensa(RewardsAdapter.Recompensa r) {
        if (saldo < r.custo) {
            Toast.makeText(requireContext(), R.string.fo_toast_no_points, Toast.LENGTH_SHORT).show();
            return;
        }

        // TODO: Registar o resgate no Supabase (tabela 'resgates' / RPC) com r.id.
        //       No onSuccess, atualizar saldo real e abrir RewardDialogFragment com o código devolvido pela BD:
        //       RewardDialogFragment.newInstance(r.titulo, codigoRealDaBD, formatar(novoSaldo))
        //               .show(getChildFragmentManager(), "reward");
    }

    private void configurarMovimentos(View view) {
        transactionsAdapter = new TransactionsAdapter();
        RecyclerView rv = view.findViewById(R.id.rv_transactions);
        rv.setAdapter(transactionsAdapter);
    }

    private void atualizarUI() {
        tvSaldo.setText(formatar(saldo));
        rewardsAdapter.setSaldo(saldo);
        tvSemMovimentos.setVisibility(transactionsAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private String formatar(int valor) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-PT")).format(valor);
    }
}