ALTER TABLE `setting` ADD `app_feature` VARCHAR(355) NULL DEFAULT NULL AFTER `ad_not_load_credit`;
ALTER TABLE `app_setting` ADD `block_country` TINYINT(1) NOT NULL DEFAULT '0' AFTER `game_coin`;

UPDATE `setting` SET `app_feature` = 'h_ofr,s_in' WHERE `setting`.`id` = 1;