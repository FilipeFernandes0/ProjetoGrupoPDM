package pt.ubi.di.pdm.projetogrupopdm.frontoffice.map;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import pt.ubi.di.pdm.projetogrupopdm.R;

/** Tipos de reporte e o texto, ícone e cor de cada um (usado nas folhas do mapa). */
public final class TipoReporteUi {

    public static final String ATRASO = "atraso";
    public static final String LOTACAO = "lotacao";
    public static final String INSEGURANCA = "inseguranca";
    public static final String LIMPEZA = "limpeza";
    public static final String CONDUCAO = "conducao";

    private TipoReporteUi() { }

    @StringRes
    public static int texto(String tipo) {
        switch (tipo) {
            case LOTACAO: return R.string.fo_type_lotacao;
            case INSEGURANCA: return R.string.fo_type_inseguranca;
            case LIMPEZA: return R.string.fo_type_limpeza;
            case CONDUCAO: return R.string.fo_type_conducao;
            default: return R.string.fo_type_atraso;
        }
    }

    @DrawableRes
    public static int icone(String tipo) {
        switch (tipo) {
            case LOTACAO: return R.drawable.ic_fo_users;
            case INSEGURANCA: return R.drawable.ic_fo_shield;
            case LIMPEZA: return R.drawable.ic_fo_sparkles;
            case CONDUCAO: return R.drawable.ic_fo_thumbs;
            default: return R.drawable.ic_fo_clock;
        }
    }

    @ColorRes
    public static int cor(String tipo) {
        switch (tipo) {
            case LOTACAO: return R.color.fo_type_lotacao;
            case INSEGURANCA: return R.color.fo_type_inseguranca;
            case LIMPEZA: return R.color.fo_type_limpeza;
            case CONDUCAO: return R.color.fo_type_conducao;
            default: return R.color.fo_type_atraso;
        }
    }
}
