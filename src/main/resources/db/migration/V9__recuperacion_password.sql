CREATE TABLE token_recuperacion_password (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id  BIGINT      NOT NULL,
    token_hash  VARCHAR(64) NOT NULL,
    expira_en   DATETIME    NOT NULL,
    creado_en   DATETIME    NOT NULL,
    CONSTRAINT uk_recuperacion_token UNIQUE (token_hash),
    CONSTRAINT fk_recuperacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE
);

CREATE INDEX idx_recuperacion_usuario ON token_recuperacion_password (usuario_id);
