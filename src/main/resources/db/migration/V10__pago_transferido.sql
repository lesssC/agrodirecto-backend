-- El pago al agricultor se hace fuera del sistema; aquí queda la constancia de cuándo se transfirió.
ALTER TABLE pago ADD COLUMN transferido_en DATETIME;