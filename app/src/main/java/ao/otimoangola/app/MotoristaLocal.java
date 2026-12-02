
package ao.otimoangola.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

public final class MotoristaLocal {

    private static final String PREFS = "OTIMO_MOTORISTA";
    private static final String CHAVE = "dados_motorista";

    private MotoristaLocal() {
    }

    // GUARDAR DADOS BÁSICOS DO MOTORISTA
    public static boolean guardar(
            Context context,
            String nome,
            String telefone,
            String matricula,
            String tipoViatura
    ) {
        try {
            JSONObject dados = new JSONObject();

            dados.put("nome", nome);
            dados.put("telefone", telefone);
            dados.put("matricula", matricula);
            dados.put("tipoViatura", tipoViatura);
            dados.put("estado", "Em análise");
            dados.put("data", System.currentTimeMillis());

            context.getSharedPreferences(
                    PREFS,
                    Context.MODE_PRIVATE
            ).edit()
                    .putString(CHAVE, dados.toString())
                    .apply();

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // CONSULTAR DADOS DO MOTORISTA
    public static JSONObject obter(Context context) {

        SharedPreferences prefs = context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
        );

        String dados = prefs.getString(CHAVE, "");

        if (dados.isEmpty()) {
            return null;
        }

        try {
            return new JSONObject(dados);

        } catch (Exception e) {
            return null;
        }
    }

    // VERIFICAR SE EXISTE CADASTRO
    public static boolean existe(Context context) {
        return obter(context) != null;
    }

    // ATUALIZAR ESTADO DA CANDIDATURA
    public static boolean atualizarEstado(
            Context context,
            String novoEstado
    ) {
        JSONObject dados = obter(context);

        if (dados == null) {
            return false;
        }

        try {
            dados.put("estado", novoEstado);

            context.getSharedPreferences(
                    PREFS,
                    Context.MODE_PRIVATE
            ).edit()
                    .putString(CHAVE, dados.toString())
                    .apply();

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
