package pe.agrodirecto.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import pe.agrodirecto.AgrodirectoBackendApplication;

/** Con el perfil prod, la aplicación no arranca si falta un secreto y el error nombra la variable. */
class ConfiguracionProdTest {

    private static final Map<String, String> VARIABLES = Map.of(
            "JWT_SECRET", "jwt-de-prueba-con-mas-de-treinta-y-dos-caracteres",
            "TOTP_CLAVE", "totp-clave-de-prueba-con-mas-de-32-caracteres",
            "SMS_WEBHOOK_SECRET", "webhook-de-prueba",
            "ORIGENES_PERMITIDOS", "https://frontend.agrodirecto.pe");

    @ParameterizedTest
    @ValueSource(strings = {"JWT_SECRET", "TOTP_CLAVE", "SMS_WEBHOOK_SECRET", "ORIGENES_PERMITIDOS"})
    void sinLaVariableNoArranca(String faltante) {
        Map<String, String> variables = new LinkedHashMap<>(VARIABLES);
        variables.remove(faltante);

        assertThatThrownBy(() -> arrancar(variables)).hasStackTraceContaining(faltante);
    }

    @Test
    void conTodasLasVariablesArranca() {
        try (ConfigurableApplicationContext contexto = arrancar(VARIABLES)) {
            org.assertj.core.api.Assertions.assertThat(contexto.isRunning()).isTrue();
        }
    }

        private static ConfigurableApplicationContext arrancar(Map<String, String> variables) {
        List<String> argumentos = new ArrayList<>(List.of(
                "--server.port=0",
                "--spring.task.scheduling.enabled=false",
                "--spring.datasource.url=jdbc:h2:mem:prodtest;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
                "--spring.datasource.username=sa",
                "--spring.datasource.password="));
        variables.forEach((nombre, valor) -> argumentos.add("--" + nombre + "=" + valor));

        return new SpringApplicationBuilder(AgrodirectoBackendApplication.class)
                .web(WebApplicationType.SERVLET)
                .profiles("prod")
                .run(argumentos.toArray(String[]::new));
    }
}