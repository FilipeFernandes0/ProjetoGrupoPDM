package pt.ubi.di.pdm.projetogrupopdm.backoffice.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class HeatmapStats {

    @SerializedName("stops")
    public List<StopStat> stops;

    @SerializedName("selected_paragem_id")
    public long selectedParagemId;

    @SerializedName("selected_paragem_nome")
    public String selectedParagemNome;

    @SerializedName("hours")
    public List<HourStat> hours;

    public static class StopStat {
        @SerializedName("id")
        public long id;

        @SerializedName("nome")
        public String nome;

        @SerializedName("count")
        public int count;

        @SerializedName("pct")
        public int pct;
    }

    public static class HourStat {
        @SerializedName("hora")
        public int hora;

        @SerializedName("count")
        public int count;
    }
}