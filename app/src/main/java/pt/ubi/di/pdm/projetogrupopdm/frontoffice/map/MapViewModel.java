package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pt.ubi.di.pdm.projetogrupopdm.R;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.Evento;

/**
 * ViewModel do Mapa e das suas folhas (Tempos, Reporte rápido, Detalhe do alerta).
 * Criado com o âmbito da Activity, por isso o MapFragment e as bottom sheets
 * partilham a MESMA instância.
 *
 * ── PARA LIGAR AO SUPABASE ──────────────────────────────────────────────
 * Procurar os "TODO SUPABASE". São 5 sítios:
 *   1) carregarChegadas()   → tempos das paragens (MapRepository)
 *   2) carregarAlertas()    → alertas ativos da comunidade
 *   3) enviarReporte()      → ReportRequest
 *   4) confirmarAlerta()    → ConfirmacaoRequest
 *   5) marcarResolvido()    → marcar o alerta como já não existente
 * Nos callbacks da rede usar postValue(...) em vez de setValue(...).
 * ────────────────────────────────────────────────────────────────────────
 */
public class MapViewModel extends AndroidViewModel {

    public static final int PONTOS_REPORTE = 10;
    public static final int PONTOS_CONFIRMAR = 5;
    public static final int CONFIRMACOES_PARA_VERIFICAR = 5;

    // ---------- Estado ----------
    private final MutableLiveData<List<ArrivalsAdapter.Chegada>> chegadas = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> haAtraso = new MutableLiveData<>(false);
    private final MutableLiveData<String> paragemAtual = new MutableLiveData<>("Praça do Município");
    private final MutableLiveData<Boolean> carrosselVisivel = new MutableLiveData<>(true);
    private final MutableLiveData<List<Alerta>> alertas = new MutableLiveData<>(new ArrayList<>());
    private final Set<Long> alertasConfirmados = new HashSet<>();

    // ---------- Eventos de uma só vez ----------
    private final MutableLiveData<Evento<Integer>> mensagem = new MutableLiveData<>();
    private final MutableLiveData<Evento<Ganho>> pontosGanhos = new MutableLiveData<>();
    private final MutableLiveData<Evento<Boolean>> fecharFolha = new MutableLiveData<>();

    public MapViewModel(@NonNull Application application) {
        super(application);
        carregarChegadas();
        carregarAlertas();
    }

    // ---------- Getters ----------
    public LiveData<List<ArrivalsAdapter.Chegada>> getChegadas() { return chegadas; }
    public LiveData<Boolean> getHaAtraso() { return haAtraso; }
    public LiveData<String> getParagemAtual() { return paragemAtual; }
    public LiveData<Boolean> getCarrosselVisivel() { return carrosselVisivel; }
    public LiveData<List<Alerta>> getAlertas() { return alertas; }
    public LiveData<Evento<Integer>> getMensagem() { return mensagem; }
    public LiveData<Evento<Ganho>> getPontosGanhos() { return pontosGanhos; }
    public LiveData<Evento<Boolean>> getFecharFolha() { return fecharFolha; }

    public boolean jaConfirmou(long idAlerta) {
        return alertasConfirmados.contains(idAlerta);
    }

    @Nullable
    public Alerta procurarAlerta(long id) {
        List<Alerta> lista = alertas.getValue();
        if (lista == null) return null;
        for (Alerta a : lista) if (a.id == id) return a;
        return null;
    }

    // ---------- Carregar ----------
    public void carregarChegadas() {
        // TODO SUPABASE (1): substituir pelos tempos do MapRepository.
        List<ArrivalsAdapter.Chegada> lista = new ArrayList<>();
        lista.add(ArrivalsAdapter.Chegada.passou("Estação CP Covilhã"));
        lista.add(ArrivalsAdapter.Chegada.passou("Serra Shopping"));
        lista.add(new ArrivalsAdapter.Chegada("Praça do Município", "17:34", "17:34", "A chegar"));
        lista.add(new ArrivalsAdapter.Chegada("Pólo I · Reitoria da UBI", "17:37", "17:37", "5 min"));
        lista.add(new ArrivalsAdapter.Chegada("Faculdade de Engenharia (UBI)", "17:40", "17:44", "12 min"));
        lista.add(new ArrivalsAdapter.Chegada("Pólo III · Ciências da Saúde", "17:43", "17:47", "15 min"));
        chegadas.setValue(lista);
        haAtraso.setValue(true);
    }

