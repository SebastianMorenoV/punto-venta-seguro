-- Ejecutar una sola vez sobre instalaciones que ya tengan la tabla pagos.
-- Reduce los PAN heredados a sus ultimos cuatro digitos y elimina los CVV existentes.
UPDATE pagos
SET numero_tarjeta = CASE
    WHEN CHAR_LENGTH(TRIM(numero_tarjeta)) = 0 THEN NULL
    WHEN CHAR_LENGTH(REGEXP_REPLACE(numero_tarjeta, '[^0-9]', '')) = 0 THEN '****'
    ELSE CONCAT(
        '****-****-****-',
        RIGHT(REGEXP_REPLACE(numero_tarjeta, '[^0-9]', ''), 4)
    )
END
WHERE numero_tarjeta IS NOT NULL;

ALTER TABLE pagos DROP COLUMN cvv;
