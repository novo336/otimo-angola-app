
package ao.otimoangola.app;

import org.json.JSONObject;

public final class MotoristaEstado {

    private MotoristaEstado() {
    }

    public static String obterEstado(JSONObject dados) {

        if (dados == null) {
            return "Sem cadastro";
        }

        return dados.optString("estado", "Em análise");
    }

    public static String obterDescricao(JSONObject dados) {

        String estado = obterEstado(dados);

        switch (estado.toLowerCase()) {

            case "aprovado":
                return "A tua candidatura foi aprovada. " +
                        "Podes avançar para as próximas etapas.";

            case "rejeitado":
                return "A tua candidatura não foi aprovada. " +
                        "Contacta o suporte para obter informações.";

            case "em análise":
                return "A tua candidatura está a aguardar verificação.";

            default:
                return "Ainda não existe uma candidatura registada.";
        }
    }

    public static boolean estadoValido(String estado) {

        if (estado == null) {
            return false;
        }

        return estado.equalsIgnoreCase("Em análise")
                || estado.equalsIgnoreCase("Aprovado")
                || estado.equalsIgnoreCase("Rejeitado");
    }
}
