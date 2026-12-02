
package ao.otimoangola.app;

public final class MotoristaKycValidacao {

    private MotoristaKycValidacao() {
    }

    public static String validarBI(String numeroBI) {

        if (numeroBI == null || numeroBI.trim().isEmpty()) {
            return "Introduz o número do BI.";
        }

        String bi = numeroBI.trim();

        if (bi.length() < 8 || bi.length() > 20) {
            return "Verifica o número do BI.";
        }

        return "";
    }

    public static boolean biValido(String numeroBI) {
        return validarBI(numeroBI).isEmpty();
    }

    public static String mensagemEstado() {
        return "Os dados do BI são utilizados apenas " +
                "para a validação do formulário. " +
                "A verificação documental ainda não está ligada " +
                "a um servidor.";
    }
}
