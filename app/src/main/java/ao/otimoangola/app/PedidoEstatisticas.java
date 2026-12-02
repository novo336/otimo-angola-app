
package ao.otimoangola.app;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

public final class PedidoEstatisticas {

    private PedidoEstatisticas() {}

    // CALCULAR ESTATÍSTICAS DO MOTORISTA AUTENTICADO
    public static JSONObject calcular(Context context) {

        JSONObject resultado = new JSONObject();
        JSONArray pedidos = PedidoLocal.listar(context);

        String motoristaId = MotoristaLocal.obterIdConta(context);

        int total = 0;
        int pendentes = 0;
        int aceites = 0;
        int concluidos = 0;
        int cancelados = 0;
        int valorConcluido = 0;
        int ganhoMotorista = 0;

        for (int i = 0; i < pedidos.length(); i++) {

            JSONObject pedido = pedidos.optJSONObject(i);

            if (pedido == null) {
                continue;
            }

            String idAssociado = pedido.optString(
                    "motorista_id",
                    ""
            );

            // Ignorar viagens de outros motoristas
            if (motoristaId.isEmpty()
                    || !motoristaId.equals(idAssociado)) {
                continue;
            }

            total++;

            String estado = pedido.optString("estado", "");
            int valor = pedido.optInt("total", 0);

            if (PedidoEstado.estaPendente(estado)) {
                pendentes++;

            } else if (PedidoEstado.estaAceite(estado)) {
                aceites++;

            } else if (PedidoEstado.estaConcluido(estado)) {
                concluidos++;
                valorConcluido += valor;
                ganhoMotorista += valor * 90 / 100;

            } else if (PedidoEstado.estaCancelado(estado)) {
                cancelados++;
            }
        }

        try {
            resultado.put("total", total);
            resultado.put("pendentes", pendentes);
            resultado.put("aceites", aceites);
            resultado.put("concluidos", concluidos);
            resultado.put("cancelados", cancelados);
            resultado.put("valorConcluido", valorConcluido);
            resultado.put("ganhoMotorista", ganhoMotorista);

        } catch (Exception ignored) {}

        return resultado;
    }

    // APRESENTAR RESUMO
    public static String resumo(Context context) {

        JSONObject dados = calcular(context);

        return "ESTATÍSTICAS DAS MINHAS VIAGENS\n\n"
                + "Total de viagens: "
                + dados.optInt("total") + "\n\n"

                + "Pendentes: "
                + dados.optInt("pendentes") + "\n"

                + "Aceites: "
                + dados.optInt("aceites") + "\n"

                + "Concluídas: "
                + dados.optInt("concluidos") + "\n"

                + "Canceladas: "
                + dados.optInt("cancelados") + "\n\n"

                + "Valor das viagens concluídas: "
                + String.format(
                        java.util.Locale.US,
                        "%,d Kz",
                        dados.optInt("valorConcluido")
                ) + "\n"

                + "Ganho do motorista (90%): "
                + String.format(
                        java.util.Locale.US,
                        "%,d Kz",
                        dados.optInt("ganhoMotorista")
                );
    }
}
