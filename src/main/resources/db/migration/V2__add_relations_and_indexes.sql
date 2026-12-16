ALTER TABLE permission ADD CONSTRAINT fk_permission_user
    FOREIGN KEY (user_id) REFERENCES app_user(id);
ALTER TABLE permission ADD CONSTRAINT fk_permission_resource
    FOREIGN KEY (resource_id) REFERENCES resource(id);
CREATE INDEX idx_permission_user_action ON permission(user_id, action);
CREATE INDEX idx_permission_resource ON permission(resource_id);
