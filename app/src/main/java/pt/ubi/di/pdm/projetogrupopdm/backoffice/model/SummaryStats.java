package pt.ubi.di.pdm.projetogrupopdm.backoffice.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class SummaryStats {

    @SerializedName("total_reports")
    public int totalReports;

    @SerializedName("prev_total_reports")
    public int prevTotalReports;

    @SerializedName("avg_delay")
    public double avgDelay;

    @SerializedName("prev_avg_delay")
    public double prevAvgDelay;

    @SerializedName("praise_ratio")
    public int praiseRatio;

    @SerializedName("prev_praise_ratio")
    public int prevPraiseRatio;

    @SerializedName("active_users")
    public int activeUsers;

    @SerializedName("prev_active_users")
    public int prevActiveUsers;

    @SerializedName("by_type")
    public List<TypeCount> byType;

    @SerializedName("trend")
    public List<TrendPoint> trend;

    @SerializedName("today_reports")
    public int todayReports;

    public static class TypeCount {
        @SerializedName("nome")
        public String nome;

        @SerializedName("count")
        public int count;

        @SerializedName("is_praise")
        public boolean isPraise;
    }

    public static class TrendPoint {
        @SerializedName("label")
        public String label;

        @SerializedName("falhas")
        public int falhas;

        @SerializedName("elogios")
        public int elogios;
    }
}