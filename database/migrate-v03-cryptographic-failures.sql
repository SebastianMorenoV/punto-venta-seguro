-- Ejecutar una sola vez sobre instalaciones que ya tengan la tabla pagos.
-- Reduce los PAN heredados a sus ultimos cuatro digitos y elimina los CVV existentes.
UPDATE pagos
SET numero_tarjeta = CASE
    WHEN TRIM(numero_tarjeta) = '' THEN NULL
    WHEN REGEXP_REPLACE(numero_tarjeta, '[^0-9]', '') = '' THEN '****'
    ELSE CONCAT(
        '****-****-****-',
        RIGHT(REGEXP_REPLACE(numero_tarjeta, '[^0-9]', ''), 4)
    )
END
WHERE numero_tarjeta IS NOT NULL;

ALTER TABLE pagos DROP COLUMN cvv;
