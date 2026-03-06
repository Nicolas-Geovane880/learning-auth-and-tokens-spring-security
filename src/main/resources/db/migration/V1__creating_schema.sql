CREATE TABLE IF NOT EXISTS `person` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR (255) NOT NULL,
    `last_name` VARCHAR (255),
    `email` VARCHAR (255) NOT NULL,
    `age` INT,

    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_person_email` (`email`)
);

CREATE TABLE IF NOT EXISTS `users` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `person_id` BIGINT NOT NULL,
    `email` VARCHAR (255) NOT NULL,
    `password` VARCHAR (255) NOT NULL,
    `account_non_expired` TINYINT(1) NOT NULL DEFAULT 1,
    `account_non_locked` TINYINT(1) NOT NULL DEFAULT 1,
    `enabled` TINYINT(1) NOT NULL DEFAULT 1,
    `credentials_non_expired` TINYINT(1) NOT NULL DEFAULT 1,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (`id`),
    CONSTRAINT `fk_person_id` FOREIGN KEY (`person_id`) REFERENCES `person` (`id`),
    UNIQUE KEY `uk_user_email` (`email`)
);

CREATE TABLE IF NOT EXISTS `role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `description` VARCHAR (255) NOT NULL,

    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_description` (`description`)
);

CREATE TABLE IF NOT EXISTS `user_role` (
    `id_user` BIGINT NOT NULL,
    `id_role` BIGINT NOT NULL,

    PRIMARY KEY (`id_user`, `id_role`),

    CONSTRAINT `fk_user_id` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`),
    CONSTRAINT `fk_role_id` FOREIGN KEY (`id_role`) REFERENCES `role` (`id`)
);
