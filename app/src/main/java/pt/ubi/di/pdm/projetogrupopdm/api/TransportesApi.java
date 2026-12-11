package pt.ubi.di.pdm.projetogrupopdm.api;

import java.util.List;
import java.util.Map;

import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.AutocarroAtivo;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Horario;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Linha;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.LinhaParagem;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Paragens;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface TransportesApi {

    @GET("rest/v1/paragens")
    Call<List<Paragens>> getParagens(
            @Query("select") String select,
            @Query("order") String order
    );

    @GET("rest/v1/linha_paragens")
    Call<List<LinhaParagem>> getParagemLinhas(
            @Query("paragem_id") String paragemIdFilter,
            @Query("sentido") String sentidoFilter,
            @Query("select") String select,
            @Query("order") String order
    );

    @GET("rest/v1/linha_paragens")
    Call<List<LinhaParagem>> getAllLinhaParagens(
            @Query("sentido") String sentidoFilter,
            @Query("select") String select,
            @Query("order") String order
    );

    @GET("rest/v1/linhas")
    Call<List<Linha>> getLinhas(
            @Query("select") String select,
            @Query("order") String order
    );

    @GET("rest/v1/linha_paragens")
    Call<List<LinhaParagem>> getLinhaParagens(
            @Query("linha_id") String linhaIdFilter,
            @Query("sentido") String sentidoFilter,
            @Query("select") String select,
            @Query("order") String order
    );

    @GET("rest/v1/horarios")
    Call<List<Horario>> getHorarios(
            @Query("linha_id") String linhaIdFilter,
            @Query("sentido") String sentidoFilter,
            @Query("select") String select,
            @Query("order") String order
    );

    @GET("rest/v1/autocarros_ativos")
    Call<List<AutocarroAtivo>> getAutocarrosAtivos(
            @Query("select") String select
    );

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/autocarros_ativos")
    Call<List<AutocarroAtivo>> upsertAutocarroAtivo(
            @Body Map<String, Object> body
    );

    @DELETE("rest/v1/autocarros_ativos")
    Call<Void> deleteAutocarroAtivo(
            @Query("user_id") String userIdFilter
    );
}