-- -----------------------------------------------------
-- Alter Table `additional_attribute`
-- -----------------------------------------------------

ALTER TABLE `SEBScreenProctoring`.`additional_attribute`
    CHANGE COLUMN `value` `value` VARCHAR(4000) NULL DEFAULT NULL;