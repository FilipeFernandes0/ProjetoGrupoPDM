package pt.ubi.di.pdm.projetogrupopdm.frontoffice.repository;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import pt.ubi.di.pdm.projetogrupopdm.api.ReportsApi;
import pt.ubi.di.pdm.projetogrupopdm.api.SupabaseClient;
import pt.ubi.di.pdm.projetogrupopdm.api.TransportesApi;
import pt.ubi.di.pdm.projetogrupopdm.api.dto.ConfirmacaoRequest;
import pt.ubi.di.pdm.projetogrupopdm.api.dto.ReportRequest;
import pt.ubi.di.pdm.projetogrupopdm.common.Constants;
import pt.ubi.di.pdm.projetogrupopdm.common.SessionManager;
import pt.ubi.di.pdm.projetogrupopdm.common.model.Report;
import pt.ubi.di.pdm.projetogrupopdm.common.model.TipoReporte;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.AutocarroAtivo;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Horario;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Linha;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.LinhaParagem;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Paragens;

/** Mapa: paragens, tipos de reporte e reportes da comunidade (com cache estrutural). */
public class MapRepository {

    private static final String REPORT_SELECT = "*,tipos_reporte(id,nome),paragens(id,nome)";
    private static final String PREFS_CACHE = "transportes_cache_prefs";
    private static final long CACHE_TTL_MS = 24L * 60L * 60L * 1000L; // 24 horas

    // Cache em memória partilhada entre instâncias durante a sessão da app
    private static final Map<String, Object> memoryCache = new ConcurrentHashMap<>();
    private static final Map<String, Long> memoryTimestamps = new ConcurrentHashMap<>();
    private static final Gson gson = new Gson();

    private final TransportesApi transportesApi;
    private final ReportsApi reportsApi;
    private final WalletRepository walletRepository;
    private final SessionManager sessionManager;
    private final SharedPreferences cachePrefs;

    public MapRepository(Context context) {
        Context appCtx = context.getApplicationContext();
        this.reportsApi = SupabaseClient.getClient(appCtx).create(ReportsApi.class);
        this.walletRepository = new WalletRepository(appCtx);
        this.sessionManager = new SessionManager(appCtx);
        this.transportesApi = SupabaseClient.getClient(appCtx).create(TransportesApi.class);
        this.cachePrefs = appCtx.getSharedPreferences(PREFS_CACHE, Context.MODE_PRIVATE);
    }

    private String userId() {
        return sessionManager.getUserId();
    }

    /** Limpa toda a cache local de linhas, paragens e horários (útil para refresh manual). */
    public void clearCache() {
        memoryCache.clear();
        memoryTimestamps.clear();
        cachePrefs.edit().clear().apply();
    }

