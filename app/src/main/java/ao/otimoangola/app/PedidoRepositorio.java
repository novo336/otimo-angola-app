
package ao.otimoangola.app;

import android.content.Context;

import org.json.JSONArray;

public final class PedidoRepositorio {

    private PedidoRepositorio() {}

    // CONSULTAR TODAS AS VIAGENS
    public static JSONArray listar(Context context) {
        return PedidoLocal.listar(context);
    }

    // REGISTAR NOVO PEDIDO
    public static String guardar(
            Context context,
            String servico,
            String telefone,
            String origem,
            String destino,
            double distancia,
            double total) {

        return PedidoLocal.guardar(
                context,
                servico,
                telefone,
                origem,
                destino,
                distancia,
                total
        );
    }

    // ACEITAR VIAGEM
    public static boolean aceitar(
            Context context,
            String pedidoId,
            String nome,
            String telefone,
            String matricula,
            String viatura) {

        return PedidoLocal.aceitar(
                context,
                pedidoId,
                nome,
                telefone,
                matricula,
                viatura
        );
    }

    // CONCLUIR VIAGEM
    public static boolean concluir(
            Context context,
            String pedidoId) {

        return PedidoLocal.concluir(context, pedidoId);
    }

    // CANCELAR PEDIDO
    public static boolean cancelar(
            Context context,
            String pedidoId) {

        return PedidoLocal.cancelar(context, pedidoId);
    }
}
