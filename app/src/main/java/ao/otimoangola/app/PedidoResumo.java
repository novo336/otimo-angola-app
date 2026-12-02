
package ao.otimoangola.app;

import org.json.JSONObject;

public final class PedidoResumo {

    private PedidoResumo() {
    }

    // RESUMO COMPLETO DA VIAGEM
    public static String gerar(JSONObject pedido) {

        if (pedido == null) {
            return "Não foi possível carregar os dados da viagem.";
        }

        int total = pedido.optInt("total", 0);
        int comissao = total * 10 / 100;
        int motorista = total - comissao;

        return "RESUMO DA VIAGEM\n\n" +

                "Referência: " + pedido.optString("id") +

                "\nServiço: " + pedido.optString("servico") +

                "\nOrigem: " + pedido.optString("origem") +

                "\nDestino: " + pedido.optString("destino") +

                "\nDistância: " + pedido.optInt("distancia") + " km" +

                "\n\nVALORES\n\n" +

                "Valor total: " + total + " Kz" +

                "\nMotorista (90%): " + motorista + " Kz" +

                "\nÓTIMO (10%): " + comissao + " Kz" +

                "\n\nESTADO DA VIAGEM\n\n" +

                pedido.optString("estado", "Pendente") +

                "\n" + PedidoEstado.descricao(
                        pedido.optString("estado", "")
                ) +

                "\n\n" + PedidoMotorista.dadosDoMotorista(pedido);
    }

    // RESUMO CURTO PARA LISTAGENS
    public static String gerarTitulo(JSONObject pedido) {

        if (pedido == null) {
            return "Viagem indisponível";
        }

        return pedido.optString("servico") +
                "\n" + pedido.optString("origem") +
                " → " + pedido.optString("destino") +
                "\n" + pedido.optInt("total") + " Kz" +
                "\nEstado: " + pedido.optString("estado");
    }
}
