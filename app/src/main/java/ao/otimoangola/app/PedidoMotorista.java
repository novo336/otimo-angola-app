package ao.otimoangola.app;

import android.content.Context;

import org.json.JSONObject;

public final class PedidoMotorista {

    private PedidoMotorista() {
    }

    // ACEITAR VIAGEM COM OS DADOS DO MOTORISTA
    public static String aceitar(
            Context context,
            String pedidoId
    ) {

        JSONObject motorista = MotoristaLocal.obter(context);

        if (motorista == null) {
            return "Faz primeiro o cadastro de motorista.";
        }

        String nome = motorista.optString("nome", "").trim();
        String telefone = motorista.optString("telefone", "").trim();
        String matricula = motorista.optString("matricula", "").trim();
        String viatura = motorista.optString("tipoViatura", "").trim();

        if (nome.isEmpty() || telefone.isEmpty()
                || matricula.isEmpty() || viatura.isEmpty()) {
            return "Completa os dados do teu perfil de motorista.";
        }

        String estado = motorista.optString("estado", "Em análise");

        if (!"Aprovado".equalsIgnoreCase(estado)) {
            return "A tua candidatura ainda está em análise. " +
                    "A aceitação de viagens ficará disponível após aprovação.";
        }

        boolean aceite = PedidoRepositorio.aceitar(
                context,
                pedidoId,
                nome,
                telefone,
                matricula,
                viatura
        );

        if (aceite) {
            return "Viagem aceite com sucesso!";
        }

        return "Esta viagem já não está disponível.";
    }

    // CONSULTAR DADOS DO MOTORISTA ASSOCIADO AO PEDIDO
    public static String dadosDoMotorista(JSONObject pedido) {

        if (pedido == null) {
            return "Dados da viagem indisponíveis.";
        }

        String nome = pedido.optString("motoristaNome", "");
        String telefone = pedido.optString("motoristaTelefone", "");

        if (nome.isEmpty() || telefone.isEmpty()) {
            return "Ainda não existe motorista associado.";
        }

        return "Motorista: " + nome
                + "\nTelefone: " + telefone
                + "\nMatrícula: " + pedido.optString("motoristaMatricula")
                + "\nViatura: " + pedido.optString("motoristaViatura");
    }
}