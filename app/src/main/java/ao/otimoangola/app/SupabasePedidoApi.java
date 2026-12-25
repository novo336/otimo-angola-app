package ao.otimoangola.app;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class SupabasePedidoApi {

    private static final ExecutorService EXECUTOR =
            Executors.newSingleThreadExecutor();

    private static final Handler MAIN =
            new Handler(Looper.getMainLooper());

    private SupabasePedidoApi() {
    }

    public interface Callback {
        void onResult(
                boolean confirmado,
                String pedidoSupabaseId,
                String erro
        );
    }

    public static void criarPedido(
            Context context,
            JSONObject pedido,
            Callback callback
    ) {
        Context appContext = context.getApplicationContext();
        if (pedido == null) {
            entregar(callback, false, null, "Dados do pedido inválidos.");
            return;
        }

        JSONObject dadosPedido;
        try {
            dadosPedido = new JSONObject(pedido.toString());
        } catch (JSONException e) {
            entregar(callback, false, null, "Dados do pedido inválidos.");
            return;
        }

        EXECUTOR.execute(() -> {
            HttpURLConnection conexao = null;

            try {
                String userId = appContext.getSharedPreferences(
                        "OTIMO_AUTH",
                        Context.MODE_PRIVATE
                ).getString("user_id", "");
                String accessToken = appContext.getSharedPreferences(
                        "OTIMO_AUTH",
                        Context.MODE_PRIVATE
                ).getString("access_token", "");

                if (userId.trim().isEmpty() || accessToken.trim().isEmpty()) {
                    entregar(
                            callback,
                            false,
                            null,
                            "Não existe uma sessão Supabase ativa."
                    );
                    return;
                }

                String clienteId = obterClienteId(userId, accessToken);

                dadosPedido.put("cliente_id", clienteId);

                URL url = new URL(SupabaseConfig.SUPABASE_URL + "pedidos");
                conexao = (HttpURLConnection) url.openConnection();
                conexao.setInstanceFollowRedirects(false);
                conexao.setRequestMethod("POST");
                conexao.setConnectTimeout(15000);
                conexao.setReadTimeout(15000);
                conexao.setDoOutput(true);
                conexao.setRequestProperty(
                        "apikey",
                        SupabaseConfig.SUPABASE_KEY
                );
                conexao.setRequestProperty(
                        "Authorization",
                        "Bearer " + accessToken
                );
                conexao.setRequestProperty(
                        "Content-Type",
                        "application/json"
                );
                conexao.setRequestProperty(
                        "Accept",
                        "application/json"
                );
                conexao.setRequestProperty(
                        "Prefer",
                        "return=representation"
                );

                byte[] corpo = dadosPedido.toString()
                        .getBytes(StandardCharsets.UTF_8);
                try (OutputStream saida = conexao.getOutputStream()) {
                    saida.write(corpo);
                }

                int codigo = conexao.getResponseCode();
                String respostaTexto = lerResposta(conexao, codigo);

                if (codigo < 200 || codigo >= 300) {
                    entregar(
                            callback,
                            false,
                            null,
                            "O Supabase não confirmou a criação do pedido."
                    );
                    return;
                }

                JSONArray resposta = new JSONArray(respostaTexto);
                if (resposta.length() != 1) {
                    entregar(
                            callback,
                            false,
                            null,
                            "A resposta do Supabase não confirmou o pedido."
                    );
                    return;
                }

                String id = resposta.optJSONObject(0) == null
                        ? ""
                        : resposta.optJSONObject(0).optString("id", "");

                if (!uuidValido(id)) {
                    entregar(
                            callback,
                            false,
                            null,
                            "A resposta do Supabase não contém um UUID válido."
                    );
                    return;
                }

                entregar(callback, true, id, null);
            } catch (IOException | JSONException | RuntimeException e) {
                entregar(
                        callback,
                        false,
                        null,
                        "Falha de rede ou resposta incerta do Supabase."
                );
            } finally {
                if (conexao != null) {
                    conexao.disconnect();
                }
            }
        });
    }

    private static String obterClienteId(
            String userId,
            String accessToken
    ) throws IOException, JSONException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IOException("Sessão sem identidade autenticada.");
        }

        String userIdCodificado = URLEncoder.encode(userId, "UTF-8");
        URL url = new URL(
                SupabaseConfig.SUPABASE_URL
                        + "clientes?auth_user_id=eq."
                        + userIdCodificado
                        + "&select=id"
        );

        HttpURLConnection conexao =
                (HttpURLConnection) url.openConnection();

        try {
            conexao.setRequestMethod("GET");
            conexao.setConnectTimeout(15000);
            conexao.setReadTimeout(15000);
            conexao.setRequestProperty(
                    "apikey",
                    SupabaseConfig.SUPABASE_KEY
            );
            conexao.setRequestProperty(
                    "Authorization",
                    "Bearer " + accessToken
            );
            conexao.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            int codigo = conexao.getResponseCode();
            if (codigo < 200 || codigo >= 300) {
                throw new IOException(
                        "Não foi possível consultar o cliente autenticado."
                );
            }

            JSONArray clientes = new JSONArray(lerResposta(conexao, codigo));
            if (clientes.length() != 1) {
                throw new IOException(
                        "Não foi encontrado um único cliente autenticado."
                );
            }

            String clienteId = clientes.optJSONObject(0) == null
                    ? ""
                    : clientes.optJSONObject(0).optString("id", "");
            if (!uuidValido(clienteId)) {
                throw new IOException(
                        "O cliente autenticado não tem um UUID válido."
                );
            }

            return clienteId;
        } finally {
            conexao.disconnect();
        }
    }

    private static boolean uuidValido(String valor) {
        if (valor == null) {
            return false;
        }

        try {
            return UUID.fromString(valor).toString().equalsIgnoreCase(valor);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static String lerResposta(
            HttpURLConnection conexao,
            int codigo
    ) throws IOException {
        InputStream fluxo = codigo >= 200 && codigo < 300
                ? conexao.getInputStream()
                : conexao.getErrorStream();

        if (fluxo == null) {
            return "";
        }

        StringBuilder resposta = new StringBuilder();
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(fluxo, StandardCharsets.UTF_8)
        )) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                resposta.append(linha);
            }
        }

        return resposta.toString();
    }

    private static void entregar(
            Callback callback,
            boolean confirmado,
            String pedidoSupabaseId,
            String erro
    ) {
        if (callback != null) {
            MAIN.post(() ->
                    callback.onResult(
                            confirmado,
                            pedidoSupabaseId,
                            erro
                    )
            );
        }
    }
}
