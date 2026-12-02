
package ao.otimoangola.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.view.MotionEvent;
import android.widget.TextView;
import android.widget.EditText;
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

    // CLIQUES E EFEITOS DE TOQUE
    void on(String n, Runnable r) {
        int i = id(n);

        if (i != 0) {
            View v = findViewById(i);

            if (v != null) {
                v.setOnTouchListener((view, event) -> {

                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        view.animate()
                                .scaleX(0.96f)
                                .scaleY(0.96f)
                                .setDuration(90)
                                .start();

                    } else if (
                            event.getAction() == MotionEvent.ACTION_UP ||
                            event.getAction() == MotionEvent.ACTION_CANCEL
                    ) {
                        view.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(110)
                                .start();
                    }

                    return false;
                });

                v.setOnClickListener(x -> r.run());
            }
        }
    }

    // ANIMAÇÃO DE ENTRADA
    void animarTela() {
        View tela = findViewById(android.R.id.content);
        AnimacaoUI.entrar(tela);
    }

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        inicio();
    }

    // ECRÃ INICIAL
    void inicio() {
        setContentView(R.layout.activity_inicio);
        animarTela();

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

        on("btnMotorista", this::motorista);
        on("btnPerfil", this::perfil);
    }

    // PERFIL E HISTÓRICO
    void perfil() {
        setContentView(R.layout.activity_perfil);
        animarTela();

        TextView nome = findViewById(id("txtNomePerfil"));
        TextView email = findViewById(id("txtEmailPerfil"));
        TextView telefone = findViewById(id("txtTelefonePerfil"));
        TextView historico = findViewById(id("txtHistoricoPedidos"));

        if (nome != null) {
            nome.setText("Minha conta ÓTIMO");
        }

        if (email != null) {
            email.setText("A consultar email...");
        }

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
                    email.setText(
                            emailReal.isEmpty()
                                    ? "Email não disponível"
                                    : emailReal
                    );
                }

                if (nome != null && !emailReal.isEmpty()) {
                    nome.setText("Utilizador autenticado");
                }

            } else {
                if (email != null) {
                    email.setText("Não foi possível carregar o email");
                }
            }
        });
    }

    // CARREGAR HISTÓRICO
    void carregarHistorico(TextView historico) {

        if (historico == null) return;

        JSONArray pedidos = PedidoLocal.listar(this);

        if (pedidos.length() == 0) {
            historico.setText(
                    "Ainda não tens pedidos registados.\n\n" +
                    "Quando confirmares um pedido, ele aparecerá aqui."
            );
            return;
        }

        StringBuilder texto = new StringBuilder();

        for (int i = pedidos.length() - 1; i >= 0; i--) {

            JSONObject pedido = pedidos.optJSONObject(i);

            if (pedido == null) continue;

            String data = new SimpleDateFormat(
                    "dd/MM/yyyy HH:mm",
                    Locale.getDefault()
            ).format(new Date(pedido.optLong("data")));

            texto.append("PEDIDO ")
                    .append(pedido.optString("id"))
                    .append("\n");

            texto.append("Serviço: ")
                    .append(pedido.optString("servico"))
                    .append("\n");

            texto.append("Origem: ")
                    .append(pedido.optString("origem"))
                    .append("\n");

            texto.append("Destino: ")
                    .append(pedido.optString("destino"))
                    .append("\n");

            texto.append("Distância: ")
                    .append(pedido.optInt("distancia"))
                    .append(" km\n");

            texto.append("Valor: ")
                    .append(pedido.optInt("total"))
                    .append(" Kz\n");

            texto.append("Estado: ")
                    .append(pedido.optString("estado"))
                    .append("\n");

            texto.append("Data: ")
                    .append(data)
                    .append("\n\n");

            texto.append("------------------------------\n\n");
        }

        historico.setText(texto.toString());
    }

    // TERMINAR SESSÃO
    void sairDaConta() {

        Toast.makeText(this,
                "A terminar sessão...",
                Toast.LENGTH_SHORT).show();

        SupabaseAuth.terminarSessao(this, (sucesso, resposta) -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AuthActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }

    // FORMULÁRIO DO CLIENTE
    void form() {
        setContentView(R.layout.activity_lista_viagens);
        animarTela();

        destino = "";

        TextView t = findViewById(id("txtServicoEscolhido"));

        if (t != null) {
            t.setText("Serviço: " + servico);
        }

        on("btnVoltarLista", this::inicio);

        on("btnMapa", () -> {
            destino = "Kilamba (mapa)";

            TextView tm = findViewById(id("txtDestinoMapa"));

            if (tm != null) {
                tm.setText("Destino: " + destino + " ✅");
            }
        });

        on("btnCalcular", this::ler);
    }

    // LER DADOS DO CLIENTE
    void ler() {

        EditText et = findViewById(id("editTelefoneCliente"));
        EditText eo = findViewById(id("editOrigem"));
        EditText edest = findViewById(id("editDestino"));
        EditText ed = findViewById(id("editDistancia"));

        if (et == null || eo == null ||
                edest == null || ed == null) {

            Toast.makeText(this,
                    "Erro ao carregar os campos.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        telefoneCliente = et.getText().toString().trim();
        origem = eo.getText().toString().trim();
        destino = edest.getText().toString().trim();

        String distanciaTexto =
                ed.getText().toString().trim();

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
            double distancia = Double.parseDouble(
                    distanciaTexto.replace(",", ".")
            );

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

    // CALCULAR PREÇO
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
                    "Motorista recebe 90%: " +
                    motorista + " Kz\n" +
                    "ÓTIMO recebe 10%: " +
                    comissao + " Kz"
            );
        }

        on("btnVoltarConfirmar", this::form);
        on("btnPagar", this::sucesso);
    }

    // REGISTAR PEDIDO LOCALMENTE
    void sucesso() {

        PedidoLocal.guardar(
                this,
                servico,
                telefoneCliente,
                origem,
                destino,
                d,
                totalAtual
        );

        setContentView(R.layout.activity_sucesso);
        animarTela();

        on("btnVoltarInicio", this::inicio);
        on("btnRastrear", this::rastreio);
    }

    // RASTREAMENTO
    void rastreio() {
        setContentView(R.layout.activity_rastreamento);
        animarTela();

        on("btnVoltarRastreio", this::sucesso);
    }

    // CADASTRO DO MOTORISTA
    void motorista() {
        setContentView(R.layout.activity_motorista);
        animarTela();

        on("btnVoltarMotorista", this::inicio);
        on("btnEnviarKyc", this::validarMotorista);
    }

    // VALIDAR CADASTRO DO MOTORISTA
    void validarMotorista() {

        EditText nome = findViewById(id("editNomeMotorista"));
        EditText telefone = findViewById(id("editTelefoneMotorista"));
        EditText bi = findViewById(id("editNumeroBI"));
        EditText placa = findViewById(id("editMatricula"));
        EditText viatura = findViewById(id("editTipoViatura"));

        if (nome == null || telefone == null ||
                bi == null || placa == null || viatura == null) {

            Toast.makeText(this,
                    "Erro ao carregar o formulário.",
                    Toast.LENGTH_LONG).show();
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

        Toast.makeText(this,
                "Dados preenchidos com sucesso! Próxima etapa: envio seguro para verificação KYC.",
                Toast.LENGTH_LONG).show();
    }
}
