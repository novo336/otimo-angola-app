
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

    private MotoristaLocal() {
    }

    // GUARDAR NOVO CADASTRO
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

    // CONSULTAR CADASTRO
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

    // ATUALIZAR DADOS SEM PERDER O ESTADO
    public static boolean atualizarDados(
            Context context,
            String nome,
            String telefone,
            String matricula,
            String tipoViatura
    ) {
        JSONObject dados = obter(context);

        if (dados == null) {
            return false;
        }

        try {
            dados.put("nome", nome);
            dados.put("telefone", telefone);
            dados.put("matricula", matricula);
            dados.put("tipoViatura", tipoViatura);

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

    // MOSTRAR DATA DO CADASTRO
    public static String obterDataFormatada(Context context) {

        JSONObject dados = obter(context);

        if (dados == null) {
            return "Data indisponível";
        }

        try {
            long data = dados.optLong("data", 0);

            if (data <= 0) {
                return "Data indisponível";
            }

            SimpleDateFormat formato =
                    new SimpleDateFormat(
                            "dd/MM/yyyy 'às' HH:mm",
                            new Locale("pt", "AO")
                    );

            return formato.format(new Date(data));

        } catch (Exception e) {
            return "Data indisponível";
        }
    }
}