    @SuppressWarnings("unchecked")
    private <T> List<T> lerCache(String key, Type listType, boolean ignorarValidade) {
        long agora = System.currentTimeMillis();

        // 1. Tenta primeiro da memória RAM (0ms)
        Object inMem = memoryCache.get(key);
        Long memTs = memoryTimestamps.get(key);
        if (inMem instanceof List && memTs != null && (ignorarValidade || (agora - memTs) < CACHE_TTL_MS)) {
            return new ArrayList<>((List<T>) inMem);
        }

        // 2. Tenta do armazenamento local (SharedPreferences)
        String json = cachePrefs.getString(key + "_data", null);
        long savedTs = cachePrefs.getLong(key + "_ts", 0L);
        if (json != null && (ignorarValidade || (agora - savedTs) < CACHE_TTL_MS)) {
            try {
                List<T> parsed = gson.fromJson(json, listType);
                if (parsed != null) {
                    memoryCache.put(key, parsed);
                    memoryTimestamps.put(key, savedTs);
                    return new ArrayList<>(parsed);
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private <T> void guardarCache(String key, List<T> data) {
        if (data == null) return;
        long agora = System.currentTimeMillis();
        List<T> copy = new ArrayList<>(data);
        memoryCache.put(key, copy);
        memoryTimestamps.put(key, agora);
        cachePrefs.edit()
                .putString(key + "_data", gson.toJson(copy))
                .putLong(key + "_ts", agora)
                .apply();
    }

    private <T> RepoCallback<List<T>> comFallbackOffline(String cacheKey, Type listType,
                                                         RepoCallback<List<T>> original) {
        return new RepoCallback<List<T>>() {
            @Override
            public void onSuccess(List<T> result) {
                List<T> safe = result == null ? new ArrayList<>() : result;
                guardarCache(cacheKey, safe);
                original.onSuccess(safe);
            }

            @Override
            public void onError(String message) {
                List<T> offline = lerCache(cacheKey, listType, true);
                if (offline != null) {
                    original.onSuccess(offline);
                } else {
                    original.onError(message);
                }
            }
        };
    }

    public void getStops(RepoCallback<List<Paragens>> callback) {
        String key = "stops_all";
        Type type = new TypeToken<List<Paragens>>() {}.getType();
        List<Paragens> cached = lerCache(key, type, false);
        if (cached != null) {
            callback.onSuccess(cached);
            return;
        }

        RepoCallback<List<Paragens>> wrapped = comFallbackOffline(key, type, callback);
        transportesApi.getParagens("*", "id.asc").enqueue(
                Net.handle(wrapped, "Não foi possível carregar as paragens", wrapped::onSuccess));
    }

    public void getReportTypes(RepoCallback<List<TipoReporte>> callback) {
        String key = "report_types";
        Type type = new TypeToken<List<TipoReporte>>() {}.getType();
        List<TipoReporte> cached = lerCache(key, type, false);
        if (cached != null) {
            callback.onSuccess(cached);
            return;
        }

        RepoCallback<List<TipoReporte>> wrapped = comFallbackOffline(key, type, callback);
        reportsApi.getTiposReporte("*", "id.asc").enqueue(
                Net.handle(wrapped, "Não foi possível carregar os tipos de reporte", wrapped::onSuccess));
    }

    /** Reportes ativos, do mais recente para o mais antigo (sempre em tempo real). */
    public void getActiveReports(RepoCallback<List<Report>> callback) {
        reportsApi.getReportes("eq.true", null, REPORT_SELECT, "created_at.desc", 50).enqueue(
                Net.handle(callback, "Não foi possível carregar os reportes", list ->
                        callback.onSuccess(list == null ? new ArrayList<>() : list)));
    }

    /** Cria o reporte e atribui os U-Points. Devolve o reporte criado. */
    public void createReport(long paragemId, long tipoId, String nota, RepoCallback<Report> callback) {
        ReportRequest request = new ReportRequest(userId(), paragemId, tipoId, nota);
        reportsApi.criarReporte(REPORT_SELECT, request).enqueue(
                Net.handle(callback, "Não foi possível enviar o reporte", list -> {
                    Report created = (list == null || list.isEmpty()) ? null : list.get(0);
                    walletRepository.addPoints(Constants.POINTS_REPORT, new RepoCallback<Integer>() {
                        @Override
                        public void onSuccess(Integer balance) {
                            callback.onSuccess(created);
                        }

                        @Override
                        public void onError(String message) {
                            callback.onSuccess(created);
                        }
                    });
                }));
    }

    /** Confirma um reporte de outro utilizador. Devolve o novo número de confirmações. */
    public void confirmReport(Report report, RepoCallback<Integer> callback) {
        String uid = userId();
        if (uid != null && uid.equals(report.getUtilizadorId())) {
            callback.onError("Não podes confirmar o teu próprio reporte.");
            return;
        }

        reportsApi.getConfirmacoes("eq." + report.getId(), "eq." + uid, "id").enqueue(
                Net.handle(callback, "Não foi possível validar a confirmação", existing -> {
                    if (existing != null && !existing.isEmpty()) {
                        callback.onError("Já confirmaste este reporte.");
                        return;
                    }
                    reportsApi.criarConfirmacao(new ConfirmacaoRequest(report.getId(), uid)).enqueue(
                            Net.handle(callback, "Não foi possível confirmar o reporte", v -> {
                                int novoTotal = report.getConfirmacoes() + 1;
                                Map<String, Object> body = new HashMap<>();
                                body.put("confirmacoes", novoTotal);
                                reportsApi.atualizarReporte("eq." + report.getId(), body).enqueue(
                                        Net.handle(callback, "Não foi possível atualizar o reporte", v2 ->
                                                walletRepository.addPoints(Constants.POINTS_CONFIRM,
                                                        new RepoCallback<Integer>() {
                                                            @Override
                                                            public void onSuccess(Integer balance) {
                                                                callback.onSuccess(novoTotal);
                                                            }

                                                            @Override
                                                            public void onError(String message) {
                                                                callback.onSuccess(novoTotal);
                                                            }
                                                        })));
                            }));
                }));
    }

    /** "Já não existe": desativa o reporte. */
    public void dismissReport(Report report, RepoCallback<Void> callback) {
        Map<String, Object> body = new HashMap<>();
        body.put("ativo", false);
        reportsApi.atualizarReporte("eq." + report.getId(), body).enqueue(
                Net.handle(callback, "Não foi possível atualizar o reporte", v ->
                        callback.onSuccess(null)));
    }

    public void getLines(RepoCallback<List<Linha>> callback) {
        String key = "lines_all";
        Type type = new TypeToken<List<Linha>>() {}.getType();
        List<Linha> cached = lerCache(key, type, false);
        if (cached != null) {
            callback.onSuccess(cached);
            return;
        }

        RepoCallback<List<Linha>> wrapped = comFallbackOffline(key, type, callback);
        transportesApi.getLinhas("*", "codigo.asc").enqueue(
                Net.handle(wrapped, "Não foi possível carregar as linhas", wrapped::onSuccess));
    }

    /** Paragens ordenadas de uma linha (já com coordenadas e nome da paragem). */
    public void getLineStops(long linhaId, String sentido, RepoCallback<List<LinhaParagem>> callback) {
        String key = "line_stops_" + linhaId + "_" + sentido;
        Type type = new TypeToken<List<LinhaParagem>>() {}.getType();
        List<LinhaParagem> cached = lerCache(key, type, false);
        if (cached != null) {
            callback.onSuccess(cached);
            return;
        }

        RepoCallback<List<LinhaParagem>> wrapped = comFallbackOffline(key, type, callback);
        String select = "*,paragens(id,codigo,nome,zona,latitude,longitude)";
        transportesApi.getLinhaParagens("eq." + linhaId, "eq." + sentido, select, "ordem.asc").enqueue(
                Net.handle(wrapped, "Não foi possível carregar o percurso da linha", wrapped::onSuccess));
    }

    /** Horários de partida de uma linha. */
    public void getLineSchedules(long linhaId, String sentido, RepoCallback<List<Horario>> callback) {
        String key = "line_schedules_" + linhaId + "_" + sentido;
        Type type = new TypeToken<List<Horario>>() {}.getType();
        List<Horario> cached = lerCache(key, type, false);
        if (cached != null) {
            callback.onSuccess(cached);
            return;
        }

        RepoCallback<List<Horario>> wrapped = comFallbackOffline(key, type, callback);
        transportesApi.getHorarios("eq." + linhaId, "eq." + sentido, "*", "hora_partida.asc").enqueue(
                Net.handle(wrapped, "Não foi possível carregar os horários", wrapped::onSuccess));
    }

    /** Autocarros em circulação em tempo real (sem cache). */
    public void getActiveBuses(RepoCallback<List<AutocarroAtivo>> callback) {
        String select = "id,linha_id,latitude,longitude,atualizado_em,linhas(id,codigo,nome,cor)";
        transportesApi.getAutocarrosAtivos(select).enqueue(
                Net.handle(callback, "Não foi possível obter autocarros ativos", list ->
                        callback.onSuccess(list == null ? new ArrayList<>() : list)));
    }

    public void getStopLines(long paragemId, RepoCallback<List<LinhaParagem>> callback) {
        String key = "stop_lines_" + paragemId;
        Type type = new TypeToken<List<LinhaParagem>>() {}.getType();
        List<LinhaParagem> cached = lerCache(key, type, false);
        if (cached != null) {
            callback.onSuccess(cached);
            return;
        }

        RepoCallback<List<LinhaParagem>> wrapped = comFallbackOffline(key, type, callback);
        String select = "*,linhas(id,codigo,nome,cor)";
        transportesApi.getParagemLinhas("eq." + paragemId, "eq.IDA", select, "linha_id.asc").enqueue(
                Net.handle(wrapped, "Não foi possível carregar as linhas da paragem", wrapped::onSuccess));
    }

    /** Todas as ligações paragem <-> linha para mostrar nos cartões do separador Paragens. */
    public void getAllStopLines(RepoCallback<List<LinhaParagem>> callback) {
        String key = "all_stop_lines";
        Type type = new TypeToken<List<LinhaParagem>>() {}.getType();
        List<LinhaParagem> cached = lerCache(key, type, false);
        if (cached != null) {
            callback.onSuccess(cached);
            return;
        }

        RepoCallback<List<LinhaParagem>> wrapped = comFallbackOffline(key, type, callback);
        String select = "paragem_id,linha_id,linhas(id,codigo,nome,cor)";
        transportesApi.getAllLinhaParagens("eq.IDA", select, "linha_id.asc").enqueue(
                Net.handle(wrapped, "Não foi possível carregar as linhas das paragens", wrapped::onSuccess));
    }
}