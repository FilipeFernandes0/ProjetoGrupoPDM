package pt.ubi.di.pdm.projetogrupopdm.backoffice.heatmap;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Linha;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.LinhaParagem;
import pt.ubi.di.pdm.projetogrupopdm.frontoffice.model.Paragens;

public class LinesHeatmapView extends View {

    public static class LinhaComPercurso {
        public final Linha linha;
        public final List<Paragens> paragens;

        public LinhaComPercurso(Linha linha, List<Paragens> paragens) {
            this.linha = linha;
            this.paragens = paragens;
        }
    }

    private final List<LinhaComPercurso> todasLinhas = new ArrayList<>();
    private final Map<Long, Integer> pctPorParagem = new HashMap<>();
    private Long filtroLinhaId = null;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint heatPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stopOuterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stopInnerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public LinesHeatmapView(Context context) {
        super(context);
        init();
    }

    public LinesHeatmapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public LinesHeatmapView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float d = getResources().getDisplayMetrics().density;

        bgPaint.setColor(Color.parseColor("#F1F5F2"));
        bgPaint.setStyle(Paint.Style.FILL);

        gridPaint.setColor(Color.parseColor("#E2E8E3"));
        gridPaint.setStrokeWidth(1.5f * d);
        gridPaint.setStyle(Paint.Style.STROKE);

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(4.5f * d);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        stopOuterPaint.setColor(Color.parseColor("#0B2545"));
        stopOuterPaint.setStyle(Paint.Style.FILL);

        stopInnerPaint.setColor(Color.WHITE);
        stopInnerPaint.setStyle(Paint.Style.FILL);

        textHaloPaint.setColor(Color.parseColor("#F1F5F2"));
        textHaloPaint.setStyle(Paint.Style.STROKE);
        textHaloPaint.setStrokeWidth(3.5f * d);
        textHaloPaint.setTextSize(10.5f * d);
        textHaloPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        textPaint.setColor(Color.parseColor("#0B2545"));
        textPaint.setStyle(Paint.Style.FILL);
        textPaint.setTextSize(10.5f * d);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        emptyPaint.setColor(Color.parseColor("#64748B"));
        emptyPaint.setTextSize(13f * d);
        emptyPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setLinhas(List<LinhaComPercurso> linhas) {
        todasLinhas.clear();
        if (linhas != null) {
            todasLinhas.addAll(linhas);
        }
        invalidate();
    }

    public void setFiltroLinhaId(@Nullable Long linhaId) {
        this.filtroLinhaId = linhaId;
        invalidate();
    }

