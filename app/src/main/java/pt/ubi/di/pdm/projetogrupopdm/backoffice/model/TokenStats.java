package pt.ubi.di.pdm.projetogrupopdm.backoffice.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TokenStats {

    @SerializedName("emitidos")
    public long emitidos;

    @SerializedName("descontados")
    public long descontados;

    @SerializedName("taxa_troca")
    public int taxaTroca;

    @SerializedName("custo_reporte")
    public double custoReporte;

    @SerializedName("series")
    public List<TokenBucket> series;

    @SerializedName("survey_title")
    public String surveyTitle;

    @SerializedName("survey_paragem")
    public String surveyParagem;

    @SerializedName("survey_total")
    public int surveyTotal;

    @SerializedName("survey_options")
    public List<SurveyOption> surveyOptions;

    public static class TokenBucket {
        @SerializedName("label")
        public String label;

        @SerializedName("emitidos")
        public long emitidos;

        @SerializedName("descontados")
        public long descontados;
    }

    public static class SurveyOption {
        @SerializedName("label")
        public String label;

        @SerializedName("pct")
        public int pct;
    }
}