-- Script de inicialización para la base de datos PostgreSQL
-- Este script crea las tablas y datos de prueba

-- Crear tablas si no existen
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS projects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id UUID NOT NULL,
    name VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    deleted BOOLEAN NOT NULL DEFAULT false,
    FOREIGN KEY (owner_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT false,
    deleted BOOLEAN NOT NULL DEFAULT false,
    FOREIGN KEY (project_id) REFERENCES projects(id)
);

-- Datos de prueba
-- Usuario de prueba (password: "123456" encriptada con BCrypt)
INSERT INTO users (id, username, email, password) VALUES
('550e8400-e29b-41d4-a716-446655440000', 'admin', 'admin@test.com', '$2b$12$f6Oc7BOXTCXcmXx9Bxhieu3P77u4tcwQORO0RNx00CNIbBZACp.Z6')
ON CONFLICT (username) DO NOTHING;

-- Proyecto de prueba
INSERT INTO projects (id, owner_id, name, status, deleted) VALUES
('550e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440000', 'Proyecto de Prueba', 'DRAFT', false)
ON CONFLICT (id) DO NOTHING;

-- Tareas de prueba
INSERT INTO tasks (id, project_id, title, completed, deleted) VALUES
('550e8400-e29b-41d4-a716-446655440002', '550e8400-e29b-41d4-a716-446655440001', 'Tarea de prueba 1', false, false),
('550e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440001', 'Tarea de prueba 2', false, false)
ON CONFLICT (id) DO NOTHING;
