
package ao.otimoangola.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

public final class PedidoLocal {

    private static final String PREFS = "OTIMO_PEDIDOS";
    private static final String CHAVE = "lista_pedidos";
    private static final int LIMITE = 30;

    private PedidoLocal() {
    }

    // GUARDAR UM NOVO PEDIDO
    public static void guardar(
            Context context,
            String servico,
            String telefone,
            String origem,
            String destino,
            int distancia,
            int total
    ) {
        SharedPreferences prefs = context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
        );

        JSONArray pedidos = listar(context);

        try {
            JSONObject pedido = new JSONObject();

            pedido.put("id", "OA-" + System.currentTimeMillis());
            pedido.put("servico", servico);
            pedido.put("telefone", telefone);
            pedido.put("origem", origem);
            pedido.put("destino", destino);
            pedido.put("distancia", distancia);
            pedido.put("total", total);
            pedido.put("estado", "Pedido recebido");
            pedido.put("data", System.currentTimeMillis());

            pedidos.put(pedido);

            // Manter apenas os 30 pedidos mais recentes
            JSONArray recentes = new JSONArray();

            int inicio = Math.max(0, pedidos.length() - LIMITE);

            for (int i = inicio; i < pedidos.length(); i++) {
                recentes.put(pedidos.getJSONObject(i));
            }

            prefs.edit()
                    .putString(CHAVE, recentes.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // CARREGAR HISTÓRICO
    public static JSONArray listar(Context context) {

        SharedPreferences prefs = context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
        );

        String dados = prefs.getString(CHAVE, "[]");

        try {
            return new JSONArray(dados);
        } catch (Exception e) {
            return new JSONArray();
        }
    }
}
