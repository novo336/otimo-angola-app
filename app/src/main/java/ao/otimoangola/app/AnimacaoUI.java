
package ao.otimoangola.app;

import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

public final class AnimacaoUI {

    private AnimacaoUI() {
    }

    // ANIMAÇÃO DE ENTRADA DA TELA
    public static void entrar(View view) {
        if (view == null) return;

        Animation animation = AnimationUtils.loadAnimation(
                view.getContext(),
                R.anim.slide_fade_in
        );

        view.startAnimation(animation);
    }

    // EFEITO SUAVE AO TOCAR
    public static void toque(View view) {
        if (view == null) return;

        view.animate().cancel();

        view.animate()
                .scaleX(0.96f)
                .scaleY(0.96f)
                .setDuration(90)
                .withEndAction(() -> {
                    view.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(110)
                            .start();
                })
                .start();
    }

    // LIMPAR ANIMAÇÃO
    public static void limpar(View view) {
        if (view == null) return;
        view.clearAnimation();
        view.animate().cancel();
        view.setScaleX(1f);
        view.setScaleY(1f);
    }
}
