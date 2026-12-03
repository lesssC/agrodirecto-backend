package pe.agrodirecto;

import java.util.Map;

/** Secretos TOTP de las cuentas demo, solo para las pruebas. Coinciden con los valores por defecto de application.properties. */
public final class SecretosDemoPrueba {

    public static final Map<String, String> SECRETOS = Map.of(
            "admin@agrodirecto.pe", "AGRODIRECTOADMINDEMO234567ABCDEF",
            "promotora@agrodirecto.pe", "AGRODIRECTOAGENTEDEMO234567ABCDE");

    private SecretosDemoPrueba() {
    }
}