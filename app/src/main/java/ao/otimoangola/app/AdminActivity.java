
package ao.otimoangola.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminActivity extends Activity {

    private final int FUNDO = Color.parseColor("#0D1116");
    private final int CARTAO = Color.parseColor("#192028");
    private final int VERDE = Color.parseColor("#CDFF35");
    private final int BRANCO = Color.WHITE;
    private final int CINZA = Color.LTGRAY;

    private LinearLayout conteudo;

    private int dp(int valor) {
        return (int) (valor * getResources()
                .getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mostrarPainel();
    }

    private GradientDrawable fundoArredondado(int cor) {
        GradientDrawable fundo = new GradientDrawable();
        fundo.setColor(cor);
        fundo.setCornerRadius(dp(16));
        return fundo;
    }

    private TextView texto(String valor, int tamanho, int cor) {
        TextView t = new TextView(this);
        t.setText(valor);
        t.setTextSize(tamanho);
        t.setTextColor(cor);
        t.setPadding(dp(4), dp(6), dp(4), dp(6));
        return t;
    }

    private void mostrarPainel() {

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(FUNDO);

        conteudo = new LinearLayout(this);
        conteudo.setOrientation(LinearLayout.VERTICAL);
        conteudo.setPadding(dp(20), dp(25), dp(20), dp(25));

        scroll.addView(conteudo);
        setContentView(scroll);

        TextView titulo = texto("ÓTIMO ANGOLA", 25, VERDE);
        titulo.setTypeface(null, Typeface.BOLD);
        conteudo.addView(titulo);

        TextView subtitulo = texto(
                "PAINEL DE ADMINISTRAÇÃO", 14, BRANCO
        );
        subtitulo.setTypeface(null, Typeface.BOLD);
        conteudo.addView(subtitulo);

        conteudo.addView(texto(
                "Visão geral dos pedidos guardados neste dispositivo.",
                13, CINZA
        ));

        adicionarEspaco(20);

        carregarEstatisticas();

        adicionarEspaco(20);

        Button atualizar = criarBotao("ATUALIZAR PAINEL");
        atualizar.setOnClickListener(v -> mostrarPainel());
        conteudo.addView(atualizar);

        adicionarEspaco(10);

        Button voltar = criarBotao("VOLTAR");
        voltar.setOnClickListener(v -> finish());
        conteudo.addView(voltar);
    }

    private void carregarEstatisticas() {

        JSONArray pedidos = PedidoRepositorio.listar(this);

        int total = pedidos.length();
        int pendentes = 0;
        int aceites = 0;
        int concluidos = 0;
        int cancelados = 0;

        for (int i = 0; i < pedidos.length(); i++) {

            JSONObject pedido = pedidos.optJSONObject(i);

            if (pedido == null) {
                continue;
            }

            String estado = pedido.optString("estado", "");

            if (PedidoEstado.estaPendente(estado)) {
                pendentes++;
            } else if (PedidoEstado.estaAceite(estado)) {
                aceites++;
            } else if (PedidoEstado.estaConcluido(estado)) {
                concluidos++;
            } else if (PedidoEstado.estaCancelado(estado)) {
                cancelados++;
            }
        }

        adicionarCartao("TOTAL DE PEDIDOS",
                String.valueOf(total));

        adicionarCartao("PEDIDOS PENDENTES",
                String.valueOf(pendentes));

        adicionarCartao("PEDIDOS ACEITES",
                String.valueOf(aceites));

        adicionarCartao("PEDIDOS CONCLUÍDOS",
                String.valueOf(concluidos));

        adicionarCartao("PEDIDOS CANCELADOS",
                String.valueOf(cancelados));

        TextView listaTitulo = texto(
                "PEDIDOS REGISTADOS", 17, VERDE
        );

        listaTitulo.setTypeface(null, Typeface.BOLD);
        listaTitulo.setPadding(0, dp(20), 0, dp(12));
        conteudo.addView(listaTitulo);

        if (total == 0) {
            conteudo.addView(texto(
                    "Ainda não existem pedidos neste dispositivo.",
                    14, CINZA
            ));
            return;
        }

        for (int i = pedidos.length() - 1; i >= 0; i--) {

            JSONObject pedido = pedidos.optJSONObject(i);

            if (pedido == null) {
                continue;
            }

            String servico = pedido.optString(
                    "servico", "Serviço"
            );

            String origem = pedido.optString(
                    "origem", "Não indicada"
            );

            String destino = pedido.optString(
                    "destino", "Não indicado"
            );

            String estado = pedido.optString(
                    "estado", "Pendente"
            );

            String id = pedido.optString(
                    "id", "Sem ID"
            );

            String valor = pedido.optString(
                    "total", "0"
            );

            TextView item = texto(
                    "Pedido: " + id
                    + "\nServiço: " + servico
                    + "\nOrigem: " + origem
                    + "\nDestino: " + destino
                    + "\nEstado: " + estado
                    + "\nValor: " + valor + " Kz",
                    13, BRANCO
            );

            item.setPadding(
                    dp(14), dp(12), dp(14), dp(12)
            );

            item.setBackground(
                    fundoArredondado(CARTAO)
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.bottomMargin = dp(10);
            conteudo.addView(item, params);
        }
    }

    private void adicionarCartao(
            String titulo, String valor) {

        LinearLayout cartao = new LinearLayout(this);
        cartao.setOrientation(LinearLayout.VERTICAL);
        cartao.setPadding(
                dp(16), dp(12), dp(16), dp(12)
        );

        cartao.setBackground(
                fundoArredondado(CARTAO)
        );

        TextView nome = texto(titulo, 13, CINZA);
        nome.setTypeface(null, Typeface.BOLD);

        TextView numero = texto(valor, 27, VERDE);
        numero.setTypeface(null, Typeface.BOLD);

        cartao.addView(nome);
        cartao.addView(numero);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = dp(10);
        conteudo.addView(cartao, params);
    }

    private Button criarBotao(String nome) {

        Button botao = new Button(this);
        botao.setText(nome);
        botao.setTextColor(FUNDO);
        botao.setTextSize(14);
        botao.setTypeface(null, Typeface.BOLD);
        botao.setBackground(
                fundoArredondado(VERDE)
        );

        return botao;
    }

    private void adicionarEspaco(int altura) {

        TextView espaco = new TextView(this);
        espaco.setHeight(dp(altura));
        conteudo.addView(espaco);
    }
}
