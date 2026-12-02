
package ao.otimoangola.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

public final class MotoristaPerfil {

    private MotoristaPerfil() {
    }

    public static void mostrar(Activity activity) {

        JSONObject dados = MotoristaLocal.obter(activity);

        if (dados == null) {
            new AlertDialog.Builder(activity)
                    .setTitle("Perfil do motorista")
                    .setMessage("Ainda não existe um cadastro.")
                    .setPositiveButton("Fechar", null)
                    .show();
            return;
        }

        String detalhes =
                "Nome: " + dados.optString("nome") +
                "\nTelefone: " + dados.optString("telefone") +
                "\nMatrícula: " + dados.optString("matricula") +
                "\nViatura: " + dados.optString("tipoViatura") +
                "\nEstado: " + dados.optString("estado", "Em análise") +
                "\nData do cadastro: " +
                MotoristaLocal.obterDataFormatada(activity);

        new AlertDialog.Builder(activity)
                .setTitle("Meu perfil de motorista")
                .setMessage(detalhes)
                .setPositiveButton("Editar dados", (dialog, which) ->
                        editar(activity, dados)
                )
                .setNegativeButton("Fechar", null)
                .show();
    }

    private static void editar(
            Activity activity,
            JSONObject dados
    ) {

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText nome = campo(activity, "Nome completo",
                dados.optString("nome"));

        EditText telefone = campo(activity, "Telefone",
                dados.optString("telefone"));

        EditText matricula = campo(activity, "Matrícula",
                dados.optString("matricula"));

        EditText viatura = campo(activity, "Tipo de viatura",
                dados.optString("tipoViatura"));

        layout.addView(nome);
        layout.addView(telefone);
        layout.addView(matricula);
        layout.addView(viatura);

        new AlertDialog.Builder(activity)
                .setTitle("Editar perfil")
                .setView(layout)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Guardar alterações",
                        (dialog, which) -> {

                    String n = nome.getText().toString().trim();
                    String t = telefone.getText().toString().trim();
                    String m = matricula.getText().toString().trim();
                    String v = viatura.getText().toString().trim();

                    if (n.isEmpty() || t.isEmpty() ||
                            m.isEmpty() || v.isEmpty()) {

                        Toast.makeText(activity,
                                "Preenche todos os campos.",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    boolean atualizado =
                            MotoristaLocal.atualizarDados(
                                    activity, n, t, m, v
                            );

                    if (atualizado) {
                        Toast.makeText(activity,
                                "Perfil atualizado com sucesso.",
                                Toast.LENGTH_LONG).show();

                        mostrar(activity);

                    } else {
                        Toast.makeText(activity,
                                "Não foi possível atualizar o perfil.",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    private static EditText campo(
            Activity activity,
            String titulo,
            String valor
    ) {

        EditText campo = new EditText(activity);
        campo.setHint(titulo);
        campo.setText(valor);
        campo.setTextColor(Color.BLACK);
        campo.setHintTextColor(Color.GRAY);
        campo.setSingleLine(true);

        campo.setLayoutParams(
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
        );

        return campo;
    }
}
