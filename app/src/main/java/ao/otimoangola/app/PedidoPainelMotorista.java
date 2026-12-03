package ao.otimoangola.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

public final class PedidoPainelMotorista {

    private PedidoPainelMotorista() {
    }

    public static void mostrar(Activity activity) {

        JSONObject motorista = MotoristaLocal.obter(activity);

        if (motorista == null) {
            new AlertDialog.Builder(activity)
                    .setTitle("Área do motorista")
                    .setMessage("Faz primeiro o teu cadastro de motorista.")
                    .setPositiveButton("Fechar", null)
                    .show();
            return;
        }

        String estado = motorista.optString("estado", "Em análise");

        if (!"Aprovado".equalsIgnoreCase(estado)) {
            new AlertDialog.Builder(activity)
                    .setTitle("Candidatura em análise")
                    .setMessage(
                            MotoristaEstado.obterDescricao(motorista) +
                            "\n\nA aceitação de viagens ficará disponível após aprovação."
                    )
                    .setPositiveButton("Fechar", null)
                    .show();
            return;
        }

        mostrarOpcoes(activity);
    }

    private static void mostrarOpcoes(Activity activity) {

        String[] opcoes = {
                "Consultar pedidos disponíveis",
                "Ver estatísticas das viagens"
        };

        new AlertDialog.Builder(activity)
                .setTitle("Painel do motorista")
                .setItems(opcoes, (dialog, escolha) -> {

                    if (escolha == 0) {
                        mostrarPedidos(activity);
                    } else {
                        mostrarEstatisticas(activity);
                    }
                })
                .setNegativeButton("Fechar", null)
                .show();
    }

    private static void mostrarPedidos(Activity activity) {

        JSONArray todos = PedidoRepositorio.listar(activity);
        JSONArray disponiveis = new JSONArray();

        for (int i = 0; i < todos.length(); i++) {

            JSONObject pedido = todos.optJSONObject(i);

            if (pedido != null &&
                    PedidoEstado.estaPendente(
                            pedido.optString("estado"))) {
                disponiveis.put(pedido);
            }
        }

        if (disponiveis.length() == 0) {
            new AlertDialog.Builder(activity)
                    .setTitle("Pedidos disponíveis")
                    .setMessage("Não existem pedidos pendentes neste dispositivo.")
                    .setPositiveButton("Voltar", (d, w) ->
                            mostrarOpcoes(activity))
                    .show();
            return;
        }

        String[] titulos = new String[disponiveis.length()];

        for (int i = 0; i < disponiveis.length(); i++) {
            titulos[i] = PedidoResumo.gerarTitulo(
                    disponiveis.optJSONObject(i)
            );
        }

        new AlertDialog.Builder(activity)
                .setTitle("Escolhe uma viagem")
                .setItems(titulos, (dialog, escolha) -> {

                    JSONObject pedido =
                            disponiveis.optJSONObject(escolha);

                    mostrarDetalhes(activity, pedido);
                })
                .setNegativeButton("Voltar", (d, w) ->
                        mostrarOpcoes(activity))
                .show();
    }

    private static void mostrarDetalhes(
            Activity activity,
            JSONObject pedido
    ) {

        if (pedido == null) return;

        new AlertDialog.Builder(activity)
                .setTitle("Detalhes da viagem")
                .setMessage(PedidoResumo.gerar(pedido))
                .setPositiveButton("Aceitar viagem", (dialog, which) -> {

                    String resultado = PedidoMotorista.aceitar(
                            activity,
                            pedido.optString("id")
                    );

                    Toast.makeText(
                            activity,
                            resultado,
                            Toast.LENGTH_LONG
                    ).show();

                    if (resultado.startsWith("Viagem aceite")) {
                        mostrarOpcoes(activity);
                    }
                })
                .setNegativeButton("Voltar", (dialog, which) ->
                        mostrarPedidos(activity))
                .show();
    }

    private static void mostrarEstatisticas(Activity activity) {

        new AlertDialog.Builder(activity)
                .setTitle("Estatísticas")
                .setMessage(PedidoEstatisticas.resumo(activity))
                .setPositiveButton("Voltar", (dialog, which) ->
                        mostrarOpcoes(activity))
                .show();
    }
}