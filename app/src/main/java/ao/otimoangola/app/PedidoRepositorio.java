
package ao.otimoangola.app;

import android.content.Context;
import org.json.JSONArray;

public final class PedidoRepositorio {

    private static final PedidoFonteDados FONTE =
            new PedidoFonteLocal();

    private PedidoRepositorio() {
    }

    public static JSONArray listar(Context context) {
        return FONTE.listar(context);
    }

    public static String guardar(
            Context context,
            String servico,
            String telefone,
            String origem,
            String destino,
            double distancia,
            double total
    ) {
        return FONTE.guardar(
                context,
                servico,
                telefone,
                origem,
                destino,
                distancia,
                total
        );
    }

    public static boolean aceitar(
            Context context,
            String pedidoId,
            String nome,
            String telefone,
            String matricula,
            String viatura
    ) {
        return FONTE.aceitar(
                context,
                pedidoId,
                nome,
                telefone,
                matricula,
                viatura
        );
    }

    public static boolean concluir(Context context, String pedidoId) {
        return FONTE.concluir(context, pedidoId);
    }

    public static boolean cancelar(Context context, String pedidoId) {
        return FONTE.cancelar(context, pedidoId);
    }
}
