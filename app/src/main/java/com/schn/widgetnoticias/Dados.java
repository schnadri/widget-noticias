package com.schn.widgetnoticias;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.json.JSONException;

/** Baixa estado.json e guarda no celular a última cópia boa e a edição lida. */
final class Dados {
    static final String ARTEFATO = "https://claude.ai/artifact/L1VrkFD1cq2gTre4stzrsb";
    // A API responde sem cache longo. O endereço direto é a reserva se ela recusar.
    private static final String[] FONTES = {
        "https://api.github.com/repos/schnadri/widget-noticias/contents/estado.json",
        "https://raw.githubusercontent.com/schnadri/widget-noticias/main/estado.json",
    };
    private static final int LIMITE_BYTES = 16 * 1024;

    private Dados() {}

    private static SharedPreferences guarda(Context c) {
        return c.getSharedPreferences("noticias", Context.MODE_PRIVATE);
    }

    static Estado atual(Context c) {
        try {
            return Estado.ler(guarda(c).getString("estado", ""));
        } catch (JSONException e) {
            return new Estado();
        }
    }

    static String lida(Context c) {
        return guarda(c).getString("lida", "");
    }

    static void marcar(Context c, String edicao) {
        guarda(c).edit().putString("lida", edicao).commit();
    }

    /** Devolve false se nenhuma fonte respondeu. A cópia anterior continua valendo. */
    static boolean baixar(Context c) {
        for (String fonte : FONTES) {
            try {
                String texto = pedir(fonte);
                Estado.ler(texto);
                guarda(c).edit().putString("estado", texto).commit();
                return true;
            } catch (IOException | JSONException e) {
                // tenta a próxima fonte
            }
        }
        return false;
    }

    private static String pedir(String endereco) throws IOException {
        HttpURLConnection con = (HttpURLConnection) new URL(endereco).openConnection();
        try {
            con.setConnectTimeout(4000);
            con.setReadTimeout(4000);
            con.setUseCaches(false);
            con.setRequestProperty("Accept", "application/vnd.github.raw+json");
            con.setRequestProperty("User-Agent", "widget-noticias");
            if (con.getResponseCode() != 200) throw new IOException("HTTP " + con.getResponseCode());
            ByteArrayOutputStream saida = new ByteArrayOutputStream();
            try (InputStream entrada = con.getInputStream()) {
                byte[] bloco = new byte[4096];
                for (int n; (n = entrada.read(bloco)) > 0; ) {
                    saida.write(bloco, 0, n);
                    if (saida.size() > LIMITE_BYTES) throw new IOException("arquivo grande demais");
                }
            }
            return new String(saida.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            con.disconnect();
        }
    }
}
