
package ao.otimoangola.app;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class IntroActivity extends Activity {

    private int pagina = 0;

    private final String[] titulos = {
            "Mudanças sem complicação",
            "Transporte de mercadorias",
            "Entregas ao teu alcance",
            "Tudo numa plataforma"
    };

    private final String[] descricoes = {
            "Encontra carrinhas para transportar móveis, electrodomésticos e os teus bens.",
            "Liga-te a motoristas preparados para transportar as tuas cargas.",
            "Envia encomendas e mercadorias de forma simples e prática.",
            "Clientes e motoristas ligados numa só plataforma."
    };

    private final String[] botoes = {
            "CONTINUAR",
            "CONTINUAR",
            "CONTINUAR",
            "COMEÇAR"
    };

    private LinearLayout raiz;
    private LinearLayout pontos;
    private TextView titulo;
    private TextView descricao;
    private Button botao;
    private IlustracaoView ilustracao;

    private float toqueInicialX;

    private final int fundo = Color.rgb(13, 17, 22);
    private final int verde = Color.rgb(205, 255, 53);
    private final int branco = Color.WHITE;
    private final int cinza = Color.rgb(166, 174, 184);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(
                "OTIMO_INTRO",
                MODE_PRIVATE
        );

        if (prefs.getBoolean("concluida", false)) {
            abrirLogin();
            return;
        }

        construirTela();
        atualizarPagina();
    }

    private void construirTela() {

        raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setGravity(Gravity.CENTER_HORIZONTAL);
        raiz.setPadding(dp(24), dp(30), dp(24), dp(22));
        raiz.setBackgroundColor(fundo);

        setContentView(raiz);

        TextView marca = new TextView(this);
        marca.setText("ÓTIMO ANGOLA");
        marca.setTextColor(branco);
        marca.setTextSize(23);
        marca.setTypeface(null, Typeface.BOLD);
        marca.setGravity(Gravity.CENTER);

        raiz.addView(marca, new LinearLayout.LayoutParams(
                -1, dp(42)
        ));

        TextView slogan = new TextView(this);
        slogan.setText("TRANSPORTES • LOGÍSTICA • MUDANÇAS");
        slogan.setTextColor(verde);
        slogan.setTextSize(10);
        slogan.setGravity(Gravity.CENTER);
        slogan.setLetterSpacing(0.08f);

        raiz.addView(slogan, new LinearLayout.LayoutParams(
                -1, dp(28)
        ));

        ilustracao = new IlustracaoView();

        LinearLayout.LayoutParams imagemParams =
                new LinearLayout.LayoutParams(-1, 0, 1.25f);

        imagemParams.topMargin = dp(12);
        raiz.addView(ilustracao, imagemParams);

        titulo = new TextView(this);
        titulo.setTextColor(branco);
        titulo.setTextSize(25);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setGravity(Gravity.CENTER);
        titulo.setMaxLines(2);

        LinearLayout.LayoutParams tituloParams =
                new LinearLayout.LayoutParams(-1, -2);

        tituloParams.topMargin = dp(12);
        raiz.addView(titulo, tituloParams);

        descricao = new TextView(this);
        descricao.setTextColor(cinza);
        descricao.setTextSize(15);
        descricao.setGravity(Gravity.CENTER);
        descricao.setLineSpacing(dp(5), 1f);

        LinearLayout.LayoutParams descricaoParams =
                new LinearLayout.LayoutParams(-1, -2);

        descricaoParams.topMargin = dp(12);
        raiz.addView(descricao, descricaoParams);

        pontos = new LinearLayout(this);
        pontos.setGravity(Gravity.CENTER);
        pontos.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams pontosParams =
                new LinearLayout.LayoutParams(-1, dp(42));

        pontosParams.topMargin = dp(12);
        raiz.addView(pontos, pontosParams);

        botao = new Button(this);
        botao.setTextColor(Color.rgb(13, 17, 22));
        botao.setTextSize(14);
        botao.setTypeface(null, Typeface.BOLD);
        botao.setAllCaps(false);
        botao.setBackground(fundoArredondado(verde, 18));

        LinearLayout.LayoutParams botaoParams =
                new LinearLayout.LayoutParams(-1, dp(54));

        botaoParams.topMargin = dp(8);
        raiz.addView(botao, botaoParams);

        botao.setOnClickListener(v -> avancar());

        TextView saltar = new TextView(this);
        saltar.setText("Saltar apresentação");
        saltar.setTextColor(cinza);
        saltar.setTextSize(13);
        saltar.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams saltarParams =
                new LinearLayout.LayoutParams(-1, dp(38));

        raiz.addView(saltar, saltarParams);

        saltar.setOnClickListener(v -> concluirApresentacao());

        raiz.setOnTouchListener((v, evento) -> {

            if (evento.getAction() == MotionEvent.ACTION_DOWN) {
                toqueInicialX = evento.getX();
                return true;
            }

            if (evento.getAction() == MotionEvent.ACTION_UP) {

                float diferenca = evento.getX() - toqueInicialX;

                if (diferenca < -70) {
                    avancar();
                } else if (diferenca > 70 && pagina > 0) {
                    pagina--;
                    atualizarPagina();
                }

                return true;
            }

            return true;
        });
    }

    private void atualizarPagina() {

        titulo.setText(titulos[pagina]);
        descricao.setText(descricoes[pagina]);
        botao.setText(botoes[pagina]);

        ilustracao.setPagina(pagina);

        pontos.removeAllViews();

        for (int i = 0; i < 4; i++) {

            View ponto = new View(this);

            GradientDrawable forma = new GradientDrawable();
            forma.setShape(GradientDrawable.RECTANGLE);
            forma.setCornerRadius(dp(20));
            forma.setColor(i == pagina ? verde : Color.DKGRAY);

            ponto.setBackground(forma);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            i == pagina ? dp(25) : dp(8),
                            dp(8)
                    );

            params.setMargins(dp(5), 0, dp(5), 0);
            pontos.addView(ponto, params);
        }
    }

    private void avancar() {

        if (pagina < 3) {
            pagina++;
            atualizarPagina();
        } else {
            concluirApresentacao();
        }
    }

    private void concluirApresentacao() {

        getSharedPreferences(
                "OTIMO_INTRO",
                MODE_PRIVATE
        ).edit().putBoolean("concluida", true).apply();

        abrirLogin();
    }

    private void abrirLogin() {

        Intent intent = new Intent(this, AuthActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private GradientDrawable fundoArredondado(
            int cor,
            int raio
    ) {
        GradientDrawable forma = new GradientDrawable();
        forma.setColor(cor);
        forma.setCornerRadius(dp(raio));
        return forma;
    }

    private int dp(float valor) {
        return (int) (valor * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private class IlustracaoView extends View {

        private final Paint pincel =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        private int numeroPagina = 0;

        IlustracaoView() {
            super(IntroActivity.this);
        }

        void setPagina(int numero) {
            numeroPagina = numero;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float w = getWidth();
            float h = getHeight();

            pincel.setColor(Color.rgb(25, 32, 40));

            canvas.drawRoundRect(
                    new RectF(0, 0, w, h),
                    dp(25), dp(25), pincel
            );

            desenharCidade(canvas, w, h);

            if (numeroPagina == 0) {
                desenharCarrinha(canvas, w, h);
                desenharCaixas(canvas, w, h);
            } else if (numeroPagina == 1) {
                desenharCamiao(canvas, w, h);
                desenharCaixas(canvas, w, h);
            } else if (numeroPagina == 2) {
                desenharCarrinha(canvas, w, h);
                desenharEncomendas(canvas, w, h);
            } else {
                desenharCamiao(canvas, w, h);
                desenharEncomendas(canvas, w, h);
            }
        }

        private void desenharCidade(Canvas c, float w, float h) {

            pincel.setColor(Color.rgb(38, 48, 58));

            for (int i = 0; i < 8; i++) {
                float x = i * w / 8f;
                float altura = h * (0.23f + (i % 3) * 0.08f);

                c.drawRect(
                        x, h * 0.50f - altura,
                        x + w / 9f, h * 0.58f,
                        pincel
                );
            }

            pincel.setColor(verde);

            for (int i = 0; i < 8; i++) {
                float x = i * w / 8f + dp(8);
                c.drawCircle(x, h * 0.40f, dp(2), pincel);
            }

            pincel.setColor(Color.rgb(55, 65, 74));
            c.drawRect(0, h * 0.68f, w, h, pincel);

            pincel.setColor(verde);
            c.drawRect(
                    w * 0.12f, h * 0.81f,
                    w * 0.88f, h * 0.815f,
                    pincel
            );
        }

        private void desenharCarrinha(Canvas c, float w, float h) {

            float x = w * 0.16f;
            float y = h * 0.55f;

            pincel.setColor(verde);

            c.drawRoundRect(
                    x, y, x + w * 0.55f, y + h * 0.25f,
                    dp(13), dp(13), pincel
            );

            pincel.setColor(Color.rgb(28, 38, 48));

            Path cabine = new Path();
            cabine.moveTo(x + w * 0.55f, y + h * 0.25f);
            cabine.lineTo(x + w * 0.55f, y + h * 0.07f);
            cabine.lineTo(x + w * 0.70f, y + h * 0.07f);
            cabine.lineTo(x + w * 0.82f, y + h * 0.25f);
            cabine.close();

            c.drawPath(cabine, pincel);

            pincel.setColor(Color.WHITE);

            c.drawRoundRect(
                    x + w * 0.58f, y + h * 0.09f,
                    x + w * 0.69f, y + h * 0.20f,
                    dp(5), dp(5), pincel
            );

            desenharRodas(c, x + w * 0.13f, y + h * 0.25f);
            desenharRodas(c, x + w * 0.67f, y + h * 0.25f);

            texto(c, "OTIMO", x + w * 0.12f,
                    y + h * 0.15f, dp(14), fundo);
        }

        private void desenharCamiao(Canvas c, float w, float h) {

            float x = w * 0.10f;
            float y = h * 0.55f;

            pincel.setColor(verde);

            c.drawRoundRect(
                    x, y, x + w * 0.56f, y + h * 0.25f,
                    dp(8), dp(8), pincel
            );

            pincel.setColor(Color.rgb(48, 59, 70));

            c.drawRoundRect(
                    x + w * 0.56f, y + h * 0.09f,
                    x + w * 0.78f, y + h * 0.25f,
                    dp(8), dp(8), pincel
            );

            pincel.setColor(Color.WHITE);

            c.drawRect(
                    x + w * 0.61f, y + h * 0.11f,
                    x + w * 0.73f, y + h * 0.18f,
                    pincel
            );

            desenharRodas(c, x + w * 0.15f, y + h * 0.25f);
            desenharRodas(c, x + w * 0.65f, y + h * 0.25f);
        }

        private void desenharRodas(Canvas c, float x, float y) {

            pincel.setColor(Color.BLACK);
            c.drawCircle(x, y, dp(13), pincel);

            pincel.setColor(Color.LTGRAY);
            c.drawCircle(x, y, dp(6), pincel);
        }

        private void desenharCaixas(Canvas c, float w, float h) {

            pincel.setColor(Color.rgb(177, 123, 65));

            c.drawRect(
                    w * 0.63f, h * 0.34f,
                    w * 0.82f, h * 0.49f,
                    pincel
            );

            c.drawRect(
                    w * 0.73f, h * 0.22f,
                    w * 0.90f, h * 0.36f,
                    pincel
            );

            pincel.setColor(Color.rgb(230, 184, 119));

            c.drawLine(
                    w * 0.73f, h * 0.22f,
                    w * 0.73f, h * 0.36f,
                    pincel
            );
        }

        private void desenharEncomendas(Canvas c, float w, float h) {

            pincel.setColor(Color.rgb(177, 123, 65));

            c.drawRoundRect(
                    w * 0.65f, h * 0.31f,
                    w * 0.87f, h * 0.49f,
                    dp(8), dp(8), pincel
            );

            pincel.setColor(verde);

            c.drawRect(
                    w * 0.74f, h * 0.31f,
                    w * 0.78f, h * 0.49f,
                    pincel
            );

            pincel.setColor(Color.WHITE);

            texto(
                    c, "ENTREGA",
                    w * 0.76f, h * 0.43f,
                    dp(9), fundo
            );
        }

        private void texto(
                Canvas c,
                String valor,
                float x,
                float y,
                float tamanho,
                int cor
        ) {
            pincel.setColor(cor);
            pincel.setTextSize(tamanho);
            pincel.setTypeface(Typeface.create(
                    "sans-serif", Typeface.BOLD
            ));

            c.drawText(valor, x, y, pincel);
        }
    }
}
