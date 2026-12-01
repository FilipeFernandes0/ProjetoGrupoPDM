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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.common.SessionManager;
import pt.ubi.di.pdm.projetogrupopdm.common.model.User;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.PointTransaction;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Recompensas;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Resgates;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.RepoCallback;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository.WalletRepository;

/** Carteira: saldo de U-Points, loja de recompensas e movimentos vindos da BD. */
public class WalletFragment extends Fragment {

    private int saldo;
    private boolean resgateEmCurso = false;
    private SessionManager sessao;
    private WalletRepository walletRepository;
    private View llCouponsSection;
    private CouponsAdapter couponsAdapter;
    private TextView tvSaldo;
    private View tvSemMovimentos;
    private RewardsAdapter rewardsAdapter;
    private TransactionsAdapter transactionsAdapter;

    private final List<Recompensas> recompensasBD = new ArrayList<>();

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
        walletRepository = new WalletRepository(requireContext());
        saldo = sessao.getPoints();

        tvSaldo = view.findViewById(R.id.tv_wallet_points);
        tvSemMovimentos = view.findViewById(R.id.tv_moves_empty);
        llCouponsSection = view.findViewById(R.id.ll_coupons_section);
        configurarCupoes(view);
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

    /** Vai buscar saldo, cupões, recompensas e movimentos reais ao Supabase. */
    private void carregarDadosCarteira() {
        // 1. Saldo real do perfil
        walletRepository.getProfile(new RepoCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isAdded()) return;
                saldo = user.getUPoints();
                sessao.savePoints(saldo);
                atualizarUI();
            }

            @Override
            public void onError(String message) {
                // Mantém o saldo em cache da sessão se falhar a rede
            }
        });

        // 2. Cupões já resgatados
        carregarCupoes();

        // 3. Recompensas ativas da loja
        walletRepository.getRewards(new RepoCallback<List<Recompensas>>() {
            @Override
            public void onSuccess(List<Recompensas> lista) {
                if (!isAdded()) return;
                recompensasBD.clear();
                recompensasBD.addAll(lista);

                List<RewardsAdapter.Recompensa> itensUI = new ArrayList<>();
                for (Recompensas r : lista) {
                    itensUI.add(new RewardsAdapter.Recompensa(
                            r.getId(),
                            r.getNome(),
                            r.getDescricao(),
                            r.getCustoPontos(),
                            escolherIcone(r.getTipo())
                    ));
                }
                rewardsAdapter.setItens(itensUI);
                rewardsAdapter.setSaldo(saldo);
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        // 4. Histórico de movimentos
        carregarMovimentos();
    }

    private void carregarCupoes() {
        walletRepository.getCoupons(new RepoCallback<List<Resgates>>() {
            @Override
            public void onSuccess(List<Resgates> lista) {
                if (!isAdded()) return;
                couponsAdapter.setItens(lista);
                llCouponsSection.setVisibility(lista.isEmpty() ? View.GONE : View.VISIBLE);
            }

            @Override
            public void onError(String message) {
                // Mantém o estado atual
            }
        });
    }

    private void carregarMovimentos() {
        walletRepository.getTransactions(new RepoCallback<List<PointTransaction>>() {
            @Override
            public void onSuccess(List<PointTransaction> lista) {
                if (!isAdded()) return;
                List<TransactionsAdapter.Movimento> itensUI = new ArrayList<>();
                for (PointTransaction tx : lista) {
                    itensUI.add(new TransactionsAdapter.Movimento(
                            tx.getTitulo(),
                            formatarData(tx.getCreatedAt()),
                            tx.getPontos()
                    ));
                }
                transactionsAdapter.setItens(itensUI);
                atualizarUI();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                atualizarUI();
            }
        });
    }

    private int escolherIcone(String tipo) {
        if (tipo == null) return R.drawable.ic_fo_gift;
        switch (tipo.toLowerCase(Locale.ROOT).trim()) {
            case "bilhete":
                return R.drawable.ic_fo_ticket;
            case "desconto":
                return R.drawable.ic_fo_coins;
            case "cupao":
            default:
                return R.drawable.ic_fo_gift;
        }
    }

    private void configurarLoja(View view) {
        rewardsAdapter = new RewardsAdapter(this::trocarRecompensa);
        RecyclerView rv = view.findViewById(R.id.rv_rewards);
        rv.setAdapter(rewardsAdapter);
    }

    private void trocarRecompensa(RewardsAdapter.Recompensa item) {
        if (resgateEmCurso) return;
        if (saldo < item.custo) {
            Toast.makeText(requireContext(), R.string.fo_toast_no_points, Toast.LENGTH_SHORT).show();
            return;
        }

        Recompensas modeloReal = encontrarRecompensaBD(item.id);
        if (modeloReal == null) return;

        resgateEmCurso = true;
        walletRepository.redeem(modeloReal, new RepoCallback<WalletRepository.RedeemResult>() {
            @Override
            public void onSuccess(WalletRepository.RedeemResult result) {
                resgateEmCurso = false;
                if (!isAdded()) return;

                saldo = result.getSaldoDepois();
                sessao.savePoints(saldo);
                atualizarUI();
                carregarCupoes();
                carregarMovimentos();

                RewardDialogFragment.newInstance(
                        modeloReal.getNome(),
                        result.getCodigo(),
                        formatar(saldo)
                ).show(getChildFragmentManager(), "reward");
            }

            @Override
            public void onError(String message) {
                resgateEmCurso = false;
                if (!isAdded()) return;
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private Recompensas encontrarRecompensaBD(long id) {
        for (Recompensas r : recompensasBD) {
            if (r.getId() == id) return r;
        }
        return null;
    }

    private void configurarMovimentos(View view) {
        transactionsAdapter = new TransactionsAdapter();
        RecyclerView rv = view.findViewById(R.id.rv_transactions);
        rv.setAdapter(transactionsAdapter);
    }

    private void configurarCupoes(View view) {
        couponsAdapter = new CouponsAdapter((titulo, codigo, descricao) ->
                RewardDialogFragment.newInstance(titulo, codigo, formatar(saldo))
                        .show(getChildFragmentManager(), "reward"));
        RecyclerView rv = view.findViewById(R.id.rv_coupons);
        rv.setAdapter(couponsAdapter);
    }

    private void atualizarUI() {
        tvSaldo.setText(formatar(saldo));
        rewardsAdapter.setSaldo(saldo);
        tvSemMovimentos.setVisibility(transactionsAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private String formatar(int valor) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-PT")).format(valor);
    }

    /** Converte timestamp ISO do Supabase ("2026-12-01T17:30:00+00:00") para "01/12/2026 · 17:30". */
    private String formatarData(String iso) {
        if (iso == null || iso.length() < 16) return "";
        try {
            String limpo = iso.substring(0, 19);
            SimpleDateFormat inFmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ROOT);
            inFmt.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date data = inFmt.parse(limpo);
            if (data == null) return iso.substring(0, 10);

            SimpleDateFormat outFmt = new SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.forLanguageTag("pt-PT"));
            outFmt.setTimeZone(TimeZone.getDefault());
            return outFmt.format(data);
        } catch (Exception e) {
            return iso.substring(0, 10);
        }
    }
}