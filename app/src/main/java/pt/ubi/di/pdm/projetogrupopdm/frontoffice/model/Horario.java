package pt.ubi.di.pdm.projetogrupopdm.frontoffice.model;

import com.google.gson.annotations.SerializedName;

public class Horario {
    private long id;

    @SerializedName("linha_id")
    private long linhaId;

    private String sentido;

    @SerializedName("hora_partida")
    private String horaPartida;

    @SerializedName("duracao_minutos")
    private int duracaoMinutos;

    public long getId() { return id; }
    public long getLinhaId() { return linhaId; }
    public String getSentido() { return sentido; }
    public String getHoraPartida() { return horaPartida; }
    public int getDuracaoMinutos() { return duracaoMinutos; }
}