package pt.ubi.di.pdm.projetogrupopdm.frontoffice.model;

import com.google.gson.annotations.SerializedName;

public class Recompensas {

    @SerializedName("id")
    private long id;

    @SerializedName("nome")
    private String nome;

    @SerializedName("custo_pontos")
    private int custoPontos;

    @SerializedName("descricao")
    private String descricao;

    public long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public int getCustoPontos() {
        return custoPontos;
    }

    public String getDescricao() {
        return descricao;
    }
}