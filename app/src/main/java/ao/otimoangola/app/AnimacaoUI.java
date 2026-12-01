package ao.otimoangola.app;

import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

public final class AnimacaoUI {

    private AnimacaoUI() {
    }

    public static void entrar(View view) {
        if (view == null) return;

        Animation animation = AnimationUtils.loadAnimation(
                view.getContext(),
                R.anim.slide_fade_in
        );

        view.startAnimation(animation);
    }

    public static void limpar(View view) {
        if (view == null) return;
        view.clearAnimation();
    }
}