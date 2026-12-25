
package ao.otimoangola.app;

import android.content.Context;
import org.json.JSONArray;

public final class PedidoRepositorio {

    private static PedidoFonteDados FONTE =
            new PedidoFonteLocal();

    private PedidoRepositorio() {
    }

    // CONFIGURAR A FONTE DE DADOS
    public static synchronized void configurarFonte(
            PedidoFonteDados novaFonte
    ) {
        if (novaFonte != null) {
            FONTE = novaFonte;
        }
    }

    // VOLTAR AO ARMAZENAMENTO LOCAL
    public static synchronized void usarFonteLocal() {
        FONTE = new PedidoFonteLocal();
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
                context, servico, telefone, origem,
                destino, distancia, total
        );
    }

    public static String guardar(
            Context context,
            String servico,
            String telefone,
            String origem,
            String destino,
            double distancia,
            double total,
            Double destinoLatitude,
            Double destinoLongitude
    ) {
        return FONTE.guardar(
                context,
                servico,
                telefone,
                origem,
                destino,
                distancia,
                total,
                destinoLatitude,
                destinoLongitude
        );
    }

    public static boolean iniciarSincronizacaoSupabase(
            Context context,
            String pedidoId
    ) {
        return FONTE.iniciarSincronizacaoSupabase(
                context,
                pedidoId
        );
    }

    public static boolean concluirSincronizacaoSupabase(
            Context context,
            String pedidoId,
            String pedidoSupabaseId
    ) {
        return FONTE.concluirSincronizacaoSupabase(
                context,
                pedidoId,
                pedidoSupabaseId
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
                context, pedidoId, nome, telefone,
                matricula, viatura
        );
    }

    public static boolean concluir(Context context, String pedidoId) {
        return FONTE.concluir(context, pedidoId);
    }

    public static boolean cancelar(Context context, String pedidoId) {
        return FONTE.cancelar(context, pedidoId);
    }

    public static boolean atualizarLocalizacao(
            Context context,
            String pedidoId,
            double latitude,
            double longitude
    ) {
        return FONTE.atualizarLocalizacao(
                context,
                pedidoId,
                latitude,
                longitude
        );
    }
}
