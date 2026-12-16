INSERT INTO app_user (username, salt, password_hash) VALUES
('alice', 's4lt_alice', 'e723c99012295153f1d2fc5f95e22a674900f0ce4c9f288253e4bcbcb7fe9c9a'),
('bob', 'b0b_s4lt', '7ec1d3b142fdc59c5821a0215bf24d75242e8f5b7820776802d9c3ff0566eca9');

INSERT INTO resource (resource_path, max_volume) VALUES
('A', 100), ('A.B', 50), ('A.B.C', 20), ('A.D', 80), ('X', 10), ('X.Y', 5);

INSERT INTO permission (user_id, resource_id, action)
SELECT u.id, r.id, p.action
FROM (VALUES
    ('alice', 'A', 'read'), ('alice', 'A', 'write'),
    ('alice', 'A.B.C', 'execute'), ('alice', 'X', 'read'),
    ('bob', 'A.D', 'read'), ('bob', 'X.Y', 'read'),
    ('bob', 'X.Y', 'write'), ('bob', 'X.Y', 'execute')
) AS p(username, resource_path, action)
JOIN app_user u ON u.username = p.username
JOIN resource r ON r.resource_path = p.resource_path;
