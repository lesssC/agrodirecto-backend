package pe.agrodirecto.config;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class LimitadorPorIpTest {

    private static final class RelojManual extends Clock {
        private Instant ahora = Instant.parse("2026-12-03T10:00:00Z");

        void avanzar(Duration d) {
            ahora = ahora.plus(d);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return ahora;
        }
    }

    @Test
    void elIntentoOnceDeLaMismaIpEsRechazado() {
        LimitadorPorIp limitador = new LimitadorPorIp(10, new RelojManual());
        for (int i = 0; i < 10; i++) {
            assertThat(limitador.intentar("1.1.1.1")).isZero();
        }
        assertThat(limitador.intentar("1.1.1.1")).isPositive();
    }

    @Test
    void otraIpNoSeVeAfectada() {
        LimitadorPorIp limitador = new LimitadorPorIp(1, new RelojManual());
        limitador.intentar("1.1.1.1");
        assertThat(limitador.intentar("1.1.1.1")).isPositive();
        assertThat(limitador.intentar("2.2.2.2")).isZero();
    }

    @Test
    void pasadoElMinutoSeRecupera() {
        RelojManual reloj = new RelojManual();
        LimitadorPorIp limitador = new LimitadorPorIp(1, reloj);
        limitador.intentar("1.1.1.1");
        assertThat(limitador.intentar("1.1.1.1")).isPositive();
        reloj.avanzar(Duration.ofSeconds(61));
        assertThat(limitador.intentar("1.1.1.1")).isZero();
    }
}