-- liquibase formatted sql
-- changeset broadcastproxy:init_core_broadcastproxy.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM core_admin_right WHERE id_right='BROADCASTPROXY_MANAGEMENT'

--
-- Data for table core_admin_right
--
DELETE FROM core_admin_right WHERE id_right = 'BROADCASTPROXY_MANAGEMENT';
INSERT INTO core_admin_right (id_right,name,level_right,admin_url,description,is_updatable,plugin_name,id_feature_group,icon_url,documentation_url, id_order ) VALUES 
('BROADCASTPROXY_MANAGEMENT','broadcastproxy.adminFeature.ManageBroadcastProxy.name',1,'jsp/admin/plugins/broadcastproxy/ManageBroadcastProxy.jsp','broadcastproxy.adminFeature.ManageBroadcastProxy.description',0,'broadcastproxy',NULL,'ti ti-plug-connected',NULL,4);


--
-- Data for table core_user_right
--
DELETE FROM core_user_right WHERE id_right = 'BROADCASTPROXY_MANAGEMENT';
INSERT INTO core_user_right (id_right,id_user) VALUES ('BROADCASTPROXY_MANAGEMENT',1);

--
-- add site property (as datastore key)
--
INSERT INTO core_datastore (entity_key, entity_value) VALUES ('broadcastproxy.site_property.mydashboard.feedtypes', 'ALERT,NEWSLETTER');

--
-- Data for table core_admin_right
--
DELETE FROM core_admin_right WHERE id_right = 'BROADCASTPROXY_MANAGEMENT_NEWSLETTERS';
INSERT INTO core_admin_right (id_right,name,level_right,admin_url,description,is_updatable,plugin_name,id_feature_group,icon_url,documentation_url, id_order ) VALUES 
('BROADCASTPROXY_MANAGEMENT_NEWSLETTERS','broadcastproxy.adminFeature.ManageSubscription.name',1,'jsp/admin/plugins/broadcastproxy/ManageSubscriptionLinks.jsp','broadcastproxy.adminFeature.ManageSubscription.description',0,'broadcastproxy',NULL,'ti ti-mail',NULL,4);


--
-- Data for table core_user_right
--
DELETE FROM core_user_right WHERE id_right = 'BROADCASTPROXY_MANAGEMENT_NEWSLETTERS';
INSERT INTO core_user_right (id_right,id_user) VALUES ('BROADCASTPROXY_MANAGEMENT_NEWSLETTERS',1);

-- changeset broadcastproxy:init_core_broadcastproxy.sql-settings
-- preconditions onFail:MARK_RAN onError:WARN
--
-- Idempotent settings, in a changeset of their own without precondition: a site upgraded from 2.1.5, whose SQL had no
-- Liquibase header, has no recorded version of the plugin, so its takeover installs the plugin as new and marks the
-- first block of this file as ran (its rights exist): the upgrade script 2.1.5-3.0.0 never runs there, these
-- statements do.
-- cache status (v7 shipped WEB-INF/conf/caches.dat: enabled, 300 s), added only when missing
--
INSERT INTO core_datastore (entity_key, entity_value) SELECT 'core.cache.status.broadcastCacheService.enabled', '1' FROM core_datastore WHERE entity_key = 'core.cache.status.broadcastCacheService.enabled' HAVING COUNT(*) = 0;
INSERT INTO core_datastore (entity_key, entity_value) SELECT 'core.cache.status.broadcastCacheService.timeToLiveSeconds', '300' FROM core_datastore WHERE entity_key = 'core.cache.status.broadcastCacheService.timeToLiveSeconds' HAVING COUNT(*) = 0;

--
-- Icons of the admin features (Tabler), set only where none is set
--
UPDATE core_admin_right SET icon_url = 'ti ti-plug-connected' WHERE id_right = 'BROADCASTPROXY_MANAGEMENT' AND icon_url IS NULL;
UPDATE core_admin_right SET icon_url = 'ti ti-mail' WHERE id_right = 'BROADCASTPROXY_MANAGEMENT_NEWSLETTERS' AND icon_url IS NULL;
