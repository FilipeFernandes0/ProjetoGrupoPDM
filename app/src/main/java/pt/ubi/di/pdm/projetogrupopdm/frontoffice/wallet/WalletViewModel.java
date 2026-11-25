package pt.ubi.di.pdm.projetogrupopdm.frontoffice.wallet;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.Evento;

/**
 * ViewModel da Carteira (saldo, Inquérito Flash, loja e movimentos).
 *
 * Criado com o âmbito da Activity: o WalletFragment e o MapFragment (cartão de pontos)
 * partilham a mesma instância, por isso o saldo é sempre o mesmo nos dois ecrãs.
 * O WalletFragment só OBSERVA estes LiveData e chama os métodos públicos.
 * Toda a lógica e o acesso aos dados ficam aqui.
 *
 * ── PARA LIGAR AO SUPABASE ──────────────────────────────────────────────
 * Procurar os "TODO SUPABASE". São 3 sítios:
 *   1) carregarDados()        → saldo, recompensas e movimentos do utilizador
 *   2) responderInquerito()   → enviar a resposta (RespostaInqueritoRequest)
 *   3) trocarRecompensa()     → pedir a troca (RedeemRequest) e receber o código
 * Os pedidos à rede são assíncronos: quando a resposta chegar, usar
 * postValue(...) (e não setValue) porque o callback pode vir de outra thread.
 * ────────────────────────────────────────────────────────────────────────
 */
public class WalletViewModel extends AndroidViewModel {

    public static final int PONTOS_PROXIMO_NIVEL = 1500;
    public static final int PONTOS_INQUERITO = 50;
    /** Índice da opção "Inseguro" (0 = Muito seguro … 4 = Muito inseguro). */
    public static final int PRIMEIRA_OPCAO_INSEGURA = 3;

    // ---------- Estado observado pelo ecrã ----------
    private final MutableLiveData<Integer> saldo = new MutableLiveData<>(0);
    private final MutableLiveData<List<RewardsAdapter.Recompensa>> recompensas = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<TransactionsAdapter.Movimento>> movimentos = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Integer> opcaoEscolhida = new MutableLiveData<>(-1);
    private final MutableLiveData<Boolean> inqueritoRespondido = new MutableLiveData<>(false);

    // ---------- Eventos de uma só vez (Toast, diálogo) ----------
    private final MutableLiveData<Evento<Integer>> mensagem = new MutableLiveData<>();
    private final MutableLiveData<Evento<RecompensaAtivada>> recompensaAtivada = new MutableLiveData<>();

    public WalletViewModel(@NonNull Application application) {
        super(application);
        carregarDados();
    }

    // ---------- Getters (o Fragment só lê) ----------
    public LiveData<Integer> getSaldo() { return saldo; }
    public LiveData<List<RewardsAdapter.Recompensa>> getRecompensas() { return recompensas; }
    public LiveData<List<TransactionsAdapter.Movimento>> getMovimentos() { return movimentos; }
    public LiveData<Integer> getOpcaoEscolhida() { return opcaoEscolhida; }
    public LiveData<Boolean> getInqueritoRespondido() { return inqueritoRespondido; }
    public LiveData<Evento<Integer>> getMensagem() { return mensagem; }
    public LiveData<Evento<RecompensaAtivada>> getRecompensaAtivada() { return recompensaAtivada; }

    // ---------- Carregar ----------
    private void carregarDados() {
        // TODO SUPABASE (1): substituir estes dados de demonstração pelos do WalletRepository.
        saldo.setValue(1250);

        List<RewardsAdapter.Recompensa> lista = new ArrayList<>();
        lista.add(new RewardsAdapter.Recompensa("Bilhete grátis · Linha UBI", "Válido 30 dias", 300, R.drawable.ic_fo_ticket));
        lista.add(new RewardsAdapter.Recompensa("10% de desconto no passe mensal", "Aplicado no próximo mês", 800, R.drawable.ic_fo_coins));
        lista.add(new RewardsAdapter.Recompensa("Vale 5 € · Comércio local", "Rua Direita e Centro Histórico", 600, R.drawable.ic_fo_gift));
        lista.add(new RewardsAdapter.Recompensa("Vale 3 € · Produtos da Serra", "Queijo e enchidos locais", 400, R.drawable.ic_fo_gift));
        recompensas.setValue(lista);

        List<TransactionsAdapter.Movimento> mov = new ArrayList<>();
        mov.add(new TransactionsAdapter.Movimento("Reporte confirmado: Atraso", "ontem", 10));
        mov.add(new TransactionsAdapter.Movimento("Bilhete grátis · Linha UBI", "há 3 dias", -300));
        mov.add(new TransactionsAdapter.Movimento("Inquérito Flash respondido", "há 5 dias", 50));
        movimentos.setValue(mov);
    }

