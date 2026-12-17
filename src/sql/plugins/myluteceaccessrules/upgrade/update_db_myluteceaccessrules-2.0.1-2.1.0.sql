-- liquibase formatted sql

-- changeset myluteceaccessrules:update_db_myluteceaccessrules-2.0.1-2.1.0.sql-right-plugin-name
-- preconditions onFail:MARK_RAN onError:WARN
--
-- The admin right was installed with the former name of the SQL directory (accessrules) instead of the plugin name :
-- the back office menu hides the features of the plugins that are not deployed (lutece-core LUT-36134), the feature
-- disappeared from it. Data correction only : no right is given here.
--
UPDATE core_admin_right SET plugin_name = 'myluteceaccessrules' WHERE id_right = 'ACCESSRULES_MANAGEMENT' AND plugin_name = 'accessrules';
