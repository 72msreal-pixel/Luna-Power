package dev.luna.power.ui.theme;

import android.animation.ValueAnimator;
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
    private final View[] views;
    private float level, goal;

    public HeatTint(View... views) {
        this.views = views;
        animator.setDuration(1100);
        animator.addUpdateListener(a -> apply((float) a.getAnimatedValue()));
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