    private void carregarAlertas() {
        // TODO SUPABASE (2): substituir pelos alertas ativos vindos do servidor.
        List<Alerta> lista = new ArrayList<>();
        lista.add(new Alerta(1, TipoReporteUi.ATRASO, "Praça do Município", "há 3 min",
                "Trânsito intenso. Autocarro parado há cerca de 4 minutos.", "Marta R.", "MR", 12, true, false));
        lista.add(new Alerta(2, TipoReporteUi.LOTACAO, "Pólo I · Reitoria da UBI", "há 7 min",
                "Autocarro cheio à saída da Reitoria. Várias pessoas ficaram na paragem.", "João P.", "JP", 8, true, false));
        lista.add(new Alerta(3, TipoReporteUi.CONDUCAO, "Serra Shopping", "há 12 min",
                "Motorista muito atencioso e travagens suaves. Obrigada!", "Ana S.", "AS", 5, true, false));
        lista.add(new Alerta(4, TipoReporteUi.INSEGURANCA, "Pólo III · Ciências da Saúde", "há 25 min",
                "Iluminação fraca na paragem à noite.", "Rui M.", "RM", 3, false, false));
        alertas.setValue(lista);
    }

    // ---------- Ações do ecrã ----------
    public void alternarCarrossel() {
        carrosselVisivel.setValue(!Boolean.TRUE.equals(carrosselVisivel.getValue()));
    }

    /** Reporte rápido. A rota e a paragem atual são associadas automaticamente. */
    public void enviarReporte(@NonNull String tipo, @NonNull String nota) {
        String paragem = paragemAtual.getValue();

        // TODO SUPABASE (3): enviar ReportRequest(tipo, nota, "Linha UBI", paragem).
        //                    Só depois do sucesso executar o resto (com postValue).
        String texto = nota.isEmpty() ? getApplication().getString(R.string.fo_report_default_text) : nota;
        List<Alerta> lista = copiaAlertas();
        lista.add(new Alerta(System.currentTimeMillis(), tipo, paragem, getApplication().getString(R.string.fo_tx_now),
                texto, getApplication().getString(R.string.fo_you), "EU", 1, false, true));
        alertas.setValue(lista);

        String nomeTipo = getApplication().getString(TipoReporteUi.texto(tipo));
        pontosGanhos.setValue(new Evento<>(new Ganho(PONTOS_REPORTE,
                getApplication().getString(R.string.fo_tx_report, nomeTipo))));
        mensagem.setValue(new Evento<>(R.string.fo_toast_report_sent));
        fecharFolha.setValue(new Evento<>(true));
    }

    public void confirmarAlerta(long id) {
        Alerta a = procurarAlerta(id);
        if (a == null || a.meu || jaConfirmou(id)) return;

        // TODO SUPABASE (4): enviar ConfirmacaoRequest(id). Depois do sucesso:
        alertasConfirmados.add(id);
        int novas = a.confirmacoes + 1;
        substituirAlerta(a.comConfirmacoes(novas, a.verificado || novas >= CONFIRMACOES_PARA_VERIFICAR));

        String nomeTipo = getApplication().getString(TipoReporteUi.texto(a.tipo));
        pontosGanhos.setValue(new Evento<>(new Ganho(PONTOS_CONFIRMAR,
                getApplication().getString(R.string.fo_tx_confirm, nomeTipo))));
        mensagem.setValue(new Evento<>(R.string.fo_toast_confirmed));
    }

    public void marcarResolvido(long id) {
        // TODO SUPABASE (5): avisar o servidor de que o alerta já não existe.
        List<Alerta> lista = copiaAlertas();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).id == id) { lista.remove(i); break; }
        }
        alertas.setValue(lista);
        mensagem.setValue(new Evento<>(R.string.fo_toast_resolved));
        fecharFolha.setValue(new Evento<>(true));
    }

    // ---------- Ajudas ----------
    private List<Alerta> copiaAlertas() {
        List<Alerta> atual = alertas.getValue();
        return atual != null ? new ArrayList<>(atual) : new ArrayList<>();
    }

    private void substituirAlerta(Alerta novo) {
        List<Alerta> lista = copiaAlertas();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).id == novo.id) { lista.set(i, novo); break; }
        }
        alertas.setValue(lista);
    }

    // ---------- Modelos usados pelo ecrã ----------

    /** Um alerta da comunidade no mapa. */
    public static class Alerta {
        public final long id;
        public final String tipo;
        public final String paragem;
        public final String quando;
        public final String texto;
        public final String autor;
        public final String iniciais;
        public final int confirmacoes;
        public final boolean verificado;
        public final boolean meu;

        public Alerta(long id, String tipo, String paragem, String quando, String texto,
                      String autor, String iniciais, int confirmacoes, boolean verificado, boolean meu) {
            this.id = id;
            this.tipo = tipo;
            this.paragem = paragem;
            this.quando = quando;
            this.texto = texto;
            this.autor = autor;
            this.iniciais = iniciais;
            this.confirmacoes = confirmacoes;
            this.verificado = verificado;
            this.meu = meu;
        }

        Alerta comConfirmacoes(int n, boolean verificado) {
            return new Alerta(id, tipo, paragem, quando, texto, autor, iniciais, n, verificado, meu);
        }
    }

    /** Pontos ganhos numa ação do mapa (o MapFragment passa-os à Carteira). */
    public static class Ganho {
        public final int pontos;
        public final String descricao;

        Ganho(int pontos, String descricao) {
            this.pontos = pontos;
            this.descricao = descricao;
        }
    }
}
