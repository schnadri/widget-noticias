package com.schn.widgetnoticias;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.SizeF;
import android.view.View;
import android.widget.RemoteViews;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/** Monta as vistas do widget: 2x2 (grande), 2x1 (baixo) e uma reserva para células muito baixas (mini). */
final class Desenho {
    enum Formato {
        GRANDE(150, 160), BAIXO(100, 84), MINI(100, 40);

        final int largura, altura;

        Formato(int largura, int altura) {
            this.largura = largura;
            this.altura = altura;
        }

        static Formato para(int largura, int altura) {
            for (Formato f : values()) if (largura >= f.largura && altura >= f.altura) return f;
            return MINI;
        }
    }

    private Desenho() {}

    static void desenharTodos(Context c) {
        AppWidgetManager g = AppWidgetManager.getInstance(c);
        for (int id : g.getAppWidgetIds(new ComponentName(c, WidgetProvider.class))) desenhar(c, g, id);
    }

    static void desenhar(Context c, AppWidgetManager g, int id) {
        Estado e = Dados.atual(c);
        Instant agora = Instant.now();
        String lida = Dados.lida(c);
        RemoteViews vistas;
        if (Build.VERSION.SDK_INT >= 31) {
            Map<SizeF, RemoteViews> tamanhos = new HashMap<>();
            for (Formato f : Formato.values()) tamanhos.put(new SizeF(f.largura, f.altura), montar(c, e, agora, lida, f));
            vistas = new RemoteViews(tamanhos);
        } else {
            Bundle o = g.getAppWidgetOptions(id);
            boolean deitado = c.getResources().getConfiguration().screenWidthDp > c.getResources().getConfiguration().screenHeightDp;
            int altura = o.getInt(deitado ? AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT : AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 180);
            int largura = o.getInt(deitado ? AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH : AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180);
            vistas = montar(c, e, agora, lida, Formato.para(largura, altura));
        }
        g.updateAppWidget(id, vistas);
    }

    static RemoteViews montar(Context c, Estado e, Instant agora, String lida, Formato f) {
        boolean grande = f == Formato.GRANDE;
        Estado.Tipo tipo = e.tipo(agora, lida);
        RemoteViews v = new RemoteViews(c.getPackageName(), leiaute(tipo, f));
        String titulo, rotulo = "", rodape;
        switch (tipo) {
            case CRIANDO:
                String dia = Estado.dia(e.criandoData);
                rotulo = grande ? dia : (e.criandoTurno.equals("noite") ? "Noite, " : "Manhã, ") + dia.substring(5);
                titulo = grande ? "Criando a edição da " + e.criandoTurno : "Criando a edição";
                rodape = "Começou às " + Estado.hora(e.inicio);
                break;
            case NOVO:
                titulo = "Notícias da " + e.turno;
                rodape = e.contagem();
                break;
            case LIDO:
                titulo = "Notícias lidas";
                rodape = (grande ? "Próxima edição\n" : "Próxima: ") + Estado.quandoProxima(agora);
                break;
            default:
                rotulo = "Notícias";
                titulo = "Notícias do dia";
                rodape = "Carregando";
                v.setViewVisibility(R.id.circulo, View.GONE);
        }
        if (tipo == Estado.Tipo.NOVO || tipo == Estado.Tipo.LIDO) {
            rotulo = Estado.dia(e.data);
            v.setImageViewResource(R.id.icone, e.turno.equals("noite") ? R.drawable.ic_lua : R.drawable.ic_sol);
            Intent marcar = new Intent(c, AcaoReceiver.class).setAction(AcaoReceiver.ALTERNAR);
            v.setOnClickPendingIntent(R.id.circulo, PendingIntent.getBroadcast(c, 2, marcar, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        v.setTextViewText(R.id.rotulo, f == Formato.MINI ? titulo : rotulo);
        if (f != Formato.MINI) v.setTextViewText(R.id.titulo, titulo);
        if (grande || tipo != Estado.Tipo.CRIANDO) v.setTextViewText(R.id.rodape, rodape);
        Intent abrir = new Intent(c, AbrirActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        v.setOnClickPendingIntent(android.R.id.background, PendingIntent.getActivity(c, 1, abrir, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return v;
    }

    private static int leiaute(Estado.Tipo tipo, Formato f) {
        switch (tipo) {
            case CRIANDO:
                return f == Formato.GRANDE ? R.layout.w_cria_grande : f == Formato.BAIXO ? R.layout.w_cria_baixo : R.layout.w_cria_mini;
            case NOVO:
                return f == Formato.GRANDE ? R.layout.w_novo_grande : f == Formato.BAIXO ? R.layout.w_novo_baixo : R.layout.w_novo_mini;
            default:
                return f == Formato.GRANDE ? R.layout.w_lida_grande : f == Formato.BAIXO ? R.layout.w_lida_baixo : R.layout.w_lida_mini;
        }
    }
}
