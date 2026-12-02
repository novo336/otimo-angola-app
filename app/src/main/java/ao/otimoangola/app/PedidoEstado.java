
package ao.otimoangola.app;

public final class PedidoEstado {

    public static final String PENDENTE = "Pendente";
    public static final String ACEITE = "Aceite";
    public static final String CONCLUIDO = "Concluído";
    public static final String CANCELADO = "Cancelado";

    private PedidoEstado() {
    }

    public static boolean estaPendente(String estado) {
        return PENDENTE.equalsIgnoreCase(estado);
    }

    public static boolean estaAceite(String estado) {
        return ACEITE.equalsIgnoreCase(estado);
    }

    public static boolean estaConcluido(String estado) {
        return CONCLUIDO.equalsIgnoreCase(estado);
    }

    public static boolean estaCancelado(String estado) {
        return CANCELADO.equalsIgnoreCase(estado);
    }

    public static String descricao(String estado) {

        if (estaPendente(estado)) {
            return "Aguardando um motorista aceitar a viagem.";
        }

        if (estaAceite(estado)) {
            return "Um motorista aceitou esta viagem.";
        }

        if (estaConcluido(estado)) {
            return "Esta viagem foi concluída.";
        }

        if (estaCancelado(estado)) {
            return "Este pedido foi cancelado.";
        }

        return "Estado não identificado.";
    }
}
