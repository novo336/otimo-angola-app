
package ao.otimoangola.app;

public final class MotoristaValidacao {

    private MotoristaValidacao() {
    }

    public static String validar(
            String nome,
            String telefone,
            String matricula,
            String tipoViatura
    ) {

        if (nome == null || nome.trim().length() < 3) {
            return "Introduz o nome completo.";
        }

        if (telefone == null ||
                telefone.trim().replaceAll("[^0-9]", "").length() < 9) {
            return "Introduz um telefone válido.";
        }

        if (matricula == null ||
                matricula.trim().length() < 4) {
            return "Introduz uma matrícula válida.";
        }

        if (tipoViatura == null ||
                tipoViatura.trim().isEmpty()) {
            return "Introduz o tipo de viatura.";
        }

        return "";
    }

    public static boolean valido(
            String nome,
            String telefone,
            String matricula,
            String tipoViatura
    ) {

        return validar(
                nome,
                telefone,
                matricula,
                tipoViatura
        ).isEmpty();
    }
}
