-- liquibase formatted sql
--
-- Brings a database of the released 2.1.0 to 2.1.1. These changes were first written in update_db_myluteceaccessrules-2.0.1-2.1.0.sql,
-- after 2.1.0 was built: a database already at 2.1.0 never runs a script whose target is 2.1.0 or below. The guards mark a change that is
-- already there as ran.
--

-- changeset myluteceaccessrules:update_db_myluteceaccessrules-2.1.0-2.1.1.sql-right-plugin-name
-- preconditions onFail:MARK_RAN onError:WARN
-- comment formerly update_db_myluteceaccessrules-2.0.1-2.1.0.sql-right-plugin-name
--
-- The admin right was installed with the former name of the SQL directory (accessrules) instead of the plugin name :
-- the back office menu hides the features of the plugins that are not deployed (lutece-core LUT-36134), the feature
-- disappeared from it. Data correction only : no right is given here.
--
UPDATE core_admin_right SET plugin_name = 'myluteceaccessrules' WHERE id_right = 'ACCESSRULES_MANAGEMENT' AND plugin_name = 'accessrules';

-- changeset myluteceaccessrules:update_db_myluteceaccessrules-2.1.0-2.1.1.sql-right-level
-- preconditions onFail:MARK_RAN onError:WARN
-- comment formerly update_db_myluteceaccessrules-2.0.1-2.1.0.sql-right-level
--
-- The installation script gave the right level 1 (functional administrator) while the descriptor declares level 0
-- (technical administrator), the level of the last v7 release (1.0.4) descriptor. The stricter level 0 is kept : the
-- update only makes the right stricter, it never lowers the requirement of an existing site. Data correction only on
-- the level of that right : no right is given here.
--
UPDATE core_admin_right SET level_right = 0 WHERE id_right = 'ACCESSRULES_MANAGEMENT' AND level_right = 1;
