
package ao.otimoangola.app;

import android.content.Context;
import org.json.JSONArray;

public final class PedidoFonteLocal implements PedidoFonteDados {

    @Override
    public JSONArray listar(Context context) {
        return PedidoLocal.listar(context);
    }

    @Override
    public String guardar(
            Context context,
            String servico,
            String telefone,
            String origem,
            String destino,
            double distancia,
            double total
    ) {
        return PedidoLocal.guardar(
                context, servico, telefone, origem,
                destino, distancia, total
        );
    }

    @Override
    public String guardar(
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
        return PedidoLocal.guardar(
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

    @Override
    public boolean iniciarSincronizacaoSupabase(
            Context context,
            String pedidoId
    ) {
        return PedidoLocal.iniciarSincronizacaoSupabase(
                context,
                pedidoId
        );
    }

    @Override
    public boolean concluirSincronizacaoSupabase(
            Context context,
            String pedidoId,
            String pedidoSupabaseId
    ) {
        return PedidoLocal.concluirSincronizacaoSupabase(
                context,
                pedidoId,
                pedidoSupabaseId
        );
    }

    @Override
    public boolean aceitar(
            Context context,
            String pedidoId,
            String nome,
            String telefone,
            String matricula,
            String viatura
    ) {
        return PedidoLocal.aceitar(
                context, pedidoId, nome, telefone,
                matricula, viatura
        );
    }

    @Override
    public boolean concluir(Context context, String pedidoId) {
        return PedidoLocal.concluir(context, pedidoId);
    }

    @Override
    public boolean cancelar(Context context, String pedidoId) {
        return PedidoLocal.cancelar(context, pedidoId);
    }

    @Override
    public boolean atualizarLocalizacao(
            Context context,
            String pedidoId,
            double latitude,
            double longitude
    ) {
        return PedidoLocal.atualizarLocalizacao(
                context,
                pedidoId,
                latitude,
                longitude
        );
    }
}
