package pe.agrodirecto.usuarios.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecuperarPasswordRequest(
        @NotBlank @Email @Size(max = 160) String email) {
}
