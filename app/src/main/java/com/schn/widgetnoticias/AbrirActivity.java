package com.schn.widgetnoticias;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

/** Abre o artefato e marca a última edição como lida. Não tem tela própria. */
public class AbrirActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(Dados.ARTEFATO)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            String edicao = Dados.atual(this).edicao;
            if (!edicao.isEmpty()) Dados.marcar(this, edicao);
            Desenho.desenharTodos(this);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Nenhum aplicativo abriu o endereço.", Toast.LENGTH_LONG).show();
        }
        finish();
    }
}