    // ---------- Inquérito Flash ----------
    public void escolherOpcao(int indice) {
        opcaoEscolhida.setValue(indice);
    }

    /**
     * @param motivos    motivos escolhidos (pode ser vazia)
     * @param textoOutra texto livre de "Outra" (pode ser vazio, não é obrigatório)
     */
    public void responderInquerito(@NonNull List<String> motivos, @NonNull String textoOutra) {
        Integer opcao = opcaoEscolhida.getValue();
        if (opcao == null || opcao < 0) {
            mensagem.setValue(new Evento<>(R.string.fo_toast_choose_option));
            return;
        }
        if (Boolean.TRUE.equals(inqueritoRespondido.getValue())) return;

        int resposta = opcao + 1; // 1 = Muito seguro … 5 = Muito inseguro

        // TODO SUPABASE (2): enviar (resposta, motivos, textoOutra) e só depois do sucesso
        //                    executar as 3 linhas seguintes (com postValue no callback).
        adicionarMovimento(PONTOS_INQUERITO, getApplication().getString(R.string.fo_tx_survey));
        inqueritoRespondido.setValue(true);
        mensagem.setValue(new Evento<>(R.string.fo_toast_survey_done));
    }

    // ---------- Loja ----------
    public void trocarRecompensa(@NonNull RewardsAdapter.Recompensa r) {
        int atual = valorSaldo();
        if (atual < r.custo) {
            mensagem.setValue(new Evento<>(R.string.fo_toast_no_points));
            return;
        }

        // TODO SUPABASE (3): pedir a troca e usar o código devolvido pelo servidor
        //                    em vez de gerarCodigo().
        adicionarMovimento(-r.custo, r.titulo);
        recompensaAtivada.setValue(new Evento<>(
                new RecompensaAtivada(r.titulo, gerarCodigo(), formatar(valorSaldo()))));
    }

    /** Pontos ganhos noutro ecrã (ex.: reportar ou confirmar no mapa). */
    public void registarGanho(int pontos, @NonNull String descricao) {
        // TODO SUPABASE: se o servidor já soma os pontos, aqui basta recarregar o saldo.
        adicionarMovimento(pontos, descricao);
    }

    // ---------- Ajudas ----------
    private void adicionarMovimento(int pontos, String descricao) {
        saldo.setValue(valorSaldo() + pontos);

        List<TransactionsAdapter.Movimento> nova = new ArrayList<>();
        nova.add(new TransactionsAdapter.Movimento(descricao, getApplication().getString(R.string.fo_tx_now), pontos));
        List<TransactionsAdapter.Movimento> antiga = movimentos.getValue();
        if (antiga != null) nova.addAll(antiga);
        movimentos.setValue(nova);
    }

    private int valorSaldo() {
        Integer s = saldo.getValue();
        return s != null ? s : 0;
    }

    public static String formatar(int valor) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-PT")).format(valor);
    }

    private static String gerarCodigo() {
        String letras = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        Random r = new Random();
        StringBuilder sb = new StringBuilder("UT-");
        for (int i = 0; i < 5; i++) sb.append(letras.charAt(r.nextInt(letras.length())));
        return sb.toString();
    }

    // ---------- Classes auxiliares ----------

    /** Dados para o diálogo "Recompensa ativada". */
    public static class RecompensaAtivada {
        public final String titulo;
        public final String codigo;
        public final String saldoDepois;

        RecompensaAtivada(String titulo, String codigo, String saldoDepois) {
            this.titulo = titulo;
            this.codigo = codigo;
            this.saldoDepois = saldoDepois;
        }
    }
}
