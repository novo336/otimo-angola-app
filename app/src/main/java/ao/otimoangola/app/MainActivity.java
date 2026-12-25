
package ao.otimoangola.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.view.MotionEvent;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.text.Editable;
import android.text.TextWatcher;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Date;
import java.util.Locale;
import java.text.DateFormat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

public class MainActivity extends Activity {

    String servico = "Mudanças";
    String origem = "";
    String destino = "";
    String telefoneCliente = "";

    String nomeMotorista = "";
    String telefoneMotorista = "";
    String numeroBI = "";
    String matricula = "";
    String tipoViatura = "";

    int d = 0;
    int totalAtual = 0;
    Double destinoLatitude;
    Double destinoLongitude;
    boolean geocodificacaoEmAndamento;
    int tentativaGeocodificacaoDestino;
    String pedidoRastreadoId = "";
    boolean submissaoPedidoEmCurso;
    TextView estadoSincronizacaoView;
    FusedLocationProviderClient clienteLocalizacao;
    LocationCallback callbackLocalizacao;
    boolean telaRastreamentoAtiva;
    boolean activityIniciada;

    final int PRECO_MINIMO = 35000;
    final int ACRESCIMO_KM = 1050;

    int id(String n) {
        return getResources().getIdentifier(
                n, "id", getPackageName()
        );
    }

