package pt.ubi.di.pdm.projetogrupopdm.api;

import java.util.Map;

import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.HeatmapStats;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.SummaryStats;
import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.TokenStats;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface BackofficeApi {

    @POST("rest/v1/rpc/get_backoffice_summary")
    Call<SummaryStats> getSummary(@Body Map<String, Object> params);

    @POST("rest/v1/rpc/get_backoffice_heatmap")
    Call<HeatmapStats> getHeatmap(@Body Map<String, Object> params);

    @POST("rest/v1/rpc/get_backoffice_tokens")
    Call<TokenStats> getTokens(@Body Map<String, Object> params);
}