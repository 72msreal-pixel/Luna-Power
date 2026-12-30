package dev.luna.power.ui.theme;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.os.Build;
import android.view.View;

/** Turns the cool colours of whole views red, spreading up from the bottom. Whites and warm colours stay. */
public final class HeatTint {
    private static final String CODE = ""
            + "uniform shader content;\n"
            + "uniform float level;\n"
            + "uniform float height;\n"
            + "half4 main(float2 xy) {\n"
            + "  half4 c = content.eval(xy);\n"
            + "  float cool = smoothstep(0.02, 0.14, (c.b - c.r) / max(c.a, 0.05));\n"
            + "  float spread = clamp(level * 2.0 - (1.0 - xy.y / height), 0.0, 1.0);\n"
            + "  c.rgb = mix(c.rgb, half3(c.b, c.r * 0.75, c.r * 0.7), cool * spread);\n"
            + "  return c;\n"
            + "}\n";
    private final RuntimeShader shader = Build.VERSION.SDK_INT >= 33 ? new RuntimeShader(CODE) : null;
    private final ValueAnimator animator = new ValueAnimator();
    private final Paint paint = new Paint();
    private View[] views = {};
    private static float level;
    private float goal;

    public HeatTint() {
        level = 0;
        animator.setDuration(1100);
        animator.addUpdateListener(a -> apply((float) a.getAnimatedValue()));
    }

    /** Views to recolour; they take the current level at once, e.g. after a rotation. */
    public void targets(View... views) {
        this.views = views;
        apply(level);
    }

    /** The same shift for hand-drawn colours, where tinting the whole view would recolour app icons too. */
    public static int tone(int color) {
        int r = Color.red(color), b = Color.blue(color);
        if (b <= r) return color;
        int hot = Color.argb(Color.alpha(color), b, r * 3 / 4, r * 7 / 10);
        return (Integer) new ArgbEvaluator().evaluate(level, color, hot);
    }

    public void to(boolean hot) {
        float next = hot ? 1 : 0;
        if (next == goal) return;
        goal = next;
        animator.cancel();
        animator.setFloatValues(level, next);
        animator.start();
    }

    private void apply(float value) {
        level = value;
        for (View view : views) {
            if (Build.VERSION.SDK_INT >= 33) {
                if (value == 0) {
                    view.setRenderEffect(null);
                    continue;
                }
                shader.setFloatUniform("level", value);
                shader.setFloatUniform("height", Math.max(1, view.getHeight()));
                view.setRenderEffect(RenderEffect.createRuntimeShaderEffect(shader, "content"));
            } else {
                // Android 12 and older: a plain even crossfade.
                paint.setColorFilter(new ColorMatrixColorFilter(new float[]{
                        1 - .7f * value, 0, .7f * value, 0, 0,
                        0, 1 - .4f * value, 0, 0, 0,
                        0, 0, 1 - .5f * value, 0, 0,
                        0, 0, 0, 1, 0}));
                view.setLayerType(value == 0 ? View.LAYER_TYPE_NONE : View.LAYER_TYPE_HARDWARE, paint);
            }
        }
    }
}
