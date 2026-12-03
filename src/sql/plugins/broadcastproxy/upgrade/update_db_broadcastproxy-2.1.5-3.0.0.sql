-- liquibase formatted sql
-- changeset broadcastproxy:update_db_broadcastproxy-2.1.5-3.0.0.sql
-- preconditions onFail:MARK_RAN onError:WARN
--
-- v7 shipped WEB-INF/conf/caches.dat (cache enabled, 300 s): v8 reads the status of the cache from the datastore only.
-- The keys are added only when missing, so the value a site chose is kept.
--
INSERT INTO core_datastore (entity_key, entity_value) SELECT 'core.cache.status.broadcastCacheService.enabled', '1' FROM core_datastore WHERE entity_key = 'core.cache.status.broadcastCacheService.enabled' HAVING COUNT(*) = 0;
INSERT INTO core_datastore (entity_key, entity_value) SELECT 'core.cache.status.broadcastCacheService.timeToLiveSeconds', '300' FROM core_datastore WHERE entity_key = 'core.cache.status.broadcastCacheService.timeToLiveSeconds' HAVING COUNT(*) = 0;

--
-- Icons of the admin features (Tabler)
--
UPDATE core_admin_right SET icon_url = 'ti ti-plug-connected' WHERE id_right = 'BROADCASTPROXY_MANAGEMENT' AND icon_url IS NULL;
UPDATE core_admin_right SET icon_url = 'ti ti-mail' WHERE id_right = 'BROADCASTPROXY_MANAGEMENT_NEWSLETTERS' AND icon_url IS NULL;
