package pe.agrodirecto.usuarios.repositorio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.agrodirecto.usuarios.dominio.TokenRecuperacionPassword;

public interface TokenRecuperacionPasswordRepository extends JpaRepository<TokenRecuperacionPassword, Long> {

    Optional<TokenRecuperacionPassword> findByTokenHash(String tokenHash);

    void deleteByUsuarioId(Long usuarioId);
}
