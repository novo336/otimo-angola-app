
package ao.otimoangola.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.view.MotionEvent;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    String servico = "Mudanças";
    String origem = "";
    String destino = "";
    String telefoneCliente = "";

    String nomeMotorista = "";
    String telefoneMotorista = "";
    String numeroBI = "";
    String matricula = "";
    String tipoViatura = "";

    int d = 0;
    int totalAtual = 0;

    final int PRECO_MINIMO = 35000;
    final int ACRESCIMO_KM = 1050;

    int id(String n) {
        return getResources().getIdentifier(
                n, "id", getPackageName()
        );
    }

    void on(String n, Runnable r) {
        int i = id(n);

        if (i != 0) {
            View v = findViewById(i);

            if (v != null) {
                v.setOnTouchListener((view, event) -> {

                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start();
                    } else if (
                            event.getAction() == MotionEvent.ACTION_UP ||
                            event.getAction() == MotionEvent.ACTION_CANCEL
                    ) {
                        view.animate().scaleX(1f).scaleY(1f).setDuration(110).start();
                    }

                    return false;
                });

                v.setOnClickListener(x -> r.run());
            }
        }
    }

    void animarTela() {
        View tela = findViewById(android.R.id.content);
        AnimacaoUI.entrar(tela);
    }

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        inicio();
    }

    void inicio() {
        setContentView(R.layout.activity_inicio);
        animarTela();

        TextView saudacao = findViewById(id("txtSaudacaoInicio"));

        if (saudacao != null) {
            saudacao.setText("Bem-vindo de volta");

            String nomeGuardado = getSharedPreferences(
                    "OTIMO_AUTH",
                    MODE_PRIVATE
            ).getString("nome_completo", "");

            if (nomeGuardado != null && !nomeGuardado.trim().isEmpty()) {
                saudacao.setText("Olá, " + nomeGuardado.trim());
            }

            SupabaseAuth.obterPerfil(this, (sucesso, resposta) -> {

                if (isFinishing() || isDestroyed()) return;

                if (sucesso && resposta != null) {

                    JSONObject metadados =
                            resposta.optJSONObject("user_metadata");

                    if (metadados != null) {

                        String nome = metadados
                                .optString("full_name", "")
                                .trim();

                        if (!nome.isEmpty()) {
                            saudacao.setText("Olá, " + nome);
                        }
                    }
                }
            });
        }

        on("cardMudancas", () -> {
            servico = "Mudanças";
            form();
        });

        on("cardMercadorias", () -> {
            servico = "Transporte de mercadorias";
            form();
        });

        on("cardExpressas", () -> {
            servico = "Entregas";
            form();
        });

        on("btnVerHorarios", () -> {
            servico = "Mudanças";
            form();
        });

        on("btnMotorista", this::menuMotorista);
        on("btnPerfil", this::perfil);
    }

    void perfil() {
        setContentView(R.layout.activity_perfil);
        animarTela();

        TextView nome = findViewById(id("txtNomePerfil"));
        TextView email = findViewById(id("txtEmailPerfil"));
        TextView telefone = findViewById(id("txtTelefonePerfil"));
        LinearLayout historico = findViewById(id("layoutHistoricoPedidos"));

        if (nome != null) nome.setText("Minha conta ÓTIMO");
        if (email != null) email.setText("A consultar email...");

        if (telefone != null) {
            telefone.setText(
                    telefoneCliente.isEmpty()
                            ? "Telefone não informado"
                            : "Telefone: " + telefoneCliente
            );
        }

        carregarHistorico(historico);

        on("btnVoltarPerfil", this::inicio);

        on("btnEditarPerfil", () -> {
            Toast.makeText(this,
                    "A edição de informações será a próxima funcionalidade.",
                    Toast.LENGTH_LONG).show();
        });

        on("btnTerminarSessao", this::sairDaConta);

        SupabaseAuth.obterPerfil(this, (sucesso, resposta) -> {
            if (isFinishing() || isDestroyed()) return;

            if (sucesso) {
                String emailReal = resposta.optString("email", "");

                if (email != null) {
                    email.setText(emailReal.isEmpty()
                            ? "Email não disponível" : emailReal);
                }

                if (nome != null && !emailReal.isEmpty()) {
                    nome.setText("Utilizador autenticado");
                }
            } else if (email != null) {
                email.setText("Não foi possível carregar o email");
            }
        });
    }

    void carregarHistorico(LinearLayout historico) {
        if (historico == null) return;

        historico.removeAllViews();

        JSONArray pedidos = PedidoRepositorio.listar(this);

        if (pedidos.length() == 0) {
            TextView vazio = new TextView(this);
            vazio.setText(
                    "Ainda não tens pedidos registados.\n\n" +
                    "Quando confirmares um pedido, ele aparecerá aqui."
            );
            vazio.setTextColor(getResources().getColor(R.color.gray_text));
            vazio.setTextSize(14);
            vazio.setPadding(8, 20, 8, 20);
            historico.addView(vazio);
            return;
        }

        for (int i = pedidos.length() - 1; i >= 0; i--) {
            JSONObject pedido = pedidos.optJSONObject(i);
            if (pedido == null) continue;

            final JSONObject selecionado = pedido;
            TextView cartao = new TextView(this);

            String texto =
                    pedido.optString("servico") +
                    "\n" + pedido.optString("origem") +
                    " → " + pedido.optString("destino") +
                    "\n" + pedido.optInt("total") + " Kz" +
                    "\nEstado: " + pedido.optString("estado") +
                    "\n\nTOCA PARA VER DETALHES";

            cartao.setText(texto);
            cartao.setTextColor(getResources().getColor(R.color.white));
            cartao.setTextSize(14);
            cartao.setPadding(18, 18, 18, 18);
            cartao.setBackgroundResource(R.drawable.card_background);

            LinearLayout.LayoutParams parametros =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            parametros.bottomMargin = 14;
            historico.addView(cartao, parametros);

            cartao.setOnClickListener(v -> mostrarDetalhes(selecionado));
        }
    }

    void mostrarDetalhes(JSONObject pedido) {
        String data = new SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
        ).format(new Date(pedido.optLong("data")));

        String detalhes =
                "Referência: " + pedido.optString("id") +
                "\n\nServiço: " + pedido.optString("servico") +
                "\nTelefone: " + pedido.optString("telefone") +
                "\nOrigem: " + pedido.optString("origem") +
                "\nDestino: " + pedido.optString("destino") +
                "\nDistância: " + pedido.optInt("distancia") + " km" +
                "\nValor: " + pedido.optInt("total") + " Kz" +
                "\nEstado: " + pedido.optString("estado") +
                "\nData: " + data;

        AlertDialog.Builder dialog = new AlertDialog.Builder(this);
        dialog.setTitle("Detalhes do pedido");
        dialog.setMessage(detalhes);
        dialog.setNegativeButton("Fechar", (d, w) -> d.dismiss());

        String estado = pedido.optString("estado", "");

        if ("Pendente".equalsIgnoreCase(estado)) {
            dialog.setPositiveButton(
                    "Cancelar pedido",
                    (d, w) -> confirmarCancelamento(pedido.optString("id"))
            );
        }

        dialog.show();
    }

    void confirmarCancelamento(String pedidoId) {
        new AlertDialog.Builder(this)
                .setTitle("Cancelar pedido?")
                .setMessage("Tens a certeza de que pretendes cancelar este pedido?")
                .setNegativeButton("Não", null)
                .setPositiveButton("Sim, cancelar", (dialog, which) -> {

                    boolean cancelado = PedidoRepositorio.cancelar(this, pedidoId);

                    if (cancelado) {
                        Toast.makeText(this, "Pedido cancelado.", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this,
                                "Não foi possível cancelar este pedido.",
                                Toast.LENGTH_LONG).show();
                    }

                    perfil();
                })
                .show();
    }

    void menuMotorista() {
        String[] opcoes = {
                "Consultar pedidos disponíveis",
                "Cadastro de motorista",
                "Meu perfil de motorista"
        };

        new AlertDialog.Builder(this)
                .setTitle("Área do motorista")
                .setItems(opcoes, (dialog, escolha) -> {
                    if (escolha == 0) painelMotorista();
                    else if (escolha == 1) motorista();
                    else perfilMotorista();
                })
                .setNegativeButton("Voltar", null)
                .show();
    }

    void perfilMotorista() {
        JSONObject dados = MotoristaLocal.obter(this);

        if (dados == null) {
            new AlertDialog.Builder(this)
                    .setTitle("Perfil do motorista")
                    .setMessage("Ainda não existe um cadastro de motorista neste dispositivo.")
                    .setPositiveButton("Cadastrar", (dialog, which) -> motorista())
                    .setNegativeButton("Voltar", null)
                    .show();
            return;
        }

        String detalhes =
                "Nome: " + dados.optString("nome") +
                "\nTelefone: " + dados.optString("telefone") +
                "\nMatrícula: " + dados.optString("matricula") +
                "\nViatura: " + dados.optString("tipoViatura") +
                "\n\nEstado da candidatura: " +
                dados.optString("estado", "Em análise");

        new AlertDialog.Builder(this)
                .setTitle("Meu perfil de motorista")
                .setMessage(detalhes)
                .setPositiveButton("Fechar", null)
                .show();
    }

    void painelMotorista() {
        PedidoPainelMotorista.mostrar(this);
    }

    void mostrarDetalhesMotorista(JSONObject pedido) {
        String detalhes =
                "Serviço: " + pedido.optString("servico") +
                "\nTelefone do cliente: " + pedido.optString("telefone") +
                "\nOrigem: " + pedido.optString("origem") +
                "\nDestino: " + pedido.optString("destino") +
                "\nDistância: " + pedido.optInt("distancia") + " km" +
                "\nValor: " + pedido.optInt("total") + " Kz" +
                "\nEstado: " + pedido.optString("estado");

        new AlertDialog.Builder(this)
                .setTitle("Pedido disponível")
                .setMessage(detalhes)
                .setPositiveButton("Fechar", null)
                .show();
    }

    void sairDaConta() {
        Toast.makeText(this, "A terminar sessão...", Toast.LENGTH_SHORT).show();

        SupabaseAuth.terminarSessao(this, (sucesso, resposta) -> {
            Intent intent = new Intent(MainActivity.this, AuthActivity.class);
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
            );
            startActivity(intent);
            finish();
        });
    }

    void form() {
        setContentView(R.layout.activity_lista_viagens);
        animarTela();

        destino = "";

        TextView t = findViewById(id("txtServicoEscolhido"));
        if (t != null) t.setText("Serviço: " + servico);

        on("btnVoltarLista", this::inicio);

        on("btnMapa", () -> {
            destino = "Kilamba (mapa)";
            TextView tm = findViewById(id("txtDestinoMapa"));
            if (tm != null) tm.setText("Destino: " + destino + " ✅");
        });

        on("btnCalcular", this::ler);
    }

    void ler() {
        EditText et = findViewById(id("editTelefoneCliente"));
        EditText eo = findViewById(id("editOrigem"));
        EditText edest = findViewById(id("editDestino"));
        EditText ed = findViewById(id("editDistancia"));

        if (et == null || eo == null || edest == null || ed == null) {
            Toast.makeText(this, "Erro ao carregar os campos.", Toast.LENGTH_LONG).show();
            return;
        }

        telefoneCliente = et.getText().toString().trim();
        origem = eo.getText().toString().trim();
        destino = edest.getText().toString().trim();
        String distanciaTexto = ed.getText().toString().trim();

        if (telefoneCliente.isEmpty()) {
            et.setError("Introduza o seu telefone");
            et.requestFocus();
            return;
        }

        if (origem.isEmpty()) {
            eo.setError("Introduza a origem");
            eo.requestFocus();
            return;
        }

        if (destino.isEmpty()) {
            edest.setError("Introduza o destino");
            edest.requestFocus();
            return;
        }

        if (distanciaTexto.isEmpty()) {
            ed.setError("Introduza a distância");
            ed.requestFocus();
            return;
        }

        try {
            double distancia = Double.parseDouble(distanciaTexto.replace(",", "."));
            if (distancia <= 0) {
                ed.setError("Distância inválida");
                ed.requestFocus();
                return;
            }
            d = (int) Math.ceil(distancia);
        } catch (Exception e) {
            ed.setError("Introduza uma distância válida");
            ed.requestFocus();
            return;
        }

        estimativa();
    }

    void estimativa() {
        setContentView(R.layout.activity_reserva);
        animarTela();

        totalAtual = PRECO_MINIMO + ACRESCIMO_KM * d;

        int comissao = totalAtual * 10 / 100;
        int motorista = totalAtual - comissao;

        TextView a = findViewById(id("txtDetalheViagem"));
        if (a != null) {
            a.setText(
                    "Serviço: " + servico +
                    "\nTelefone: " + telefoneCliente +
                    "\nOrigem: " + origem +
                    "\nDestino: " + destino +
                    "\nDistância: " + d + " km"
            );
        }

        TextView b = findViewById(id("txtCalculo"));
        if (b != null) {
            b.setText(
                    "CÁLCULO DA VIAGEM\n\n" +
                    "Base: " + PRECO_MINIMO + " Kz\n" +
                    d + " km x " + ACRESCIMO_KM +
                    " = " + (d * ACRESCIMO_KM) + " Kz\n\n" +
                    "TOTAL: " + totalAtual + " Kz\n\n" +
                    "Cliente paga: " + totalAtual + " Kz\n" +
                    "Motorista recebe 90%: " + motorista + " Kz\n" +
                    "ÓTIMO recebe 10%: " + comissao + " Kz"
            );
        }

        on("btnVoltarConfirmar", this::form);
        on("btnPagar", this::sucesso);
    }

    // VALIDAR E GUARDAR PEDIDO
    void sucesso() {

        String erro = PedidoValidacao.validar(
                servico,
                telefoneCliente,
                origem,
                destino,
                d,
                totalAtual
        );

        if (!erro.isEmpty()) {
            Toast.makeText(
                    this,
                    erro,
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        String pedidoId = PedidoRepositorio.guardar(
                this,
                servico,
                telefoneCliente,
                origem,
                destino,
                d,
                totalAtual
        );

        if (pedidoId == null || pedidoId.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Não foi possível guardar o pedido. Tenta novamente.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        mostrarTelaSucesso();
    }

    // MOSTRAR SUCESSO SEM CRIAR OUTRO PEDIDO
    void mostrarTelaSucesso() {
        setContentView(R.layout.activity_sucesso);
        animarTela();

        on("btnVoltarInicio", this::inicio);
        on("btnRastrear", this::rastreio);
    }

    // ECRÃ DE RASTREAMENTO
    void rastreio() {
        setContentView(R.layout.activity_rastreamento);
        animarTela();

        // Volta ao ecrã de sucesso sem guardar novamente o pedido.
        on("btnVoltarRastreio", this::mostrarTelaSucesso);
    }

    void motorista() {
        setContentView(R.layout.activity_motorista);
        animarTela();

        on("btnVoltarMotorista", this::inicio);
        on("btnEnviarKyc", this::validarMotorista);
    }

    void validarMotorista() {
        EditText nome = findViewById(id("editNomeMotorista"));
        EditText telefone = findViewById(id("editTelefoneMotorista"));
        EditText bi = findViewById(id("editNumeroBI"));
        EditText placa = findViewById(id("editMatricula"));
        EditText viatura = findViewById(id("editTipoViatura"));

        if (nome == null || telefone == null || bi == null || placa == null || viatura == null) {
            Toast.makeText(this, "Erro ao carregar o formulário.", Toast.LENGTH_LONG).show();
            return;
        }

        nomeMotorista = nome.getText().toString().trim();
        telefoneMotorista = telefone.getText().toString().trim();
        numeroBI = bi.getText().toString().trim();
        matricula = placa.getText().toString().trim();
        tipoViatura = viatura.getText().toString().trim();

        if (nomeMotorista.isEmpty()) {
            nome.setError("Introduza o nome completo");
            nome.requestFocus();
            return;
        }

        if (telefoneMotorista.isEmpty()) {
            telefone.setError("Introduza o telefone");
            telefone.requestFocus();
            return;
        }

        if (numeroBI.isEmpty()) {
            bi.setError("Introduza o número do BI");
            bi.requestFocus();
            return;
        }

        if (matricula.isEmpty()) {
            placa.setError("Introduza a matrícula");
            placa.requestFocus();
            return;
        }

        if (tipoViatura.isEmpty()) {
            viatura.setError("Introduza o tipo de viatura");
            viatura.requestFocus();
            return;
        }

        boolean guardado = MotoristaLocal.guardar(
                this,
                nomeMotorista,
                telefoneMotorista,
                matricula,
                tipoViatura
        );

        if (guardado) {
            new AlertDialog.Builder(this)
                    .setTitle("Cadastro guardado")
                    .setMessage(
                            "Os teus dados básicos foram guardados neste dispositivo.\n\n" +
                            "Estado da candidatura: Em análise.\n\n" +
                            "A verificação KYC ainda não foi enviada para um servidor."
                    )
                    .setPositiveButton("Ver meu perfil", (dialog, which) -> perfilMotorista())
                    .setNegativeButton("Fechar", null)
                    .show();
        } else {
            Toast.makeText(this,
                    "Não foi possível guardar o cadastro.",
                    Toast.LENGTH_LONG).show();
        }
    }
}
