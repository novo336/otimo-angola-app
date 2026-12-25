
package ao.otimoangola.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class PedidoLocal {

    private static final String PREFS = "OTIMO_PEDIDOS";
    private static final String CHAVE = "lista_pedidos";
    private static final int LIMITE = 30;
    public static final String SINCRONIZACAO_A_ENVIAR = "A_ENVIAR";
    public static final String SINCRONIZACAO_CONFIRMADA = "CONFIRMADA";
    public static final String SINCRONIZACAO_NAO_CONFIRMADA =
            "NAO_CONFIRMADA";

    private PedidoLocal() {}

    // CRIAR E GUARDAR PEDIDO
    public static String guardar(
            Context context,
            String servico,
            String telefone,
            String origem,
            String destino,
            double distancia,
            double total) {
        return guardar(
                context,
                servico,
                telefone,
                origem,
                destino,
                distancia,
                total,
                null,
                null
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
        if (!coordenadasDestinoValidas(
                destinoLatitude,
                destinoLongitude
        )) {
            return "";
        }

        JSONArray lista = listar(context);
        JSONObject pedido = new JSONObject();

        String id = "OA-" + System.currentTimeMillis();

        try {
            pedido.put("id", id);
            pedido.put("servico", servico);
            pedido.put("telefone", telefone);
            pedido.put("origem", origem);
            pedido.put("destino", destino);
            pedido.put("distancia", distancia);
            pedido.put("total", total);
            pedido.put("estado", "Pendente");
            pedido.put("motorista", "");
            pedido.put("telefoneMotorista", "");
            pedido.put("matricula", "");
            pedido.put("viatura", "");
            pedido.put("motorista_id", "");
            pedido.put("data", System.currentTimeMillis());
            pedido.put("sincronizacao_supabase", "NAO_ENVIADO");
            pedido.put("supabase_post_tentado", false);

            if (destinoLatitude != null) {
                pedido.put("destino_latitude", destinoLatitude);
                pedido.put("destino_longitude", destinoLongitude);
            }

            lista.put(pedido);

            while (lista.length() > LIMITE) {
                lista.remove(0);
            }

            if (guardarLista(context, lista)) {
                return id;
            }

            return "";

        } catch (Exception e) {
            return "";
        }
    }

    public static synchronized boolean iniciarSincronizacaoSupabase(
            Context context,
            String pedidoId
    ) {
        JSONArray lista = listar(context);

        for (int i = 0; i < lista.length(); i++) {
            JSONObject pedido = lista.optJSONObject(i);

            if (pedido == null
                    || !pedidoId.equals(pedido.optString("id"))) {
                continue;
            }

            if (pedido.optBoolean("supabase_post_tentado", false)
                    || SINCRONIZACAO_CONFIRMADA.equals(
                            pedido.optString("sincronizacao_supabase")
                    )
                    || !"NAO_ENVIADO".equals(
                            pedido.optString("sincronizacao_supabase")
                    )) {
                return false;
            }

            try {
                pedido.put("supabase_post_tentado", true);
                pedido.put(
                        "sincronizacao_supabase",
                        SINCRONIZACAO_A_ENVIAR
                );
                pedido.remove("erro_sincronizacao_supabase");
                return guardarLista(context, lista);
            } catch (JSONException e) {
                return false;
            }
        }

        return false;
    }

    public static boolean concluirSincronizacaoSupabase(
            Context context,
            String pedidoId,
            String pedidoSupabaseId
    ) {
        JSONArray lista = listar(context);

        for (int i = 0; i < lista.length(); i++) {
            JSONObject pedido = lista.optJSONObject(i);

            if (pedido == null
                    || !pedidoId.equals(pedido.optString("id"))) {
                continue;
            }

            if (SINCRONIZACAO_CONFIRMADA.equals(
                    pedido.optString("sincronizacao_supabase")
            )) {
                return pedidoSupabaseId != null
                        && pedidoSupabaseId.equals(
                                pedido.optString("supabase_id")
                        );
            }

            try {
                if (pedidoSupabaseId == null
                        || pedidoSupabaseId.trim().isEmpty()) {
                    pedido.put(
                            "sincronizacao_supabase",
                            SINCRONIZACAO_NAO_CONFIRMADA
                    );
                    pedido.remove("supabase_id");
                } else {
                    pedido.put("supabase_id", pedidoSupabaseId);
                    pedido.put(
                            "sincronizacao_supabase",
                            SINCRONIZACAO_CONFIRMADA
                    );
                }

                pedido.remove("erro_sincronizacao_supabase");
                return guardarLista(context, lista);
            } catch (JSONException e) {
                return false;
            }
        }

        return false;
    }

    private static boolean coordenadasDestinoValidas(
            Double latitude,
            Double longitude
    ) {
        if (latitude == null || longitude == null) {
            return latitude == null && longitude == null;
        }

        return Double.isFinite(latitude)
                && Double.isFinite(longitude)
                && latitude >= -90
                && latitude <= 90
                && longitude >= -180
                && longitude <= 180;
    }

    // LISTAR PEDIDOS
    public static JSONArray listar(Context context) {

        String texto = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(CHAVE, "[]");

        try {
            return new JSONArray(texto);
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    // ACEITAR PEDIDO E ASSOCIAR AO MOTORISTA
    public static boolean aceitar(
            Context context,
            String pedidoId,
            String nome,
            String telefone,
            String matricula,
            String viatura) {

        JSONArray lista = listar(context);

        JSONObject motorista = MotoristaLocal.obter(context);

        if (motorista == null) {
            return false;
        }

        String motoristaId = motorista.optString("auth_user_id", "");

        for (int i = 0; i < lista.length(); i++) {

            JSONObject pedido = lista.optJSONObject(i);

            if (pedido == null) {
                continue;
            }

            if (!pedidoId.equals(pedido.optString("id"))) {
                continue;
            }

            if (!"Pendente".equalsIgnoreCase(
                    pedido.optString("estado"))) {
                return false;
            }

            try {
                pedido.put("estado", "Aceite");
                pedido.put("motorista", nome);
                pedido.put("telefoneMotorista", telefone);
                pedido.put("matricula", matricula);
                pedido.put("viatura", viatura);
                pedido.put("motorista_id", motoristaId);

                return guardarLista(context, lista);

            } catch (Exception e) {
                return false;
            }
        }

        return false;
    }

    // CONCLUIR VIAGEM
    public static boolean concluir(
            Context context,
            String pedidoId) {

        return alterarEstado(
                context,
                pedidoId,
                "Aceite",
                "Concluído"
        );
    }

    // CANCELAR PEDIDO
    public static boolean cancelar(
            Context context,
            String pedidoId) {

        return alterarEstado(
                context,
                pedidoId,
                "Pendente",
                "Cancelado"
        );
    }

    // ALTERAR ESTADO
    private static boolean alterarEstado(
            Context context,
            String pedidoId,
            String estadoAtual,
            String novoEstado) {

        JSONArray lista = listar(context);

        for (int i = 0; i < lista.length(); i++) {

            JSONObject pedido = lista.optJSONObject(i);

            if (pedido == null) {
                continue;
            }

            if (!pedidoId.equals(pedido.optString("id"))) {
                continue;
            }

            if (!estadoAtual.equalsIgnoreCase(
                    pedido.optString("estado"))) {
                return false;
            }

            try {
                pedido.put("estado", novoEstado);

                return guardarLista(context, lista);

            } catch (Exception e) {
                return false;
            }
        }

        return false;
    }

    // GUARDAR A ÚLTIMA LOCALIZAÇÃO CONHECIDA DO PEDIDO
    public static boolean atualizarLocalizacao(
            Context context,
            String pedidoId,
            double latitude,
            double longitude
    ) {
        JSONArray lista = listar(context);

        for (int i = 0; i < lista.length(); i++) {
            JSONObject pedido = lista.optJSONObject(i);

            if (pedido == null
                    || !pedidoId.equals(pedido.optString("id"))) {
                continue;
            }

            try {
                pedido.put("latitude", latitude);
                pedido.put("longitude", longitude);
                pedido.put(
                        "localizacao_atualizada_em",
                        System.currentTimeMillis()
                );

                return guardarLista(context, lista);
            } catch (Exception e) {
                return false;
            }
        }

        return false;
    }

    // GUARDAR LISTA E CONFIRMAR A GRAVAÇÃO
    private static boolean guardarLista(
            Context context,
            JSONArray lista) {

        try {
            SharedPreferences preferencias =
                    context.getApplicationContext()
                            .getSharedPreferences(
                                    PREFS,
                                    Context.MODE_PRIVATE
                            );

            return preferencias.edit()
                    .putString(CHAVE, lista.toString())
                    .commit();

        } catch (Exception e) {
            return false;
        }
    }
}
