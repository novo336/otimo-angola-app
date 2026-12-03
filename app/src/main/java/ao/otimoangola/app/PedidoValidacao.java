
package ao.otimoangola.app;

public final class PedidoValidacao {

    private PedidoValidacao() {
    }

    public static String validar(
            String servico,
            String telefone,
            String origem,
            String destino,
            double distancia,
            double total
    ) {

        if (vazio(servico)) {
            return "Seleciona o tipo de serviço.";
        }

        if (vazio(telefone)) {
            return "Introduz o telefone do cliente.";
        }

        if (vazio(origem)) {
            return "Introduz o local de partida.";
        }

        if (vazio(destino)) {
            return "Introduz o destino.";
        }

        if (origem.trim().equalsIgnoreCase(destino.trim())) {
            return "A origem e o destino não podem ser iguais.";
        }

        if (distancia <= 0 || Double.isNaN(distancia)
                || Double.isInfinite(distancia)) {
            return "A distância indicada não é válida.";
        }

        if (total < 35000 || Double.isNaN(total)
                || Double.isInfinite(total)) {
            return "O valor do pedido não é válido.";
        }

        return "";
    }

    private static boolean vazio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
