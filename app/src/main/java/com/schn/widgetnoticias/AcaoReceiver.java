package com.schn.widgetnoticias;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import java.time.Instant;

/** Toque no círculo e consultas agendadas. */
public class AcaoReceiver extends BroadcastReceiver {
    static final String ALTERNAR = "com.schn.widgetnoticias.ALTERNAR";
    static final String CONSULTAR = "com.schn.widgetnoticias.CONSULTAR";

    @Override
    public void onReceive(Context c, Intent i) {
        if (ALTERNAR.equals(i.getAction())) {
            String edicao = Dados.atual(c).edicao;
            Dados.marcar(c, edicao.equals(Dados.lida(c)) ? "" : edicao);
            Desenho.desenharTodos(c);
        } else if (CONSULTAR.equals(i.getAction())) {
            atualizar(c, goAsync());
        }
    }

    static void atualizar(Context contexto, PendingResult fim) {
        Context c = contexto.getApplicationContext();
        new Thread(() -> {
            try {
                Dados.baixar(c);
                Desenho.desenharTodos(c);
                agendar(c);
            } finally {
                if (fim != null) fim.finish();
            }
        }).start();
    }

    private static PendingIntent consulta(Context c) {
        Intent i = new Intent(c, AcaoReceiver.class).setAction(CONSULTAR);
        return PendingIntent.getBroadcast(c, 3, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void agendar(Context c) {
        int[] ids = AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, WidgetProvider.class));
        if (ids.length == 0) return;
        long quando = Dados.atual(c).consultarEm(Instant.now()).toEpochMilli();
        c.getSystemService(AlarmManager.class).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, quando, consulta(c));
    }

    static void cancelar(Context c) {
        c.getSystemService(AlarmManager.class).cancel(consulta(c));
    }
}
