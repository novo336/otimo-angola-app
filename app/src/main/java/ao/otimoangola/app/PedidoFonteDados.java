
package ao.otimoangola.app;

import android.content.Context;
import org.json.JSONArray;

public interface PedidoFonteDados {

    JSONArray listar(Context context);

    String guardar(
            Context context,
            String servico,
            String telefone,
            String origem,
            String destino,
            double distancia,
            double total
    );

    String guardar(
            Context context,
            String servico,
            String telefone,
            String origem,
            String destino,
            double distancia,
            double total,
            Double destinoLatitude,
            Double destinoLongitude
    );

    boolean iniciarSincronizacaoSupabase(
            Context context,
            String pedidoId
    );

    boolean concluirSincronizacaoSupabase(
            Context context,
            String pedidoId,
            String pedidoSupabaseId
    );

    boolean aceitar(
            Context context,
            String pedidoId,
            String nome,
            String telefone,
            String matricula,
            String viatura
    );

    boolean concluir(Context context, String pedidoId);

    boolean cancelar(Context context, String pedidoId);

    boolean atualizarLocalizacao(
            Context context,
            String pedidoId,
            double latitude,
            double longitude
    );
}