    public void setIntensidades(Map<Long, Integer> pctMap) {
        pctPorParagem.clear();
        if (pctMap != null) {
            pctPorParagem.putAll(pctMap);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float d = getResources().getDisplayMetrics().density;
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // Fundo arredondado suave
        float radius = 16f * d;
        canvas.drawRoundRect(0, 0, w, h, radius, radius, bgPaint);

        // Linhas decorativas subtis de mapa esquemático
        canvas.drawLine(0, h * 0.35f, w, h * 0.28f, gridPaint);
        canvas.drawLine(w * 0.22f, 0, w * 0.68f, h, gridPaint);
        canvas.drawLine(0, h * 0.72f, w, h * 0.64f, gridPaint);

        List<LinhaComPercurso> visiveis = new ArrayList<>();
        for (LinhaComPercurso item : todasLinhas) {
            if (filtroLinhaId == null || item.linha.getId() == filtroLinhaId) {
                visiveis.add(item);
            }
        }

        if (visiveis.isEmpty()) {
            canvas.drawText("A carregar linhas e paragens...", w / 2f, h / 2f, emptyPaint);
            return;
        }

        // Calcular bounding box das coordenadas reais para enquadrar no cartão
        double minLat = Double.MAX_VALUE, maxLat = -Double.MAX_VALUE;
        double minLng = Double.MAX_VALUE, maxLng = -Double.MAX_VALUE;
        int coordCount = 0;

        for (LinhaComPercurso item : visiveis) {
            for (Paragens p : item.paragens) {
                if (!p.hasCoordinates()) continue;
                minLat = Math.min(minLat, p.getLatitude());
                maxLat = Math.max(maxLat, p.getLatitude());
                minLng = Math.min(minLng, p.getLongitude());
                maxLng = Math.max(maxLng, p.getLongitude());
                coordCount++;
            }
        }

        if (coordCount == 0) return;

        double latSpan = Math.max(0.002, maxLat - minLat);
        double lngSpan = Math.max(0.002, maxLng - minLng);

        float padLeft = 28f * d;
        float padRight = 95f * d; // espaço à direita para nomes de paragens
        float padTop = 26f * d;
        float padBottom = 52f * d; // espaço em baixo para a barra legenda Baixa -> Crítica
        float drawW = Math.max(1f, w - padLeft - padRight);
        float drawH = Math.max(1f, h - padTop - padBottom);

        Map<Long, float[]> posicoesDesenhadas = new HashMap<>();
        Map<Long, String> nomesParagens = new HashMap<>();

        // 1) Desenhar os traçados coloridos de cada linha
        for (int idx = 0; idx < visiveis.size(); idx++) {
            LinhaComPercurso item = visiveis.get(idx);
            String corHex = (item.linha.getCor() != null && !item.linha.getCor().isEmpty())
                    ? item.linha.getCor() : "#047857";
            try {
                linePaint.setColor(Color.parseColor(corHex));
            } catch (Exception e) {
                linePaint.setColor(Color.parseColor("#047857"));
            }

            // Pequeno desvio visual se houver várias linhas sobrepostas
            float offset = (filtroLinhaId == null && visiveis.size() > 1) ? (idx - 1) * 2.5f * d : 0f;

            Path path = new Path();
            boolean started = false;
            for (Paragens p : item.paragens) {
                if (!p.hasCoordinates()) continue;
                float x = padLeft + (float) ((p.getLongitude() - minLng) / lngSpan) * drawW + offset;
                float y = padTop + (float) (1.0 - (p.getLatitude() - minLat) / latSpan) * drawH + offset;

                if (!started) {
                    path.moveTo(x, y);
                    started = true;
                } else {
                    path.lineTo(x, y);
                }

                if (!posicoesDesenhadas.containsKey(p.getId())) {
                    posicoesDesenhadas.put(p.getId(), new float[]{x, y});
                    nomesParagens.put(p.getId(), p.getNome());
                }
            }
            canvas.drawPath(path, linePaint);
        }

        // 2) Desenhar manchas de calor APENAS nas paragens com pct > 0
        for (Map.Entry<Long, float[]> entry : posicoesDesenhadas.entrySet()) {
            long stopId = entry.getKey();
            int pct = pctPorParagem.getOrDefault(stopId, 0);
            if (pct <= 0) continue;

            float x = entry.getValue()[0];
            float y = entry.getValue()[1];
            float glowRadius = (18f + (pct / 100f) * 18f) * d;
            int coreColor = pct >= 70 ? Color.argb(145, 200, 50, 20)
                    : (pct >= 35 ? Color.argb(135, 249, 115, 22) : Color.argb(125, 251, 191, 36));

            heatPaint.setShader(new RadialGradient(
                    x, y, glowRadius,
                    new int[]{coreColor, Color.TRANSPARENT},
                    new float[]{0.15f, 1f},
                    Shader.TileMode.CLAMP
            ));
            canvas.drawCircle(x, y, glowRadius, heatPaint);
        }

        // 3) Desenhar os pontos e os nomes reais das paragens
        float outerR = 5.5f * d;
        float innerR = 2.5f * d;
        for (Map.Entry<Long, float[]> entry : posicoesDesenhadas.entrySet()) {
            long stopId = entry.getKey();
            float x = entry.getValue()[0];
            float y = entry.getValue()[1];
            String nome = nomesParagens.get(stopId);

            canvas.drawCircle(x, y, outerR, stopOuterPaint);
            canvas.drawCircle(x, y, innerR, stopInnerPaint);

            if (nome != null) {
                float textX = x + 9f * d;
                float textY = y + 3.5f * d;
                canvas.drawText(nome, textX, textY, textHaloPaint);
                canvas.drawText(nome, textX, textY, textPaint);
            }
        }
    }
}