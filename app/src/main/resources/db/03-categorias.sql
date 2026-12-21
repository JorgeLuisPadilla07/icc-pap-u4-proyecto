INSERT INTO categoria(nombre)
VALUES ('Papelería'), ('Oficina'), ('Accesorios')
ON CONFLICT (nombre) DO NOTHING;