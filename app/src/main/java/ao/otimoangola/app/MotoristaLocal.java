
package ao.otimoangola.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class MotoristaLocal {

    private static final String PREFS = "OTIMO_MOTORISTA";
    private static final String CHAVE = "dados_motorista";

    private MotoristaLocal() {}

    // OBTER ID DA CONTA AUTENTICADA
    public static String obterIdConta(Context context) {

        return context.getApplicationContext()
                .getSharedPreferences(
                        "OTIMO_AUTH",
                        Context.MODE_PRIVATE
                )
                .getString("user_id", "");
    }

    // GUARDAR PERFIL DO MOTORISTA
    public static void guardar(
            Context context,
            String nome,
            String telefone,
            String matricula,
            String tipoViatura) {

        JSONObject dados = new JSONObject();

        try {
            dados.put("nome", nome);
            dados.put("telefone", telefone);
            dados.put("matricula", matricula);
            dados.put("tipoViatura", tipoViatura);
            dados.put("estado", "Em análise");
            dados.put("data", System.currentTimeMillis());

            // Associar perfil à conta autenticada
            dados.put("auth_user_id", obterIdConta(context));

        } catch (Exception ignored) {}

        context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(CHAVE, dados.toString())
                .apply();
    }

    // OBTER PERFIL
    public static JSONObject obter(Context context) {

        String texto = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(CHAVE, "");

        if (texto.isEmpty()) {
            return null;
        }

        try {
            return new JSONObject(texto);
        } catch (Exception e) {
            return null;
        }
    }

    // VERIFICAR SE EXISTE PERFIL
    public static boolean existe(Context context) {
        return obter(context) != null;
    }

    // VERIFICAR SE O PERFIL PERTENCE À CONTA ATUAL
    public static boolean pertenceConta(Context context) {

        JSONObject dados = obter(context);

        if (dados == null) {
            return false;
        }

        String idGuardado = dados.optString("auth_user_id", "");
        String idAtual = obterIdConta(context);

        return !idGuardado.isEmpty()
                && !idAtual.isEmpty()
                && idGuardado.equals(idAtual);
    }

    // ATUALIZAR DADOS SEM PERDER O ESTADO
    public static void atualizarDados(
            Context context,
            String nome,
            String telefone,
            String matricula,
            String tipoViatura) {

        JSONObject dados = obter(context);

        if (dados == null) {
            guardar(context, nome, telefone, matricula, tipoViatura);
            return;
        }

        try {
            dados.put("nome", nome);
            dados.put("telefone", telefone);
            dados.put("matricula", matricula);
            dados.put("tipoViatura", tipoViatura);

            if (dados.optString("auth_user_id", "").isEmpty()) {
                dados.put("auth_user_id", obterIdConta(context));
            }

            guardarObjeto(context, dados);

        } catch (Exception ignored) {}
    }

    // ATUALIZAR ESTADO DO MOTORISTA
    public static void atualizarEstado(
            Context context,
            String novoEstado) {

        JSONObject dados = obter(context);

        if (dados == null) {
            return;
        }

        try {
            dados.put("estado", novoEstado);
            guardarObjeto(context, dados);

        } catch (Exception ignored) {}
    }

    // GUARDAR OBJETO ATUALIZADO
    private static void guardarObjeto(
            Context context,
            JSONObject dados) {

        context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(CHAVE, dados.toString())
                .apply();
    }

    // OBTER DATA FORMATADA
    public static String obterDataFormatada(Context context) {

        JSONObject dados = obter(context);

        if (dados == null) {
            return "";
        }

        long data = dados.optLong("data", 0);

        if (data <= 0) {
            return "";
        }

        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy 'às' HH:mm",
                new Locale("pt", "AO")
        );

        return formato.format(new Date(data));
    }
}
