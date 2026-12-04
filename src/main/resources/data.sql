-- Inserción de categorías iniciales compatibles con MySQL 8
-- Se usa INSERT IGNORE para prevenir errores por violación de unicidad (UK) al reiniciar la aplicación con ddl-auto: update
ALTER TABLE users MODIFY COLUMN role VARCHAR(20) NOT NULL;

INSERT IGNORE INTO categories (name, description) VALUES ('Trabajo', 'Proyectos laborales y entregables');
INSERT IGNORE INTO categories (name, description) VALUES ('Personal', 'Tareas del hogar y vida personal');
INSERT IGNORE INTO categories (name, description) VALUES ('Estudio', 'Cursos, lecturas y prácticas');
