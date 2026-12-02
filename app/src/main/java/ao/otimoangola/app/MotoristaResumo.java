
package ao.otimoangola.app;

import android.content.Context;

import org.json.JSONObject;

public final class MotoristaResumo {

    private MotoristaResumo() {
    }

    public static String gerar(
            Context context,
            JSONObject dados
    ) {

        if (dados == null) {
            return "Nenhum cadastro encontrado.";
        }

        String nome = dados.optString("nome", "Não informado");
        String telefone = dados.optString("telefone", "Não informado");
        String matricula = dados.optString("matricula", "Não informada");
        String viatura = dados.optString("tipoViatura", "Não informada");
        String estado = MotoristaEstado.obterEstado(dados);
        String data = MotoristaLocal.obterDataFormatada(context);

        return "DADOS DO MOTORISTA\n\n" +
                "Nome: " + nome +
                "\nTelefone: " + telefone +
                "\nMatrícula: " + matricula +
                "\nTipo de viatura: " + viatura +
                "\n\nESTADO DA CANDIDATURA\n" +
                estado +
                "\n\n" + MotoristaEstado.obterDescricao(dados) +
                "\n\nData do cadastro: " + data;
    }
}
