-- Create user_permissions table
CREATE TABLE IF NOT EXISTS user_permissions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create user_permission_list table for storing individual permissions
CREATE TABLE IF NOT EXISTS user_permission_list (
    user_permissions_id UUID NOT NULL,
    permission VARCHAR(50) NOT NULL,
    FOREIGN KEY (user_permissions_id) REFERENCES user_permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (user_permissions_id, permission)
);

-- Create index for faster lookups
CREATE INDEX idx_user_permissions_user_id ON user_permissions(user_id);
CREATE INDEX idx_user_permission_list_permissions_id ON user_permission_list(user_permissions_id);
