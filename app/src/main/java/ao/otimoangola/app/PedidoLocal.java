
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

    // GUARDAR NOVO PEDIDO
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
            pedido.put("estado", "Pendente");
            pedido.put("data", System.currentTimeMillis());

            pedidos.put(pedido);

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

    // LISTAR PEDIDOS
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

    // CANCELAR PEDIDO
    public static boolean cancelar(
            Context context,
            String pedidoId
    ) {
        JSONArray pedidos = listar(context);
        boolean encontrado = false;

        for (int i = 0; i < pedidos.length(); i++) {

            JSONObject pedido = pedidos.optJSONObject(i);

            if (pedido == null) continue;

            if (pedidoId.equals(pedido.optString("id"))) {

                String estado = pedido.optString("estado", "");

                if (!"Pendente".equalsIgnoreCase(estado)) {
                    return false;
                }

                try {
                    pedido.put("estado", "Cancelado");
                    encontrado = true;
                } catch (Exception e) {
                    return false;
                }

                break;
            }
        }

        if (encontrado) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putString(CHAVE, pedidos.toString())
                    .apply();
        }

        return encontrado;
    }
}
