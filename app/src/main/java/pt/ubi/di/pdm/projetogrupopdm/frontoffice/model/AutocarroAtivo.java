package pt.ubi.di.pdm.projetogrupopdm.frontoffice.model;

import com.google.gson.annotations.SerializedName;

public class AutocarroAtivo {
    private String id;

    @SerializedName("linha_id")
    private long linhaId;

    private Double latitude;
    private Double longitude;

    @SerializedName("atualizado_em")
    private String atualizadoEm;

    private Linha linhas;

    public String getId() { return id; }
    public long getLinhaId() { return linhaId; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getAtualizadoEm() { return atualizadoEm; }
    public Linha getLinha() { return linhas; }
}