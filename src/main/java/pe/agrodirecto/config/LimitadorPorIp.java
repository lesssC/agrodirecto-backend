package pe.agrodirecto.config;

import java.time.Clock;
import java.util.concurrent.ConcurrentHashMap;

/** Cuenta intentos por IP en ventanas de un minuto. El reloj se inyecta para poder probarlo. */
public class LimitadorPorIp {

    private record Ventana(long inicioMs, int usados) {
    }

    private static final long VENTANA_MS = 60_000;

    private final int limite;
    private final Clock reloj;
    private final ConcurrentHashMap<String, Ventana> ventanas = new ConcurrentHashMap<>();

    public LimitadorPorIp(int limite, Clock reloj) {
        this.limite = limite;
        this.reloj = reloj;
    }

    /** Devuelve 0 si el intento puede pasar; si no, los segundos que la IP debe esperar. */
    public long intentar(String ip) {
        long ahora = reloj.millis();
        long[] espera = {0};
        ventanas.compute(ip, (clave, v) -> {
            if (v == null || ahora - v.inicioMs() >= VENTANA_MS) {
                return new Ventana(ahora, 1);
            }
            if (v.usados() >= limite) {
                espera[0] = Math.max(1, (v.inicioMs() + VENTANA_MS - ahora + 999) / 1000);
                return v;
            }
            return new Ventana(v.inicioMs(), v.usados() + 1);
        });
        if (ventanas.size() > 10_000) {
            ventanas.values().removeIf(v -> ahora - v.inicioMs() >= VENTANA_MS);
        }
        return espera[0];
    }
}