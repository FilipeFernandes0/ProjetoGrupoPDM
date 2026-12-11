package pt.ubi.di.pdm.projetogrupopdm.frontoffice.model;

import com.google.gson.annotations.SerializedName;

public class LinhaParagem {
    private long id;

    @SerializedName("linha_id")
    private long linhaId;

    @SerializedName("paragem_id")
    private long paragemId;

    private String sentido;
    private int ordem;

    @SerializedName("minutos_desde_inicio")
    private int minutosDesdeInicio;

    private Paragens paragens;
    private Linha linhas;

    public long getId() { return id; }
    public long getLinhaId() { return linhaId; }
    public long getParagemId() { return paragemId; }
    public String getSentido() { return sentido; }
    public int getOrdem() { return ordem; }
    public int getMinutosDesdeInicio() { return minutosDesdeInicio; }
    public Paragens getParagem() { return paragens; }
    public Linha getLinha() { return linhas; }
}