    void on(String n, Runnable r) {
        int i = id(n);

        if (i != 0) {
            View v = findViewById(i);

            if (v != null) {
                v.setOnTouchListener((view, event) -> {

                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start();
                    } else if (
                            event.getAction() == MotionEvent.ACTION_UP ||
                            event.getAction() == MotionEvent.ACTION_CANCEL
                    ) {
                        view.animate().scaleX(1f).scaleY(1f).setDuration(110).start();
                    }

                    return false;
                });

                v.setOnClickListener(x -> r.run());
            }
        }
    }

    void animarTela() {
        View tela = findViewById(android.R.id.content);
        AnimacaoUI.entrar(tela);
    }

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        clienteLocalizacao = LocationServices.getFusedLocationProviderClient(this);
        inicio();
    }

    @Override
    protected void onStart() {
        super.onStart();
        activityIniciada = true;

        if (telaRastreamentoAtiva && temPermissaoLocalizacao()) {
            iniciarAtualizacaoLocalizacao();
        }
    }

    @Override
    protected void onStop() {
        activityIniciada = false;
        if (geocodificacaoEmAndamento) {
            terminarGeocodificacaoSemCoordenadas();
        }
        pararAtualizacaoLocalizacao();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        pararAtualizacaoLocalizacao();
        super.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults
    ) {
        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode != 1001) {
            return;
        }

        if (temPermissaoLocalizacao()
                && telaRastreamentoAtiva
                && activityIniciada) {
            iniciarAtualizacaoLocalizacao();
        } else {
            mostrarErroLocalizacao(
                    "Autorize a localização nas definições para acompanhar este pedido."
            );
        }
    }

    void inicio() {
        encerrarRastreamento();
        setContentView(R.layout.activity_inicio);
        animarTela();

        TextView saudacao = findViewById(id("txtSaudacaoInicio"));

        if (saudacao != null) {
            saudacao.setText("Bem-vindo de volta");

            String nomeGuardado = getSharedPreferences(
                    "OTIMO_AUTH",
                    MODE_PRIVATE
            ).getString("nome_completo", "");

            if (nomeGuardado != null && !nomeGuardado.trim().isEmpty()) {
                saudacao.setText("Olá, " + nomeGuardado.trim());
            }

            SupabaseAuth.obterPerfil(this, (sucesso, resposta) -> {

                if (isFinishing() || isDestroyed()) return;

                if (sucesso && resposta != null) {

                    JSONObject metadados =
                            resposta.optJSONObject("user_metadata");

                    if (metadados != null) {

                        String nome = metadados
                                .optString("full_name", "")
                                .trim();

                        if (!nome.isEmpty()) {
                            saudacao.setText("Olá, " + nome);
                        }
                    }
                }
            });
        }

        on("cardMudancas", () -> {
            servico = "Mudanças";
            form();
        });

        on("cardMercadorias", () -> {
            servico = "Transporte de mercadorias";
            form();
        });

        on("cardExpressas", () -> {
            servico = "Entregas";
            form();
        });

        on("btnVerHorarios", () -> {
            servico = "Mudanças";
            form();
        });

        on("btnMotorista", this::menuMotorista);
        on("btnPerfil", this::perfil);
    }

    void perfil() {
        encerrarRastreamento();
        setContentView(R.layout.activity_perfil);
        animarTela();

        TextView nome = findViewById(id("txtNomePerfil"));
        TextView email = findViewById(id("txtEmailPerfil"));
        TextView telefone = findViewById(id("txtTelefonePerfil"));
        LinearLayout historico = findViewById(id("layoutHistoricoPedidos"));

        if (nome != null) nome.setText("Minha conta ÓTIMO");
        if (email != null) email.setText("A consultar email...");

        if (telefone != null) {
            telefone.setText(
                    telefoneCliente.isEmpty()
                            ? "Telefone não informado"
                            : "Telefone: " + telefoneCliente
            );
        }

        carregarHistorico(historico);

        on("btnVoltarPerfil", this::inicio);

        on("btnEditarPerfil", () -> {
            Toast.makeText(this,
                    "A edição de informações será a próxima funcionalidade.",
                    Toast.LENGTH_LONG).show();
        });

        on("btnTerminarSessao", this::sairDaConta);

        SupabaseAuth.obterPerfil(this, (sucesso, resposta) -> {
            if (isFinishing() || isDestroyed()) return;

            if (sucesso) {
                String emailReal = resposta.optString("email", "");

                if (email != null) {
                    email.setText(emailReal.isEmpty()
                            ? "Email não disponível" : emailReal);
                }

                if (nome != null && !emailReal.isEmpty()) {
                    nome.setText("Utilizador autenticado");
                }
            } else if (email != null) {
                email.setText("Não foi possível carregar o email");
            }
        });
    }

    void carregarHistorico(LinearLayout historico) {
        if (historico == null) return;

        historico.removeAllViews();

        JSONArray pedidos = PedidoRepositorio.listar(this);

        if (pedidos.length() == 0) {
            TextView vazio = new TextView(this);
            vazio.setText(
                    "Ainda não tens pedidos registados.\n\n" +
                    "Quando confirmares um pedido, ele aparecerá aqui."
            );
            vazio.setTextColor(getResources().getColor(R.color.gray_text));
            vazio.setTextSize(14);
            vazio.setPadding(8, 20, 8, 20);
            historico.addView(vazio);
            return;
        }

        for (int i = pedidos.length() - 1; i >= 0; i--) {
            JSONObject pedido = pedidos.optJSONObject(i);
            if (pedido == null) continue;

            final JSONObject selecionado = pedido;
            TextView cartao = new TextView(this);
            String estadoSincronizacao =
                    textoEstadoSincronizacao(pedido);

            String texto =
                    pedido.optString("servico") +
                    "\n" + pedido.optString("origem") +
                    " → " + pedido.optString("destino") +
                    "\n" + pedido.optInt("total") + " Kz" +
                    "\nEstado: " + pedido.optString("estado") +
                    (estadoSincronizacao.isEmpty()
                            ? ""
                            : "\n" + estadoSincronizacao) +
                    "\n\nTOCA PARA VER DETALHES";

            cartao.setText(texto);
            cartao.setTextColor(getResources().getColor(R.color.white));
            cartao.setTextSize(14);
            cartao.setPadding(18, 18, 18, 18);
            cartao.setBackgroundResource(R.drawable.card_background);

            LinearLayout.LayoutParams parametros =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            parametros.bottomMargin = 14;
            historico.addView(cartao, parametros);

            cartao.setOnClickListener(v -> mostrarDetalhes(selecionado));
        }
    }

    void mostrarDetalhes(JSONObject pedido) {
        String data = new SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
        ).format(new Date(pedido.optLong("data")));

        String detalhes =
                "Referência: " + pedido.optString("id") +
                "\n\nServiço: " + pedido.optString("servico") +
                "\nTelefone: " + pedido.optString("telefone") +
                "\nOrigem: " + pedido.optString("origem") +
                "\nDestino: " + pedido.optString("destino") +
                "\nDistância: " + pedido.optInt("distancia") + " km" +
                "\nValor: " + pedido.optInt("total") + " Kz" +
                "\nEstado: " + pedido.optString("estado") +
                "\nData: " + data +
                (textoEstadoSincronizacao(pedido).isEmpty()
                        ? ""
                        : "\n" + textoEstadoSincronizacao(pedido)) +
                (pedido.optString("supabase_id").isEmpty()
                        ? ""
                        : "\nUUID Supabase: "
                                + pedido.optString("supabase_id"));

        AlertDialog.Builder dialog = new AlertDialog.Builder(this);
        dialog.setTitle("Detalhes do pedido");
        dialog.setMessage(detalhes);
        dialog.setNegativeButton("Fechar", (d, w) -> d.dismiss());

        String estado = pedido.optString("estado", "");

        if ("Pendente".equalsIgnoreCase(estado)) {
            dialog.setPositiveButton(
                    "Cancelar pedido",
                    (d, w) -> confirmarCancelamento(pedido.optString("id"))
            );
        }

        dialog.show();
    }

    void confirmarCancelamento(String pedidoId) {
        new AlertDialog.Builder(this)
                .setTitle("Cancelar pedido?")
                .setMessage("Tens a certeza de que pretendes cancelar este pedido?")
                .setNegativeButton("Não", null)
                .setPositiveButton("Sim, cancelar", (dialog, which) -> {

                    boolean cancelado = PedidoRepositorio.cancelar(this, pedidoId);

                    if (cancelado) {
                        Toast.makeText(this, "Pedido cancelado.", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this,
                                "Não foi possível cancelar este pedido.",
                                Toast.LENGTH_LONG).show();
                    }

                    perfil();
                })
                .show();
    }

    void menuMotorista() {
        String[] opcoes = {
                "Consultar pedidos disponíveis",
                "Cadastro de motorista",
                "Meu perfil de motorista"
        };

        new AlertDialog.Builder(this)
                .setTitle("Área do motorista")
                .setItems(opcoes, (dialog, escolha) -> {
                    if (escolha == 0) painelMotorista();
                    else if (escolha == 1) motorista();
                    else perfilMotorista();
                })
                .setNegativeButton("Voltar", null)
                .show();
    }

    void perfilMotorista() {
        JSONObject dados = MotoristaLocal.obter(this);

        if (dados == null) {
            new AlertDialog.Builder(this)
                    .setTitle("Perfil do motorista")
                    .setMessage("Ainda não existe um cadastro de motorista neste dispositivo.")
                    .setPositiveButton("Cadastrar", (dialog, which) -> motorista())
                    .setNegativeButton("Voltar", null)
                    .show();
            return;
        }

        String detalhes =
                "Nome: " + dados.optString("nome") +
                "\nTelefone: " + dados.optString("telefone") +
                "\nMatrícula: " + dados.optString("matricula") +
                "\nViatura: " + dados.optString("tipoViatura") +
                "\n\nEstado da candidatura: " +
                dados.optString("estado", "Em análise");

        new AlertDialog.Builder(this)
                .setTitle("Meu perfil de motorista")
                .setMessage(detalhes)
                .setPositiveButton("Fechar", null)
                .show();
    }

    void painelMotorista() {
        PedidoPainelMotorista.mostrar(this);
    }

    void mostrarDetalhesMotorista(JSONObject pedido) {
        String detalhes =
                "Serviço: " + pedido.optString("servico") +
                "\nTelefone do cliente: " + pedido.optString("telefone") +
                "\nOrigem: " + pedido.optString("origem") +
                "\nDestino: " + pedido.optString("destino") +
                "\nDistância: " + pedido.optInt("distancia") + " km" +
                "\nValor: " + pedido.optInt("total") + " Kz" +
                "\nEstado: " + pedido.optString("estado");

        new AlertDialog.Builder(this)
                .setTitle("Pedido disponível")
                .setMessage(detalhes)
                .setPositiveButton("Fechar", null)
                .show();
    }

    void sairDaConta() {
        Toast.makeText(this, "A terminar sessão...", Toast.LENGTH_SHORT).show();

        SupabaseAuth.terminarSessao(this, (sucesso, resposta) -> {
            Intent intent = new Intent(MainActivity.this, AuthActivity.class);
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
            );
            startActivity(intent);
            finish();
        });
    }

    void form() {
        encerrarRastreamento();
        invalidarGeocodificacaoDestino();
        submissaoPedidoEmCurso = false;
        estadoSincronizacaoView = null;
        setContentView(R.layout.activity_lista_viagens);
        animarTela();

        destino = "";
        destinoLatitude = null;
        destinoLongitude = null;

        TextView t = findViewById(id("txtServicoEscolhido"));
        if (t != null) t.setText("Serviço: " + servico);

        EditText campoDestino = findViewById(id("editDestino"));

        if (campoDestino != null) {
            campoDestino.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(
                        CharSequence texto,
                        int inicio,
                        int count,
                        int after
                ) {
                }

                @Override
                public void onTextChanged(
                        CharSequence texto,
                        int inicio,
                        int before,
                        int count
                ) {
                    invalidarGeocodificacaoDestino();
                }

                @Override
                public void afterTextChanged(Editable texto) {
                }
            });
        }

        on("btnVoltarLista", this::inicio);

        on("btnMapa", () -> {
            destino = "Kilamba (mapa)";
            TextView tm = findViewById(id("txtDestinoMapa"));
            if (tm != null) tm.setText("Destino: " + destino + " ✅");
        });

        on("btnCalcular", this::ler);
    }

    void ler() {
        EditText et = findViewById(id("editTelefoneCliente"));
        EditText eo = findViewById(id("editOrigem"));
        EditText edest = findViewById(id("editDestino"));
        EditText ed = findViewById(id("editDistancia"));

        if (et == null || eo == null || edest == null || ed == null) {
            Toast.makeText(this, "Erro ao carregar os campos.", Toast.LENGTH_LONG).show();
            return;
        }

        telefoneCliente = et.getText().toString().trim();
        origem = eo.getText().toString().trim();
        destino = edest.getText().toString().trim();
        String distanciaTexto = ed.getText().toString().trim();

        if (telefoneCliente.isEmpty()) {
            et.setError("Introduza o seu telefone");
            et.requestFocus();
            return;
        }

        if (origem.isEmpty()) {
            eo.setError("Introduza a origem");
            eo.requestFocus();
            return;
        }

        if (destino.isEmpty()) {
            edest.setError("Introduza o destino");
            edest.requestFocus();
            return;
        }

        if (distanciaTexto.isEmpty()) {
            ed.setError("Introduza a distância");
            ed.requestFocus();
            return;
        }

        try {
            double distancia = Double.parseDouble(distanciaTexto.replace(",", "."));
            if (distancia <= 0) {
                ed.setError("Distância inválida");
                ed.requestFocus();
                return;
            }
            d = (int) Math.ceil(distancia);
        } catch (Exception e) {
            ed.setError("Introduza uma distância válida");
            ed.requestFocus();
            return;
        }

        if (geocodificacaoEmAndamento) {
            return;
        }

        iniciarGeocodificacaoDestino(destino);
    }

    void iniciarGeocodificacaoDestino(String destinoConsultado) {
        destinoLatitude = null;
        destinoLongitude = null;
        geocodificacaoEmAndamento = true;
        int tentativa = ++tentativaGeocodificacaoDestino;
        definirBotaoCalcularAtivo(false);

        GeocodificadorDestino.geocodificar(
                this,
                destinoConsultado,
                (resultados, erro) -> {
                    if (tentativa != tentativaGeocodificacaoDestino) {
                        return;
                    }

                    if (!formularioDestinoAtivo(destinoConsultado)) {
                        geocodificacaoEmAndamento = false;
                        definirBotaoCalcularAtivo(true);
                        return;
                    }

                    if (erro != null) {
                        mostrarFalhaGeocodificacao(
                                destinoConsultado,
                                "Não foi possível localizar o destino: "
                                        + mensagemErroGeocodificacao(erro)
                        );
                        return;
                    }

                    if (resultados == null || resultados.isEmpty()) {
                        mostrarFalhaGeocodificacao(
                                destinoConsultado,
                                "Não foram encontradas coordenadas para este destino."
                        );
                        return;
                    }

                    if (resultados.size() == 1) {
                        confirmarResultadoGeocodificacao(
                                destinoConsultado,
                                resultados.get(0)
                        );
                    } else {
                        selecionarResultadoGeocodificacao(
                                destinoConsultado,
                                resultados
                        );
                    }
                }
        );
    }

    void selecionarResultadoGeocodificacao(
            String destinoConsultado,
            List<Address> resultados
    ) {
        String[] opcoes = new String[resultados.size()];

        for (int i = 0; i < resultados.size(); i++) {
            opcoes[i] = textoEndereco(resultados.get(i));
        }

        new AlertDialog.Builder(this)
                .setTitle("Confirma o destino encontrado")
                .setItems(opcoes, (dialogo, escolha) -> {
                    if (!formularioDestinoAtivo(destinoConsultado)) {
                        geocodificacaoEmAndamento = false;
                        return;
                    }

                    confirmarResultadoGeocodificacao(
                            destinoConsultado,
                            resultados.get(escolha)
                    );
                })
                .setOnCancelListener(dialogo ->
                        terminarGeocodificacaoSemCoordenadas())
                .show();
    }

    void confirmarResultadoGeocodificacao(
            String destinoConsultado,
            Address resultado
    ) {
        String mensagem = textoEndereco(resultado)
                + "\n\nLatitude: " + resultado.getLatitude()
                + "\nLongitude: " + resultado.getLongitude()
                + "\n\nEstas coordenadas correspondem ao destino indicado?";

        new AlertDialog.Builder(this)
                .setTitle("Confirmar destino")
                .setMessage(mensagem)
                .setPositiveButton("Confirmar", (dialogo, escolha) -> {
                    if (!formularioDestinoAtivo(destinoConsultado)) {
                        terminarGeocodificacaoSemCoordenadas();
                        Toast.makeText(
                                this,
                                "O destino foi alterado. Confirma novamente.",
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    destinoLatitude = resultado.getLatitude();
                    destinoLongitude = resultado.getLongitude();
                    geocodificacaoEmAndamento = false;
                    estimativa();
                })
                .setNegativeButton("Rever destino", (dialogo, escolha) ->
                        terminarGeocodificacaoSemCoordenadas())
                .setOnCancelListener(dialogo ->
                        terminarGeocodificacaoSemCoordenadas())
                .show();
    }

    void mostrarFalhaGeocodificacao(
            String destinoConsultado,
            String motivo
    ) {
        new AlertDialog.Builder(this)
                .setTitle("Destino sem coordenadas")
                .setMessage(
                        motivo
                                + "\n\nPodes criar o pedido com o destino em texto, "
                                + "mas sem coordenadas de destino."
                )
                .setPositiveButton(
                        "Continuar sem coordenadas",
                        (dialogo, escolha) -> {
                            if (!formularioDestinoAtivo(destinoConsultado)) {
                                terminarGeocodificacaoSemCoordenadas();
                                return;
                            }

                            destinoLatitude = null;
                            destinoLongitude = null;
                            geocodificacaoEmAndamento = false;
                            estimativa();
                        }
                )
                .setNegativeButton(
                        "Rever destino",
                        (dialogo, escolha) ->
                                terminarGeocodificacaoSemCoordenadas()
                )
                .setOnCancelListener(dialogo ->
                        terminarGeocodificacaoSemCoordenadas())
                .show();
    }

    boolean formularioDestinoAtivo(String destinoConsultado) {
        EditText campoDestino = findViewById(id("editDestino"));

        return !isFinishing()
                && !isDestroyed()
                && activityIniciada
                && campoDestino != null
                && destinoConsultado.equals(
                        campoDestino.getText().toString().trim()
                );
    }

    String textoEndereco(Address address) {
        String linha = address.getMaxAddressLineIndex() >= 0
                ? address.getAddressLine(0)
                : null;

        if (linha != null && !linha.trim().isEmpty()) {
            return linha;
        }

        String localidade = address.getLocality();
        if (localidade != null && !localidade.trim().isEmpty()) {
            return localidade;
        }

        String nome = address.getFeatureName();
        return nome == null || nome.trim().isEmpty()
                ? "Localização encontrada"
                : nome;
    }

    String mensagemErroGeocodificacao(Exception erro) {
        String mensagem = erro.getMessage();
        return mensagem == null || mensagem.trim().isEmpty()
                ? "serviço de localização indisponível."
                : mensagem;
    }

    void definirBotaoCalcularAtivo(boolean ativo) {
        View botao = findViewById(id("btnCalcular"));

        if (botao != null) {
            botao.setEnabled(ativo);
            botao.setAlpha(ativo ? 1f : 0.55f);
        }
    }

    void terminarGeocodificacaoSemCoordenadas() {
        tentativaGeocodificacaoDestino++;
        destinoLatitude = null;
        destinoLongitude = null;
        geocodificacaoEmAndamento = false;
        definirBotaoCalcularAtivo(true);
    }

    void invalidarGeocodificacaoDestino() {
        tentativaGeocodificacaoDestino++;
        destinoLatitude = null;
        destinoLongitude = null;
        geocodificacaoEmAndamento = false;
        definirBotaoCalcularAtivo(true);
    }

    void estimativa() {
        encerrarRastreamento();
        setContentView(R.layout.activity_reserva);
        animarTela();

        totalAtual = PRECO_MINIMO + ACRESCIMO_KM * d;

        int comissao = totalAtual * 10 / 100;
        int motorista = totalAtual - comissao;

        TextView a = findViewById(id("txtDetalheViagem"));
        if (a != null) {
            a.setText(
                    "Serviço: " + servico +
                    "\nTelefone: " + telefoneCliente +
                    "\nOrigem: " + origem +
                    "\nDestino: " + destino +
                    "\nDistância: " + d + " km"
            );
        }

        TextView b = findViewById(id("txtCalculo"));
        if (b != null) {
            b.setText(
                    "CÁLCULO DA VIAGEM\n\n" +
                    "Base: " + PRECO_MINIMO + " Kz\n" +
                    d + " km x " + ACRESCIMO_KM +
                    " = " + (d * ACRESCIMO_KM) + " Kz\n\n" +
                    "TOTAL: " + totalAtual + " Kz\n\n" +
                    "Cliente paga: " + totalAtual + " Kz\n" +
                    "Motorista recebe 90%: " + motorista + " Kz\n" +
                    "ÓTIMO recebe 10%: " + comissao + " Kz"
            );
        }

        on("btnVoltarConfirmar", this::form);
        on("btnPagar", this::sucesso);
    }

    // VALIDAR E GUARDAR PEDIDO
    void sucesso() {
        if (submissaoPedidoEmCurso) {
            return;
        }

        String erro = PedidoValidacao.validar(
                servico,
                telefoneCliente,
                origem,
                destino,
                d,
                totalAtual
        );

        if (!erro.isEmpty()) {
            Toast.makeText(
                    this,
                    erro,
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        submissaoPedidoEmCurso = true;

        String pedidoId = PedidoRepositorio.guardar(
                this,
                servico,
                telefoneCliente,
                origem,
                destino,
                d,
                totalAtual,
                destinoLatitude,
                destinoLongitude
        );

        if (pedidoId == null || pedidoId.trim().isEmpty()) {
            submissaoPedidoEmCurso = false;
            Toast.makeText(
                    this,
                    "Não foi possível guardar o pedido. Tenta novamente.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        pedidoRastreadoId = pedidoId;

        JSONObject pedidoRemoto = new JSONObject();
        try {
            int comissao = totalAtual * 10 / 100;
            int valorMotorista = totalAtual - comissao;

            pedidoRemoto.put("origem", origem);
            pedidoRemoto.put("destino", destino);
            pedidoRemoto.put("servico", servico);
            pedidoRemoto.put("distancia", d);
            pedidoRemoto.put("valor_estimado", totalAtual);
            pedidoRemoto.put("comissao", comissao);
            pedidoRemoto.put("valor_motorista", valorMotorista);

            if (destinoLatitude != null && destinoLongitude != null) {
                pedidoRemoto.put("destino_latitude", destinoLatitude);
                pedidoRemoto.put("destino_longitude", destinoLongitude);
            }
        } catch (JSONException e) {
            PedidoRepositorio.concluirSincronizacaoSupabase(
                    this,
                    pedidoId,
                    null
            );
            mostrarTelaSucesso();
            return;
        }

        if (!PedidoRepositorio.iniciarSincronizacaoSupabase(
                this,
                pedidoId
        )) {
            PedidoRepositorio.concluirSincronizacaoSupabase(
                    this,
                    pedidoId,
                    null
            );
            mostrarTelaSucesso();
            return;
        }

        SupabasePedidoApi.criarPedido(
                this,
                pedidoRemoto,
                (confirmado, pedidoSupabaseId, erroSincronizacao) -> {
                    boolean guardadoLocalmente =
                            PedidoRepositorio.concluirSincronizacaoSupabase(
                                    MainActivity.this,
                                    pedidoId,
                                    confirmado ? pedidoSupabaseId : null
                            );

                    if (!pedidoId.equals(pedidoRastreadoId)
                            || isFinishing()
                            || isDestroyed()) {
                        return;
                    }

                    boolean estadoVisivel =
                            estadoSincronizacaoView != null
                                    && estadoSincronizacaoView.getParent() != null;
                    atualizarEstadoSincronizacaoView();

                    if (!guardadoLocalmente && estadoVisivel) {
                        Toast.makeText(
                                MainActivity.this,
                                "Não foi possível guardar localmente o resultado da sincronização.",
                                Toast.LENGTH_LONG
                        ).show();
                    } else if (!confirmado && estadoVisivel) {
                        Toast.makeText(
                                MainActivity.this,
                                erroSincronizacao == null
                                        ? "Pedido guardado localmente, mas não confirmado no Supabase."
                                        : erroSincronizacao
                                                + " O pedido continua guardado localmente e não será reenviado.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

        mostrarTelaSucesso();
    }

    // MOSTRAR SUCESSO SEM CRIAR OUTRO PEDIDO
    void mostrarTelaSucesso() {
        encerrarRastreamento();
        setContentView(R.layout.activity_sucesso);
        animarTela();

        estadoSincronizacaoView = null;
        View botaoRastrear = findViewById(id("btnRastrear"));
        if (botaoRastrear != null
                && botaoRastrear.getParent() instanceof LinearLayout) {
            LinearLayout content =
                    (LinearLayout) botaoRastrear.getParent();
            TextView estado = new TextView(this);
            estado.setTextSize(12);
            estado.setTextColor(
                    getResources().getColor(R.color.gray_text)
            );
            estado.setGravity(android.view.Gravity.CENTER);
            estado.setPadding(8, 14, 8, 14);

            LinearLayout.LayoutParams parametros =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
            content.addView(
                    estado,
                    content.indexOfChild(botaoRastrear),
                    parametros
            );
            estadoSincronizacaoView = estado;
            atualizarEstadoSincronizacaoView();
        }

        on("btnVoltarInicio", this::inicio);
        on("btnRastrear", this::rastreio);
    }

    String textoEstadoSincronizacao(JSONObject pedido) {
        if (pedido == null) {
            return "";
        }

        String estado = pedido.optString("sincronizacao_supabase", "");
        if (PedidoLocal.SINCRONIZACAO_A_ENVIAR.equals(estado)) {
            return "Supabase: confirmação pendente; não será reenviado automaticamente.";
        }
        if (PedidoLocal.SINCRONIZACAO_CONFIRMADA.equals(estado)) {
            return "Supabase: pedido confirmado.";
        }
        if (PedidoLocal.SINCRONIZACAO_NAO_CONFIRMADA.equals(estado)) {
            return "Supabase: não confirmado. O pedido permanece local e não será reenviado.";
        }
        if ("NAO_ENVIADO".equals(estado)) {
            return "Supabase: pedido guardado localmente, ainda não enviado.";
        }

        return "";
    }

    void atualizarEstadoSincronizacaoView() {
        if (estadoSincronizacaoView == null
                || estadoSincronizacaoView.getParent() == null) {
            return;
        }

        estadoSincronizacaoView.setText(
                textoEstadoSincronizacao(
                        obterPedido(pedidoRastreadoId)
                )
        );
    }

    // ECRÃ DE RASTREAMENTO
    void rastreio() {
        encerrarRastreamento();
        setContentView(R.layout.activity_rastreamento);
        animarTela();
        telaRastreamentoAtiva = true;

        on("btnVoltarRastreio", this::mostrarTelaSucesso);

        atualizarEstadoRastreio();
        solicitarPermissaoLocalizacao();
    }

    void atualizarEstadoRastreio() {
        JSONObject pedido = null;

        if (!pedidoRastreadoId.isEmpty()) {
            pedido = obterPedido(pedidoRastreadoId);
        }

        if (pedido == null) {
            JSONArray pedidos = PedidoRepositorio.listar(this);

            if (pedidos.length() > 0) {
                pedido = pedidos.optJSONObject(pedidos.length() - 1);

                if (pedido != null) {
                    pedidoRastreadoId = pedido.optString("id", "");
                }
            }
        }

        if (pedido == null) {
            return;
        }

        String estado = pedido.optString(
                "estado",
                PedidoEstado.PENDENTE
        );

        TextView estadoView =
                findViewById(id("txtEstadoAtualRastreio"));
        TextView descricaoView =
                findViewById(id("txtDescricaoEstadoRastreio"));

        if (estadoView != null) {
            estadoView.setText("●  " + estado);
        }

        if (descricaoView != null) {
            descricaoView.setText(PedidoEstado.descricao(estado));
        }

        double latitude = pedido.optDouble("latitude", 0);
        double longitude = pedido.optDouble("longitude", 0);
        long atualizadaEm =
                pedido.optLong("localizacao_atualizada_em", 0);

        if (latitude != 0 && longitude != 0) {
            atualizarTextoCoordenadas(
                    latitude,
                    longitude,
                    atualizadaEm,
                    true
            );
        }
    }

    JSONObject obterPedido(String pedidoId) {
        JSONArray pedidos = PedidoRepositorio.listar(this);

        for (int i = 0; i < pedidos.length(); i++) {
            JSONObject pedido = pedidos.optJSONObject(i);

            if (pedido != null
                    && pedidoId.equals(pedido.optString("id"))) {
                return pedido;
            }
        }

        return null;
    }

    void solicitarPermissaoLocalizacao() {
        if (temPermissaoLocalizacao()) {
            iniciarAtualizacaoLocalizacao();
            return;
        }

        requestPermissions(
                new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                },
                1001
        );
    }

    boolean temPermissaoLocalizacao() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || checkSelfPermission(
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;
    }

    void iniciarAtualizacaoLocalizacao() {
        if (!telaRastreamentoAtiva
                || !activityIniciada
                || !temPermissaoLocalizacao()
                || callbackLocalizacao != null) {
            return;
        }

        if (pedidoRastreadoId.isEmpty()) {
            JSONObject pedido = null;
            JSONArray pedidos = PedidoRepositorio.listar(this);

            if (pedidos.length() > 0) {
                pedido = pedidos.optJSONObject(pedidos.length() - 1);
            }

            if (pedido != null) {
                pedidoRastreadoId = pedido.optString("id", "");
            }
        }

        LocationRequest pedidoLocalizacao =
                new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        10000
                )
                        .setMinUpdateIntervalMillis(5000)
                        .setMinUpdateDistanceMeters(10)
                        .build();

        LocationCallback callback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult resultado) {
                if (resultado == null
                        || resultado.getLastLocation() == null
                        || pedidoRastreadoId.isEmpty()
                        || !telaRastreamentoAtiva
                        || !activityIniciada) {
                    return;
                }

                android.location.Location localizacao =
                        resultado.getLastLocation();

                double latitude = localizacao.getLatitude();
                double longitude = localizacao.getLongitude();

                boolean guardada = PedidoRepositorio.atualizarLocalizacao(
                        MainActivity.this,
                        pedidoRastreadoId,
                        latitude,
                        longitude
                );

                atualizarTextoCoordenadas(
                        latitude,
                        longitude,
                        System.currentTimeMillis(),
                        guardada
                );
            }
        };
        callbackLocalizacao = callback;

        try {
            clienteLocalizacao.requestLocationUpdates(
                    pedidoLocalizacao,
                    callback,
                    android.os.Looper.getMainLooper()
            ).addOnSuccessListener(resultado -> {
                if (callbackLocalizacao != callback
                        || !telaRastreamentoAtiva
                        || !activityIniciada) {
                    clienteLocalizacao.removeLocationUpdates(callback);
                }
            }).addOnFailureListener(erro -> {
                if (callbackLocalizacao != callback) {
                    return;
                }

                pararAtualizacaoLocalizacao();

                if (telaRastreamentoAtiva && activityIniciada) {
                    mostrarErroLocalizacao(
                            "Não foi possível iniciar as atualizações GPS."
                    );
                }
            });
        } catch (SecurityException ignored) {
            pararAtualizacaoLocalizacao();
            mostrarErroLocalizacao(
                    "A permissão de localização foi alterada. Autorize-a e tente novamente."
            );
        }
    }

    void mostrarErroLocalizacao(String mensagem) {
        TextView coordenadas =
                findViewById(id("txtCoordenadasRastreio"));
        TextView atualizacao =
                findViewById(id("txtUltimaAtualizacaoRastreio"));

        if (coordenadas != null) {
            coordenadas.setText("LOCALIZAÇÃO NÃO DISPONÍVEL");
        }

        if (atualizacao != null) {
            atualizacao.setText(mensagem);
        }
    }

    void encerrarRastreamento() {
        telaRastreamentoAtiva = false;
        pararAtualizacaoLocalizacao();
    }

    void pararAtualizacaoLocalizacao() {
        if (clienteLocalizacao != null
                && callbackLocalizacao != null) {
            clienteLocalizacao.removeLocationUpdates(
                    callbackLocalizacao
            );
            callbackLocalizacao = null;
        }
    }

    void atualizarTextoCoordenadas(
            double latitude,
            double longitude,
            long atualizadaEm,
            boolean guardada
    ) {
        TextView coordenadas =
                findViewById(id("txtCoordenadasRastreio"));
        TextView atualizacao =
                findViewById(id("txtUltimaAtualizacaoRastreio"));

        if (coordenadas != null) {
            coordenadas.setText(
                    String.format(
                            Locale.getDefault(),
                            "%.5f, %.5f",
                            latitude,
                            longitude
                    )
            );
        }

        if (atualizacao != null) {
            if (!guardada) {
                atualizacao.setText(
                        "GPS atualizado, mas não foi possível guardar a localização."
                );
            } else if (atualizadaEm <= 0) {
                atualizacao.setText(
                        "A aguardar a primeira atualização GPS."
                );
            } else {
                String hora = DateFormat
                        .getTimeInstance(DateFormat.SHORT)
                        .format(new Date(atualizadaEm));

                atualizacao.setText(
                        "Última atualização às " + hora
                                + ". Atualização automática ativa."
                );
            }
        }
    }

    void motorista() {
        encerrarRastreamento();
        setContentView(R.layout.activity_motorista);
        animarTela();

        on("btnVoltarMotorista", this::inicio);
        on("btnEnviarKyc", this::validarMotorista);
    }

    void validarMotorista() {
        EditText nome = findViewById(id("editNomeMotorista"));
        EditText telefone = findViewById(id("editTelefoneMotorista"));
        EditText bi = findViewById(id("editNumeroBI"));
        EditText placa = findViewById(id("editMatricula"));
        EditText viatura = findViewById(id("editTipoViatura"));

        if (nome == null || telefone == null || bi == null || placa == null || viatura == null) {
            Toast.makeText(this, "Erro ao carregar o formulário.", Toast.LENGTH_LONG).show();
            return;
        }

        nomeMotorista = nome.getText().toString().trim();
        telefoneMotorista = telefone.getText().toString().trim();
        numeroBI = bi.getText().toString().trim();
        matricula = placa.getText().toString().trim();
        tipoViatura = viatura.getText().toString().trim();

        if (nomeMotorista.isEmpty()) {
            nome.setError("Introduza o nome completo");
            nome.requestFocus();
            return;
        }

        if (telefoneMotorista.isEmpty()) {
            telefone.setError("Introduza o telefone");
            telefone.requestFocus();
            return;
        }

        if (numeroBI.isEmpty()) {
            bi.setError("Introduza o número do BI");
            bi.requestFocus();
            return;
        }

        if (matricula.isEmpty()) {
            placa.setError("Introduza a matrícula");
            placa.requestFocus();
            return;
        }

        if (tipoViatura.isEmpty()) {
            viatura.setError("Introduza o tipo de viatura");
            viatura.requestFocus();
            return;
        }

        boolean guardado = MotoristaLocal.guardar(
                this,
                nomeMotorista,
                telefoneMotorista,
                matricula,
                tipoViatura
        );

        if (guardado) {
            new AlertDialog.Builder(this)
                    .setTitle("Cadastro guardado")
                    .setMessage(
                            "Os teus dados básicos foram guardados neste dispositivo.\n\n" +
                            "Estado da candidatura: Em análise.\n\n" +
                            "A verificação KYC ainda não foi enviada para um servidor."
                    )
                    .setPositiveButton("Ver meu perfil", (dialog, which) -> perfilMotorista())
                    .setNegativeButton("Fechar", null)
                    .show();
        } else {
            Toast.makeText(this,
                    "Não foi possível guardar o cadastro.",
                    Toast.LENGTH_LONG).show();
        }
    }
}
