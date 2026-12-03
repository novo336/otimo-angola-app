
package ao.otimoangola.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.json.JSONObject;

public class AuthActivity extends Activity {

    private EditText nomeCompleto;
    private EditText email;
    private EditText senha;

    private TextView tituloNome;
    private TextView mensagem;

    private ProgressBar progresso;

    private Button btnEntrar;
    private Button btnRegistar;

    private boolean verificandoLink = false;
    private boolean carregando = false;
    private boolean modoRegisto = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_auth);

        ligarComponentes();

        tratarLink(getIntent());
    }

    private void ligarComponentes() {

        nomeCompleto = findViewById(R.id.editNomeCompleto);
        tituloNome = findViewById(R.id.txtTituloNome);

        email = findViewById(R.id.editEmail);
        senha = findViewById(R.id.editSenha);

        mensagem = findViewById(R.id.txtMensagemAuth);
        progresso = findViewById(R.id.progressAuth);

        btnEntrar = findViewById(R.id.btnEntrar);
        btnRegistar = findViewById(R.id.btnRegistar);

        btnEntrar.setOnClickListener(v -> {

            if (modoRegisto) {
                voltarAoLogin();
            } else {
                iniciarSessao();
            }
        });

        btnRegistar.setOnClickListener(v -> {

            if (modoRegisto) {
                criarConta();
            } else {
                mostrarFormularioRegisto();
            }
        });
    }

    // MOSTRAR FORMULÁRIO DE REGISTO
    private void mostrarFormularioRegisto() {

        modoRegisto = true;

        tituloNome.setVisibility(View.VISIBLE);
        nomeCompleto.setVisibility(View.VISIBLE);

        btnEntrar.setText("VOLTAR AO LOGIN");
        btnRegistar.setText("CONFIRMAR REGISTO");

        mensagem.setText(
                "Preencha o seu nome completo para criar a conta."
        );

        nomeCompleto.requestFocus();
    }

    // VOLTAR AO LOGIN
    private void voltarAoLogin() {

        modoRegisto = false;

        tituloNome.setVisibility(View.GONE);
        nomeCompleto.setVisibility(View.GONE);

        nomeCompleto.setText("");

        btnEntrar.setText("INICIAR SESSÃO");
        btnRegistar.setText("CRIAR NOVA CONTA");

        mensagem.setText("");
    }

    // MOSTRAR ESTADO DE CARREGAMENTO
    private void mostrarCarregamento(
            boolean ativo,
            String texto) {

        carregando = ativo;

        progresso.setVisibility(
                ativo ? View.VISIBLE : View.GONE
        );

        btnEntrar.setEnabled(!ativo);
        btnRegistar.setEnabled(!ativo);

        btnEntrar.setAlpha(ativo ? 0.5f : 1f);
        btnRegistar.setAlpha(ativo ? 0.5f : 1f);

        mensagem.setText(texto);
    }

    // TRATAR LINK DE CONFIRMAÇÃO DO EMAIL
    private void tratarLink(Intent intent) {

        if (intent == null || intent.getData() == null) {
            return;
        }

        Uri uri = intent.getData();

        if (!"ao.otimoangola".equals(uri.getScheme())
                || !"login-callback".equals(uri.getHost())) {
            return;
        }

        String fragmento = uri.getFragment();

        if (fragmento == null || fragmento.isEmpty()) {
            mensagem.setText(
                    "Link recebido, mas sem tokens de sessão."
            );
            return;
        }

        Uri dados = Uri.parse(
                "https://callback.otimo/?" + fragmento
        );

        String accessToken =
                dados.getQueryParameter("access_token");

        String refreshToken =
                dados.getQueryParameter("refresh_token");

        if (accessToken == null || accessToken.isEmpty()) {
            mensagem.setText(
                    "O link não contém token de acesso."
            );
            return;
        }

        if (verificandoLink) {
            return;
        }

        verificandoLink = true;

        mostrarCarregamento(
                true,
                "A validar confirmação do email..."
        );

        SupabaseAuth.validarSessao(
                this,
                accessToken,
                refreshToken == null ? "" : refreshToken,
                (sucesso, resposta) -> {

                    verificandoLink = false;

                    if (sucesso) {

                        mostrarCarregamento(
                                false,
                                "Email confirmado com sucesso!"
                        );

                        abrirAplicativo();

                    } else {

                        mostrarCarregamento(
                                false,
                                resposta.optString(
                                        "message",
                                        "Não foi possível validar a sessão."
                                )
                        );
                    }
                }
        );
    }

    // ABRIR A APLICAÇÃO
    private void abrirAplicativo() {

        Intent intent = new Intent(
                this,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }

    // INICIAR SESSÃO
    private void iniciarSessao() {

        if (carregando) {
            return;
        }

        String e = email.getText()
                .toString()
                .trim();

        String p = senha.getText()
                .toString();

        if (e.isEmpty()) {
            email.setError("Introduza o seu email");
            email.requestFocus();
            return;
        }

        if (p.isEmpty()) {
            senha.setError("Introduza a palavra-passe");
            senha.requestFocus();
            return;
        }

        mostrarCarregamento(
                true,
                "A verificar os seus dados..."
        );

        SupabaseAuth.entrar(
                this,
                e,
                p,
                (sucesso, resposta) -> {

                    if (sucesso) {

                        mostrarCarregamento(
                                false,
                                "Sessão iniciada com sucesso!"
                        );

                        abrirAplicativo();

                    } else {

                        mostrarCarregamento(
                                false,
                                resposta.optString(
                                        "message",
                                        "Não foi possível iniciar sessão."
                                )
                        );
                    }
                }
        );
    }

    // CRIAR CONTA COM NOME COMPLETO
    private void criarConta() {

        if (carregando) {
            return;
        }

        String nome = nomeCompleto.getText()
                .toString()
                .trim();

        String e = email.getText()
                .toString()
                .trim();

        String p = senha.getText()
                .toString();

        if (nome.isEmpty()) {
            nomeCompleto.setError(
                    "Introduza o seu nome completo"
            );
            nomeCompleto.requestFocus();
            return;
        }

        if (nome.split("\\s+").length < 2) {
            nomeCompleto.setError(
                    "Introduza pelo menos nome e apelido"
            );
            nomeCompleto.requestFocus();
            return;
        }

        if (e.isEmpty()) {
            email.setError("Introduza o seu email");
            email.requestFocus();
            return;
        }

        if (!e.contains("@") || !e.contains(".")) {
            email.setError("Introduza um email válido");
            email.requestFocus();
            return;
        }

        if (p.length() < 8) {
            senha.setError(
                    "A palavra-passe deve ter pelo menos 8 caracteres"
            );
            senha.requestFocus();
            return;
        }

        mostrarCarregamento(
                true,
                "A criar a sua conta..."
        );

        SupabaseAuth.registar(
                this,
                nome,
                e,
                p,
                (sucesso, resposta) -> {

                    if (sucesso) {

                        if (resposta.has("access_token")) {

                            mostrarCarregamento(
                                    false,
                                    "Conta criada com sucesso!"
                            );

                            abrirAplicativo();

                        } else {

                            mostrarCarregamento(
                                    false,
                                    "Conta criada! Confirme o seu email antes de iniciar sessão."
                            );
                        }

                    } else {

                        mostrarCarregamento(
                                false,
                                resposta.optString(
                                        "message",
                                        "Erro ao criar conta."
                                )
                        );
                    }
                }
        );
    }
}
