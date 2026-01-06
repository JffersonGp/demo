-- Datos de inicialización para desarrollo con H2
-- Usuario de prueba (password: "123456" encriptada con BCrypt)
-- Hash válido para 123456: $2a$10$xDBKjJ3rdKkjhxY4RHVNFu.vrkyTgSXeLCOl0gu4E0/Y8V7l2WE2a
INSERT INTO users (id, username, email, password) VALUES
('550e8400-e29b-41d4-a716-446655440000', 'admin', 'admin@test.com', '$2a$10$xDBKjJ3rdKkjhxY4RHVNFu.vrkyTgSXeLCOl0gu4E0/Y8V7l2WE2a');

INSERT INTO users (id, username, email, password) VALUES
('550e8400-e29b-41d4-a716-446655440999', 'demo', 'demo@test.com', '$2a$10$xDBKjJ3rdKkjhxY4RHVNFu.vrkyTgSXeLCOl0gu4E0/Y8V7l2WE2a');

-- Proyecto de prueba
INSERT INTO projects (id, owner_id, name, status, deleted) VALUES
('550e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440000', 'Proyecto de Prueba', 'DRAFT', false);

INSERT INTO projects (id, owner_id, name, status, deleted) VALUES
('550e8400-e29b-41d4-a716-446655440101', '550e8400-e29b-41d4-a716-446655440999', 'Mi Primer Proyecto', 'DRAFT', false);

-- Tareas de prueba
INSERT INTO tasks (id, project_id, title, completed, deleted) VALUES
('550e8400-e29b-41d4-a716-446655440002', '550e8400-e29b-41d4-a716-446655440001', 'Configurar ambiente de desarrollo', false, false);

INSERT INTO tasks (id, project_id, title, completed, deleted) VALUES
('550e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440001', 'Implementar casos de uso', false, false);

INSERT INTO tasks (id, project_id, title, completed, deleted) VALUES
('550e8400-e29b-41d4-a716-446655440004', '550e8400-e29b-41d4-a716-446655440101', 'Revisar documentación', false, false);
