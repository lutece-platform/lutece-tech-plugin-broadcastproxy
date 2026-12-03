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

-- changeset broadcastproxy:update_db_broadcastproxy-2.1.5-3.0.0.sql-rev1
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:2 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = database() AND table_name IN ( 'core_file', 'broadcastproxy_subscription_link' )
-- comment The pictograms of the subscriptions are public images of lutece-core (/image?resource_type=public_image_resource), served,
-- comment and removed, only when their file has the origin publicImageFileStoreProvider (core 8.1). The pictograms stored in V7 have
-- comment no origin (files stored before core 7.0.7) or the origin defaultDatabaseFileStoreProvider, and were replaced by the default
-- comment image: the files referenced by a subscription link are reclassified, by reference only. Same model as
-- comment update_db_genericattributes-3.1.0-3.2.0.sql. Run again, it changes nothing.
UPDATE core_file SET origin = 'publicImageFileStoreProvider'
WHERE ( origin = 'defaultDatabaseFileStoreProvider' OR origin IS NULL )
  AND CONCAT( id_file, '' ) IN ( SELECT pictogramme FROM broadcastproxy_subscription_link WHERE pictogramme IS NOT NULL );
