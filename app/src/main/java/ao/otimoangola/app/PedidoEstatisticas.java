
package ao.otimoangola.app;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

public final class PedidoEstatisticas {

    private PedidoEstatisticas() {
    }

    public static JSONObject calcular(Context context) {

        JSONObject resultado = new JSONObject();
        JSONArray pedidos = PedidoLocal.listar(context);

        int total = pedidos.length();
        int pendentes = 0;
        int aceites = 0;
        int concluidos = 0;
        int cancelados = 0;
        int valorConcluido = 0;
        int ganhoMotorista = 0;

        for (int i = 0; i < pedidos.length(); i++) {

            JSONObject pedido = pedidos.optJSONObject(i);

            if (pedido == null) continue;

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

        } catch (Exception e) {
            e.printStackTrace();
        }

        return resultado;
    }

    public static String resumo(Context context) {

        JSONObject dados = calcular(context);

        return "ESTATÍSTICAS DAS VIAGENS\n\n" +
                "Total de pedidos: " + dados.optInt("total") +
                "\nPendentes: " + dados.optInt("pendentes") +
                "\nAceites: " + dados.optInt("aceites") +
                "\nConcluídos: " + dados.optInt("concluidos") +
                "\nCancelados: " + dados.optInt("cancelados") +
                "\n\nValor das viagens concluídas: " +
                dados.optInt("valorConcluido") + " Kz" +
                "\nGanho do motorista (90%): " +
                dados.optInt("ganhoMotorista") + " Kz";
    }
}
