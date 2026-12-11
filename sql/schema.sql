DROP DATABASE IF EXISTS messenger;
CREATE DATABASE messenger;
USE messenger;

CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_users_username_len CHECK (CHAR_LENGTH(username) BETWEEN 3 AND 30),
    CONSTRAINT chk_users_password_len CHECK (CHAR_LENGTH(password) >= 4)
);

CREATE TABLE rooms (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(30) NOT NULL UNIQUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_rooms_name_len CHECK (CHAR_LENGTH(name) BETWEEN 2 AND 30),
    CONSTRAINT chk_rooms_name_lower CHECK (BINARY name = LOWER(name))
);

CREATE TABLE messages (
    id INT PRIMARY KEY AUTO_INCREMENT,
    sender_id INT NOT NULL,
    room_id INT NULL,
    receiver_id INT NULL,
    text VARCHAR(500) NOT NULL,
    sent_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_messages_sender
        FOREIGN KEY (sender_id) REFERENCES users(id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_messages_room
        FOREIGN KEY (room_id) REFERENCES rooms(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_messages_receiver
        FOREIGN KEY (receiver_id) REFERENCES users(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_messages_target CHECK ((room_id IS NULL) <> (receiver_id IS NULL)),
    CONSTRAINT chk_messages_text_not_empty CHECK (CHAR_LENGTH(TRIM(text)) > 0),
    CONSTRAINT chk_messages_no_self_pm CHECK (receiver_id IS NULL OR sender_id <> receiver_id)
);

INSERT INTO rooms (name) VALUES ('general');

DROP DATABASE IF EXISTS messenger_test;
CREATE DATABASE messenger_test;
USE messenger_test;

CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_users_username_len CHECK (CHAR_LENGTH(username) BETWEEN 3 AND 30),
    CONSTRAINT chk_users_password_len CHECK (CHAR_LENGTH(password) >= 4)
);

CREATE TABLE rooms (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(30) NOT NULL UNIQUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_rooms_name_len CHECK (CHAR_LENGTH(name) BETWEEN 2 AND 30),
    CONSTRAINT chk_rooms_name_lower CHECK (BINARY name = LOWER(name))
);

CREATE TABLE messages (
    id INT PRIMARY KEY AUTO_INCREMENT,
    sender_id INT NOT NULL,
    room_id INT NULL,
    receiver_id INT NULL,
    text VARCHAR(500) NOT NULL,
    sent_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_messages_sender
        FOREIGN KEY (sender_id) REFERENCES users(id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_messages_room
        FOREIGN KEY (room_id) REFERENCES rooms(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_messages_receiver
        FOREIGN KEY (receiver_id) REFERENCES users(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_messages_target CHECK ((room_id IS NULL) <> (receiver_id IS NULL)),
    CONSTRAINT chk_messages_text_not_empty CHECK (CHAR_LENGTH(TRIM(text)) > 0),
    CONSTRAINT chk_messages_no_self_pm CHECK (receiver_id IS NULL OR sender_id <> receiver_id)
);

INSERT INTO rooms (name) VALUES ('general');
