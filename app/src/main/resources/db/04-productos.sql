INSERT INTO producto(codigo, nombre, precio, stock, categoria_id)
SELECT v.codigo, v.nombre, v.precio, v.stock, c.id
FROM (VALUES
    ('P001', 'Cuaderno', 3.50, 20, 'Papelería'),
    ('P002', 'Lápiz', 0.75, 40, 'Papelería'),
    ('P003', 'Archivador', 4.20, 12, 'Oficina')
) AS v(codigo, nombre, precio, stock, categoria)
JOIN categoria c ON c.nombre = v.categoria
ON CONFLICT (codigo) DO NOTHING;