package com.schn.widgetnoticias;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import java.time.Instant;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.tela);
        findViewById(R.id.adicionar).setOnClickListener(v -> adicionar());
        findViewById(R.id.abrir).setOnClickListener(v -> startActivity(new Intent(this, AbrirActivity.class)));
        findViewById(R.id.atualizar).setOnClickListener(v -> atualizar());
    }

    @Override
    protected void onResume() {
        super.onResume();
        mostrar(true);
        atualizar();
    }

    private void adicionar() {
        AppWidgetManager g = AppWidgetManager.getInstance(this);
        boolean pediu = g.isRequestPinAppWidgetSupported() && g.requestPinAppWidget(new ComponentName(this, WidgetProvider.class), null, null);
        if (!pediu) Toast.makeText(this, "Segure um espaço vazio da tela inicial e toque em Widgets.", Toast.LENGTH_LONG).show();
    }

    private void atualizar() {
        new Thread(() -> {
            boolean ok = Dados.baixar(this);
            Desenho.desenharTodos(this);
            AcaoReceiver.agendar(this);
            runOnUiThread(() -> mostrar(ok));
        }).start();
    }

    private void mostrar(boolean ok) {
        Estado e = Dados.atual(this);
        String texto;
        switch (e.tipo(Instant.now(), Dados.lida(this))) {
            case CRIANDO: texto = "Criando a edição da " + e.criandoTurno + "."; break;
            case NOVO: texto = "Edição da " + e.turno + " de " + Estado.dia(e.data) + ": " + e.contagem() + "."; break;
            case LIDO: texto = "Edição da " + e.turno + " de " + Estado.dia(e.data) + " lida. Próxima: " + Estado.quandoProxima(Instant.now()) + "."; break;
            default: texto = "Nenhuma edição carregada ainda.";
        }
        ((TextView) findViewById(R.id.situacao)).setText(ok ? texto : texto + "\nSem conexão com o arquivo de estado agora.");
    }
}
