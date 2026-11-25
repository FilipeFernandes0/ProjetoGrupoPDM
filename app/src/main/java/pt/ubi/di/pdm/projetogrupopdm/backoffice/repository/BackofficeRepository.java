package pt.ubi.di.pdm.projetogrupopdm.backoffice.repository;

import android.content.Context;

import java.util.HashMap;
import java.util.Map;

import pt.ubi.di.pdm.projetogrupopdm.api.BackofficeApi;
import pt.ubi.di.pdm.projetogrupopdm.api.SupabaseClient;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.HeatmapStats;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.SummaryStats;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.TokenStats;
import retrofit2.Call;
import retrofit2.Response;

public class BackofficeRepository {

    public interface Callback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    private final BackofficeApi api;

    public BackofficeRepository(Context context) {
        this.api = SupabaseClient.getClient(context).create(BackofficeApi.class);
    }

    public void getSummary(int days, Callback<SummaryStats> callback) {
        Map<String, Object> params = new HashMap<>();
        params.put("p_days", days);

        api.getSummary(params).enqueue(wrap(callback, "Erro ao carregar o resumo"));
    }

    public void getHeatmap(int days, String tipoFilter, Long paragemId, Callback<HeatmapStats> callback) {
        Map<String, Object> params = new HashMap<>();
        params.put("p_days", days);
        params.put("p_tipo_filter", tipoFilter == null ? "Todas" : tipoFilter);
        params.put("p_paragem_id", paragemId);

        api.getHeatmap(params).enqueue(wrap(callback, "Erro ao carregar o mapa de calor"));
    }

    public void getTokens(int days, Callback<TokenStats> callback) {
        Map<String, Object> params = new HashMap<>();
        params.put("p_days", days);

        api.getTokens(params).enqueue(wrap(callback, "Erro ao carregar os dados de tokens"));
    }

    private <T> retrofit2.Callback<T> wrap(Callback<T> callback, String defaultError) {
        return new retrofit2.Callback<T>() {
            @Override
            public void onResponse(Call<T> call, Response<T> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(defaultError + " (código " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<T> call, Throwable t) {
                callback.onError("Falha de ligação: " + t.getMessage());
            }
        };
    }
}