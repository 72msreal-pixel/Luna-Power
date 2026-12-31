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

/** Shifts the cool colours of whole views to a red theme (teal to red, violet to rose),
 * spreading up from the bottom. Whites and warm colours stay. */
public final class HeatTint {
    public interface SelfToned {}

    private static final String CODE = ""
            + "uniform shader content;\n"
            + "uniform float level;\n"
            + "uniform float height;\n"
            + "half4 main(float2 xy) {\n"
            + "  half4 c = content.eval(xy);\n"
            + "  float cool = smoothstep(0.02, 0.14, (c.b - c.r) / max(c.a, 0.05));\n"
            + "  float spread = clamp(level * 2.0 - (1.0 - xy.y / height), 0.0, 1.0);\n"
            + "  float teal = smoothstep(-0.05, 0.1, (c.g - c.r) / max(c.b, 0.001));\n"
            + "  float3 rose = float3(c.b, c.r * 0.15, c.r * 0.2 + c.b * 0.4);\n"
            + "  float3 red = float3(c.b, c.r * 0.45, c.r * 0.6);\n"
            // Dark, saturated pixels are the wing background: pink-red at the outer edge, fading into red at the beam.
            + "  float dark = (1.0 - smoothstep(0.36, 0.5, c.b / max(c.a, 0.05)))\n"
            + "      * smoothstep(0.4, 0.5, (c.b - c.r) / max(c.b, 0.001));\n"
            + "  float3 pink = float3(min(c.b * 2.4, c.a), c.r * 0.55, c.b * 0.75);\n"
            + "  float w = smoothstep(0.0, 0.7, (c.g - c.r) / max(c.b, 0.001));\n"
            + "  float3 back = mix(pink, red, w);\n"
            + "  c.rgb = mix(c.rgb, half3(mix(mix(rose, red, teal), back, dark)), cool * spread);\n"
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
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        if (b <= r) return color;
        float teal = Math.max(0, Math.min(1, ((g - r) / (float) b + .05f) / .15f));
        teal = teal * teal * (3 - 2 * teal);
        int green = Math.round(mix(r * .15f, r * .45f, teal));
        int blue = Math.round(mix(r * .2f + b * .4f, r * .6f, teal));
        int hot = Color.argb(Color.alpha(color), b, green, blue);
        return (Integer) new ArgbEvaluator().evaluate(level, color, hot);
    }

    public static int[] ramp(int from, int to) {
        int[] colors = new int[9];
        for (int step = 0; step < colors.length; step++) {
            float amount = step / (colors.length - 1f);
            colors[step] = tone(Color.argb(
                    Math.round(mix(Color.alpha(from), Color.alpha(to), amount)),
                    Math.round(mix(Color.red(from), Color.red(to), amount)),
                    Math.round(mix(Color.green(from), Color.green(to), amount)),
                    Math.round(mix(Color.blue(from), Color.blue(to), amount))));
        }
        return colors;
    }

    private static float mix(float from, float to, float amount) {
        return from + (to - from) * amount;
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
            if (view instanceof SelfToned) {
                view.invalidate();
            } else if (Build.VERSION.SDK_INT >= 33) {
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
                        1 - value, 0, value, 0, 0,
                        value, 1 - value, 0, 0, 0,
                        value, 0, 1 - value, 0, 0,
                        0, 0, 0, 1, 0}));
                view.setLayerType(value == 0 ? View.LAYER_TYPE_NONE : View.LAYER_TYPE_HARDWARE, paint);
            }
        }
    }
}
