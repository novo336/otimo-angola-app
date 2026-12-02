
package ao.otimoangola.app;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class SupabaseAuth {

    private static final ExecutorService EXECUTOR =
            Executors.newSingleThreadExecutor();

    private static final Handler MAIN =
            new Handler(Looper.getMainLooper());

    private SupabaseAuth() {}

    public interface Callback {
        void onResult(boolean sucesso, JSONObject resposta);
    }

    private static String authUrl() {
        return SupabaseConfig.SUPABASE_URL
                .replace("/rest/v1/", "/auth/v1/");
    }

    // REGISTAR NOVA CONTA
    public static void registar(
            Context context,
            String email,
            String password,
            Callback callback) {

        JSONObject dados = new JSONObject();

        try {
            dados.put("email", email.trim());
            dados.put("password", password);
        } catch (Exception e) {
            entregar(callback, false, erro(e.getMessage()));
            return;
        }

        executar(
                context,
                "signup?redirect_to=ao.otimoangola%3A%2F%2Flogin-callback",
                dados,
                callback
        );
    }

    // INICIAR SESSÃO
    public static void entrar(
            Context context,
            String email,
            String password,
            Callback callback) {

        JSONObject dados = new JSONObject();

        try {
            dados.put("email", email.trim());
            dados.put("password", password);
        } catch (Exception e) {
            entregar(callback, false, erro(e.getMessage()));
            return;
        }

        executar(
                context,
                "token?grant_type=password",
                dados,
                callback
        );
    }

    // VALIDAR SESSÃO RECEBIDA DO LINK DE CONFIRMAÇÃO
    public static void validarSessao(
            Context context,
            String accessToken,
            String refreshToken,
            Callback callback) {

        Context appContext = context.getApplicationContext();

        EXECUTOR.execute(() -> {

            HttpURLConnection conexao = null;

            try {
                URL url = new URL(authUrl() + "user");
                conexao = (HttpURLConnection) url.openConnection();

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

                InputStream fluxo = codigo >= 200 && codigo < 300
                        ? conexao.getInputStream()
                        : conexao.getErrorStream();

                JSONObject resposta = lerResposta(fluxo);

                boolean sucesso = codigo >= 200 && codigo < 300;

                if (sucesso) {
                    appContext.getSharedPreferences(
                            "OTIMO_AUTH",
                            Context.MODE_PRIVATE
                    ).edit()
                            .putString("access_token", accessToken)
                            .putString("refresh_token", refreshToken)
                            .putString("user_id", resposta.optString("id"))
                            .putString("email", resposta.optString("email"))
                            .apply();
                }

                entregar(callback, sucesso, resposta);

            } catch (Exception e) {
                entregar(callback, false, erro(e.getMessage()));

            } finally {
                if (conexao != null) {
                    conexao.disconnect();
                }
            }
        });
    }

    // CONSULTAR DADOS DO UTILIZADOR AUTENTICADO
    public static void obterPerfil(
            Context context,
            Callback callback) {

        Context appContext = context.getApplicationContext();

        EXECUTOR.execute(() -> {

            HttpURLConnection conexao = null;

            try {
                String token = appContext.getSharedPreferences(
                        "OTIMO_AUTH",
                        Context.MODE_PRIVATE
                ).getString("access_token", "");

                if (token.isEmpty()) {
                    entregar(
                            callback,
                            false,
                            erro("Não existe uma sessão ativa.")
                    );
                    return;
                }

                URL url = new URL(authUrl() + "user");

                conexao = (HttpURLConnection) url.openConnection();

                conexao.setRequestMethod("GET");
                conexao.setConnectTimeout(15000);
                conexao.setReadTimeout(15000);

                conexao.setRequestProperty(
                        "apikey",
                        SupabaseConfig.SUPABASE_KEY
                );

                conexao.setRequestProperty(
                        "Authorization",
                        "Bearer " + token
                );

                conexao.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                int codigo = conexao.getResponseCode();

                InputStream fluxo = codigo >= 200 && codigo < 300
                        ? conexao.getInputStream()
                        : conexao.getErrorStream();

                JSONObject resposta = lerResposta(fluxo);

                boolean sucesso = codigo >= 200 && codigo < 300;

                if (sucesso) {
                    appContext.getSharedPreferences(
                            "OTIMO_AUTH",
                            Context.MODE_PRIVATE
                    ).edit()
                            .putString("user_id", resposta.optString("id"))
                            .putString("email", resposta.optString("email"))
                            .apply();
                }

                entregar(callback, sucesso, resposta);

            } catch (Exception e) {
                entregar(callback, false, erro(e.getMessage()));

            } finally {
                if (conexao != null) {
                    conexao.disconnect();
                }
            }
        });
    }

    // TERMINAR SESSÃO
    public static void terminarSessao(
            Context context,
            Callback callback) {

        Context appContext = context.getApplicationContext();

        EXECUTOR.execute(() -> {

            HttpURLConnection conexao = null;

            boolean servidorConfirmou = false;

            try {
                String token = appContext.getSharedPreferences(
                        "OTIMO_AUTH",
                        Context.MODE_PRIVATE
                ).getString("access_token", "");

                if (!token.isEmpty()) {

                    URL url = new URL(authUrl() + "logout");

                    conexao = (HttpURLConnection) url.openConnection();

                    conexao.setRequestMethod("POST");
                    conexao.setConnectTimeout(15000);
                    conexao.setReadTimeout(15000);

                    conexao.setRequestProperty(
                            "apikey",
                            SupabaseConfig.SUPABASE_KEY
                    );

                    conexao.setRequestProperty(
                            "Authorization",
                            "Bearer " + token
                    );

                    conexao.setRequestProperty(
                            "Accept",
                            "application/json"
                    );

                    int codigo = conexao.getResponseCode();

                    servidorConfirmou =
                            codigo >= 200 && codigo < 300;
                }

            } catch (Exception ignored) {

                // A sessão local será encerrada mesmo sem internet.

            } finally {

                if (conexao != null) {
                    conexao.disconnect();
                }

                appContext.getSharedPreferences(
                        "OTIMO_AUTH",
                        Context.MODE_PRIVATE
                ).edit()
                        .clear()
                        .apply();
            }

            JSONObject resposta = new JSONObject();

            try {
                resposta.put(
                        "message",
                        servidorConfirmou
                                ? "Sessão terminada com sucesso."
                                : "Sessão local terminada."
                );
            } catch (Exception ignored) {}

            entregar(callback, true, resposta);
        });
    }

    // EXECUTAR PEDIDOS AO SUPABASE
    private static void executar(
            Context context,
            String endpoint,
            JSONObject dados,
            Callback callback) {

        Context appContext = context.getApplicationContext();

        EXECUTOR.execute(() -> {

            HttpURLConnection conexao = null;

            try {
                URL url = new URL(authUrl() + endpoint);
                conexao = (HttpURLConnection) url.openConnection();

                conexao.setRequestMethod("POST");
                conexao.setConnectTimeout(15000);
                conexao.setReadTimeout(15000);
                conexao.setDoOutput(true);

                conexao.setRequestProperty(
                        "apikey",
                        SupabaseConfig.SUPABASE_KEY
                );

                conexao.setRequestProperty(
                        "Content-Type",
                        "application/json"
                );

                conexao.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                byte[] corpo = dados.toString()
                        .getBytes(StandardCharsets.UTF_8);

                try (OutputStream saida = conexao.getOutputStream()) {
                    saida.write(corpo);
                }

                int codigo = conexao.getResponseCode();

                InputStream fluxo = codigo >= 200 && codigo < 300
                        ? conexao.getInputStream()
                        : conexao.getErrorStream();

                JSONObject resposta = lerResposta(fluxo);

                boolean sucesso = codigo >= 200 && codigo < 300;

                if (sucesso && resposta.has("access_token")) {

                    JSONObject usuario = resposta.optJSONObject("user");

                    String userId = usuario != null
                            ? usuario.optString("id")
                            : "";

                    String email = usuario != null
                            ? usuario.optString("email")
                            : "";

                    appContext.getSharedPreferences(
                            "OTIMO_AUTH",
                            Context.MODE_PRIVATE
                    ).edit()
                            .putString(
                                    "access_token",
                                    resposta.optString("access_token")
                            )
                            .putString(
                                    "refresh_token",
                                    resposta.optString("refresh_token")
                            )
                            .putString("user_id", userId)
                            .putString("email", email)
                            .apply();
                }

                entregar(callback, sucesso, resposta);

            } catch (Exception e) {
                entregar(callback, false, erro(e.getMessage()));

            } finally {
                if (conexao != null) {
                    conexao.disconnect();
                }
            }
        });
    }

    // LER RESPOSTA DO SERVIDOR
    private static JSONObject lerResposta(InputStream fluxo)
            throws Exception {

        StringBuilder texto = new StringBuilder();

        if (fluxo != null) {
            try (BufferedReader leitor =
                         new BufferedReader(
                                 new InputStreamReader(
                                         fluxo,
                                         StandardCharsets.UTF_8))) {

                String linha;

                while ((linha = leitor.readLine()) != null) {
                    texto.append(linha);
                }
            }
        }

        return texto.length() > 0
                ? new JSONObject(texto.toString())
                : new JSONObject();
    }

    // CRIAR MENSAGEM DE ERRO
    private static JSONObject erro(String mensagem) {

        JSONObject objeto = new JSONObject();

        try {
            objeto.put(
                    "message",
                    mensagem == null
                            ? "Erro desconhecido"
                            : mensagem
            );
        } catch (Exception ignored) {}

        return objeto;
    }

    // DEVOLVER RESULTADO À INTERFACE
    private static void entregar(
            Callback callback,
            boolean sucesso,
            JSONObject resposta) {

        if (callback != null) {
            MAIN.post(() -> callback.onResult(sucesso, resposta));
        }
    }
}
