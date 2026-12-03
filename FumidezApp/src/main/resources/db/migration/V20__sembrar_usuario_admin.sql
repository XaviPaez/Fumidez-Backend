-- Siembra el usuario administrador inicial en instalaciones nuevas.
-- Correo: admin@fumidez.com / Contrasenia: 12345678 (BCrypt)
-- Se recomienda cambiar la contrasenia despues del primer ingreso.
INSERT INTO usuario (tipo, contrasenia, nombre, correo)
SELECT 'ADMIN', '$2b$12$vTC1fh/N0nF7eVDYy9mFFO3HhsRHNqqqKqXmGZ6b4cEqQBR//Q6Ky', 'Administrador', 'admin@fumidez.com'
WHERE NOT EXISTS (
    SELECT 1 FROM usuario WHERE correo = 'admin@fumidez.com'
);

