-- User Accounts Table
CREATE TABLE IF NOT EXISTS user_accounts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- User Groups Table
CREATE TABLE IF NOT EXISTS user_groups (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Group Memberships Table
CREATE TABLE IF NOT EXISTS group_memberships (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    group_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_membership_user FOREIGN KEY (user_id) REFERENCES user_accounts(id) ON DELETE CASCADE,
    CONSTRAINT fk_membership_group FOREIGN KEY (group_id) REFERENCES user_groups(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_group (user_id, group_id)
);

-- Messages Table
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    message_type VARCHAR(20) NOT NULL, -- 'SINGLE' or 'GROUP'
    sender_name VARCHAR(100),
    recipient_phone VARCHAR(20),
    group_id BIGINT,
    content TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SENT',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_message_group FOREIGN KEY (group_id) REFERENCES user_groups(id) ON DELETE SET NULL
);

-- Deliveries Table
CREATE TABLE IF NOT EXISTS deliveries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    message_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    provider VARCHAR(40),
    provider_msg_id VARCHAR(120),
    status VARCHAR(16) NOT NULL DEFAULT 'QUEUED',
    error_reason VARCHAR(255),
    sent_at TIMESTAMP NULL,
    CONSTRAINT fk_delivery_message FOREIGN KEY (message_id) REFERENCES messages(id) ON DELETE CASCADE,
    CONSTRAINT fk_delivery_user FOREIGN KEY (user_id) REFERENCES user_accounts(id) ON DELETE CASCADE,
    INDEX idx_delivery_message (message_id),
    INDEX idx_delivery_user (user_id)
);

-- Insert Seed Groups
INSERT IGNORE INTO user_groups (name, description) VALUES
('Parents & Guardians', 'School and PTA reminders for parents'),
('Motorcycle Riders Club', 'Rides, routes, and safety alerts for bikers'),
('Study Buddies', 'Study sessions and assignment reminders'),
('Community Events', 'Town hall meetings and local meetups'),
('Emergency Alerts', 'Safety notices and emergency communications'),
('Sports & Fitness', 'Games, practices, and fitness activities');
