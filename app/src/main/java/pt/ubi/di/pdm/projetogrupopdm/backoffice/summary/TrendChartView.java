package pt.ubi.di.pdm.projetogrupopdm.backoffice.summary;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetogrupopdm.backoffice.model.SummaryStats;

public class TrendChartView extends View {

    private final Paint lineFalhas = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotFalhas = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lineElogios = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotElogios = new Paint(Paint.ANTI_ALIAS_FLAG);

    private List<SummaryStats.TrendPoint> points = new ArrayList<>();
    private int maxScale = 4;

    public TrendChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        float density = context.getResources().getDisplayMetrics().density;

        lineFalhas.setColor(Color.parseColor("#0B2545"));
        lineFalhas.setStrokeWidth(2.5f * density);
        lineFalhas.setStyle(Paint.Style.STROKE);

        dotFalhas.setColor(Color.parseColor("#0B2545"));
        dotFalhas.setStyle(Paint.Style.FILL);

        lineElogios.setColor(Color.parseColor("#10B981"));
        lineElogios.setStrokeWidth(2.5f * density);
        lineElogios.setStyle(Paint.Style.STROKE);

        dotElogios.setColor(Color.parseColor("#10B981"));
        dotElogios.setStyle(Paint.Style.FILL);
    }

    public void setData(List<SummaryStats.TrendPoint> newPoints, int yMax) {
        this.points = newPoints != null ? newPoints : new ArrayList<>();
        this.maxScale = Math.max(4, yMax);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (points == null || points.isEmpty()) return;

        float density = getResources().getDisplayMetrics().density;
        float radius = 3.5f * density;
        float padV = 6f * density;
        float usableHeight = getHeight() - (padV * 2);
        int n = points.size();
        float stepX = (float) getWidth() / n;

        float prevX = 0, prevYFalha = 0, prevYElogio = 0;

        for (int i = 0; i < n; i++) {
            SummaryStats.TrendPoint p = points.get(i);
            float x = stepX * i + (stepX / 2f);
            float yFalha = padV + usableHeight * (1f - (Math.min(p.falhas, maxScale) / (float) maxScale));
            float yElogio = padV + usableHeight * (1f - (Math.min(p.elogios, maxScale) / (float) maxScale));

            if (i > 0) {
                canvas.drawLine(prevX, prevYFalha, x, yFalha, lineFalhas);
                canvas.drawLine(prevX, prevYElogio, x, yElogio, lineElogios);
            }

            canvas.drawCircle(x, yFalha, radius, dotFalhas);
            canvas.drawCircle(x, yElogio, radius, dotElogios);

            prevX = x;
            prevYFalha = yFalha;
            prevYElogio = yElogio;
        }
    }
}