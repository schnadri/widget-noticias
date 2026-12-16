package com.schn.widgetnoticias;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.json.JSONException;
import org.json.JSONObject;

/** O conteúdo de estado.json e o que o widget deve mostrar em um dado momento. Sem Android, para poder ser testado. */
final class Estado {
    enum Tipo { VAZIO, NOVO, LIDO, CRIANDO }

    static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    static final LocalTime[] HORARIOS = {LocalTime.of(7, 42), LocalTime.of(18, 42)};
    /** Se a rotina travar, o widget abandona "Em criação" depois deste tempo. */
    static final Duration LIMITE = Duration.ofMinutes(40);
    private static final String[] DIAS = {"seg", "ter", "qua", "qui", "sex", "sáb", "dom"};

    String edicao = "", turno = "", criandoTurno = "";
    LocalDate data, criandoData;
    int materias;
    Instant inicio;

    static Estado ler(String texto) throws JSONException {
        Estado e = new Estado();
        if (texto == null || texto.isEmpty()) return e;
        JSONObject raiz = new JSONObject(texto);
        try {
            JSONObject u = raiz.optJSONObject("ultima");
            if (u != null) {
                e.data = LocalDate.parse(u.getString("data"));
                e.turno = turno(u.getString("turno"));
                e.edicao = u.getString("edicao");
                e.materias = Math.max(0, u.optInt("materias"));
            }
            JSONObject c = raiz.optJSONObject("criando");
            if (c != null) {
                e.criandoData = LocalDate.parse(c.getString("data"));
                e.criandoTurno = turno(c.getString("turno"));
                e.inicio = ZonedDateTime.parse(c.getString("inicio")).toInstant();
            }
        } catch (RuntimeException erro) {
            throw new JSONException("estado.json fora do formato: " + erro.getMessage());
        }
        return e;
    }

    private static String turno(String t) {
        return t.startsWith("noi") ? "noite" : "manhã";
    }

    Tipo tipo(Instant agora, String lida) {
        if (inicio != null && agora.isBefore(inicio.plus(LIMITE))) return Tipo.CRIANDO;
        if (edicao.isEmpty()) return Tipo.VAZIO;
        return edicao.equals(lida) ? Tipo.LIDO : Tipo.NOVO;
    }

    static ZonedDateTime proxima(Instant agora) {
        ZonedDateTime z = agora.atZone(FUSO);
        for (LocalTime h : HORARIOS) if (z.toLocalTime().isBefore(h)) return z.with(h);
        return z.plusDays(1).with(HORARIOS[0]);
    }

    static String quandoProxima(Instant agora) {
        ZonedDateTime p = proxima(agora);
        boolean hoje = p.toLocalDate().equals(agora.atZone(FUSO).toLocalDate());
        return (hoje ? "hoje, " : "amanhã, ") + hora(p.toInstant());
    }

    static String hora(Instant i) {
        ZonedDateTime z = i.atZone(FUSO);
        return z.getHour() + "h" + (z.getMinute() < 10 ? "0" : "") + z.getMinute();
    }

    static String dia(LocalDate d) {
        return DIAS[d.getDayOfWeek().getValue() - 1] + ", " + dois(d.getDayOfMonth()) + "/" + dois(d.getMonthValue());
    }

    private static String dois(int n) {
        return n < 10 ? "0" + n : "" + n;
    }

    String contagem() {
        return materias == 0 ? "Sem matérias novas" : materias == 1 ? "1 matéria nova" : materias + " matérias novas";
    }

    /** Quando o aplicativo deve consultar o arquivo de novo. */
    Instant consultarEm(Instant agora) {
        if (tipo(agora, null) == Tipo.CRIANDO) return agora.plusSeconds(60);
        // Horário que acabou de passar e cuja edição ainda não chegou: insiste por 40 minutos.
        ZonedDateTime z = agora.atZone(FUSO);
        for (LocalTime h : HORARIOS) {
            Instant marco = z.with(h).toInstant();
            boolean recente = !agora.isBefore(marco) && agora.isBefore(marco.plus(LIMITE));
            String esperado = h.getHour() < 12 ? "manhã" : "noite";
            boolean chegou = z.toLocalDate().equals(data) && esperado.equals(turno);
            if (recente && !chegou) return agora.plusSeconds(120);
        }
        Instant melhor = agora.plus(Duration.ofHours(1));
        Instant edicaoNova = proxima(agora).toInstant().plusSeconds(45);
        Instant meiaNoite = z.toLocalDate().plusDays(1).atStartOfDay(FUSO).toInstant().plusSeconds(5);
        if (edicaoNova.isBefore(melhor)) melhor = edicaoNova;
        if (meiaNoite.isBefore(melhor)) melhor = meiaNoite;
        return melhor;
    }
}
