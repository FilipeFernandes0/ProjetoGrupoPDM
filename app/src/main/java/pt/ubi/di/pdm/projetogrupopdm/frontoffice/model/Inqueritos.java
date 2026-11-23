package pt.ubi.di.pdm.projetogrupopdm.frontoffice.model;

import com.google.gson.annotations.SerializedName;

public class Inqueritos {

    @SerializedName("id")
    private long id;

    @SerializedName("pergunta")
    private String pergunta;

    @SerializedName("paragem_id")
    private Long paragemId;

    @SerializedName("paragens")
    private ParagemRef paragem;

    public static class ParagemRef {
        @SerializedName("id")
        public long id;

        @SerializedName("nome")
        public String nome;
    }

    public long getId() {
        return id;
    }

    public String getPergunta() {
        return pergunta;
    }

    public Long getParagemId() {
        return paragemId;
    }

    public String getParagemNome() {
        return paragem != null ? paragem.nome : null;
    }
}