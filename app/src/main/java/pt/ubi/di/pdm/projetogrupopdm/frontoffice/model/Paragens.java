package pt.ubi.di.pdm.projetogrupopdm.frontoffice.model;

public class Paragens {
    private long id;
    private String nome;

    private String codigo;
    private Double latitude;
    private Double longitude;
    private String zona;

    public long getId() { return id; }
    public String getNome() { return nome; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getZona() { return zona; }
    public String getCodigo(){return codigo;}
    public boolean hasCoordinates() {
        return latitude != null && longitude != null;
    }
}
