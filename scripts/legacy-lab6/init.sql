DROP TABLE IF EXISTS permission;
DROP TABLE IF EXISTS resource;
DROP TABLE IF EXISTS app_user;

CREATE TABLE app_user (
    login VARCHAR(64) PRIMARY KEY,
    salt VARCHAR(128) NOT NULL,
    password_hash CHAR(64) NOT NULL
);

CREATE TABLE resource (
    resource_path VARCHAR(256) PRIMARY KEY,
    max_volume INTEGER NOT NULL CHECK (max_volume >= 0)
);

CREATE TABLE permission (
    login VARCHAR(64) NOT NULL,
    resource_path VARCHAR(256) NOT NULL,
    action VARCHAR(16) NOT NULL CHECK (action IN ('read', 'write', 'execute')),
    PRIMARY KEY (login, resource_path, action),
    CONSTRAINT fk_permission_user FOREIGN KEY (login) REFERENCES app_user(login),
    CONSTRAINT fk_permission_resource FOREIGN KEY (resource_path) REFERENCES resource(resource_path)
);
