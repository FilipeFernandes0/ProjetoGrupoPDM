package pt.ubi.di.pdm.projetogrupopdm.frontoffice;

/**
 * Envolve um valor que só deve ser tratado UMA vez (um Toast, fechar uma folha,
 * abrir um diálogo), para não se repetir quando o ecrã roda e volta a observar o LiveData.
 * Partilhado por todos os ViewModels do frontoffice.
 */
public class Evento<T> {
    private final T conteudo;
    private boolean tratado = false;

    public Evento(T conteudo) {
        this.conteudo = conteudo;
    }

    /** Devolve o conteúdo na primeira vez e null nas seguintes. */
    public T obterSeNaoTratado() {
        if (tratado) return null;
        tratado = true;
        return conteudo;
    }
}
