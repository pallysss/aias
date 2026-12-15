INSERT INTO users (username, email, full_name, role, status) VALUES ('alice.johnson', 'alice.johnson@aias.example', 'Alice Johnson', 'ROLE_ADMIN', 'ACTIVE') ON CONFLICT DO NOTHING;
INSERT INTO users (username, email, full_name, role, status) VALUES ('bob.smith', 'bob.smith@aias.example', 'Bob Smith', 'ROLE_MANAGER', 'ACTIVE') ON CONFLICT DO NOTHING;
INSERT INTO users (username, email, full_name, role, status) VALUES ('carla.mendes', 'carla.mendes@aias.example', 'Carla Mendes', 'ROLE_USER', 'ACTIVE') ON CONFLICT DO NOTHING;
INSERT INTO users (username, email, full_name, role, status) VALUES ('dewi.lestari', 'dewi.lestari@aias.example', 'Dewi Lestari', 'ROLE_USER', 'INACTIVE') ON CONFLICT DO NOTHING;
INSERT INTO users (username, email, full_name, role, status) VALUES ('eko.prasetyo', 'eko.prasetyo@aias.example', 'Eko Prasetyo', 'ROLE_MANAGER', 'SUSPENDED') ON CONFLICT DO NOTHING;
