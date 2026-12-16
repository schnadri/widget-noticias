package com.schn.widgetnoticias;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.os.Bundle;

public class WidgetProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context c, AppWidgetManager g, int[] ids) {
        Desenho.desenharTodos(c);
        AcaoReceiver.atualizar(c, goAsync());
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager g, int id, Bundle o) {
        Desenho.desenhar(c, g, id);
    }

    @Override
    public void onDisabled(Context c) {
        AcaoReceiver.cancelar(c);
    }
}
