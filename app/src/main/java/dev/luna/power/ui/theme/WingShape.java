package dev.luna.power.ui.theme;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

public class WingShape extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Context context;
    private final boolean mirrored;

    public WingShape(Context context, boolean mirrored) {
        this.context = context;
        this.mirrored = mirrored;
    }

    @Override
    public void draw(Canvas canvas) {
        float w = getBounds().width(), h = getBounds().height();
        float cut = Style.dp(context, 28), bar = Style.dp(context, 10);
        canvas.save();
        if (mirrored) canvas.scale(-1, 1, w / 2, 0);

        Path body = new Path();
        body.lineTo(w - cut, 0);
        body.lineTo(w - bar / 2, h / 2);
        body.lineTo(w - cut, h);
        body.lineTo(0, h);
        body.close();
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(0, 0, w, h, 0xE6262040, 0xD90F3A4A, Shader.TileMode.CLAMP));
        canvas.drawPath(body, paint);

        Path edge = new Path();
        edge.moveTo(w - cut, 0);
        edge.lineTo(w - bar / 2, h / 2);
        edge.lineTo(w - cut, h);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(bar);
        paint.setPathEffect(new DashPathEffect(new float[]{bar * 1.6f, bar / 3}, 0));
        paint.setShader(new LinearGradient(0, 0, 0, h, Style.PURPLE, Style.TEAL, Shader.TileMode.MIRROR));
        canvas.drawPath(edge, paint);
        paint.setPathEffect(null);
        canvas.restore();
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
