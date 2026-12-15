-- El rol de ejecución se crea una sola vez en Supabase, en Database > Roles.
-- Flyway aplica los permisos y conserva su propio historial.
DO $check_role$
BEGIN
 IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname='dental_api' AND rolcanlogin
 AND NOT rolsuper AND NOT rolbypassrls AND NOT rolcreaterole AND NOT rolcreatedb)
 OR current_user = 'dental_api' THEN
 RAISE EXCEPTION 'Configura dental_api como rol de acceso limitado y una cuenta de migración independiente';
 END IF;
END $check_role$;

REVOKE ALL ON SCHEMA dental FROM PUBLIC;
REVOKE ALL ON ALL TABLES IN SCHEMA dental FROM PUBLIC;
REVOKE EXECUTE ON ALL FUNCTIONS IN SCHEMA dental FROM PUBLIC;
GRANT USAGE ON SCHEMA dental, extensions TO dental_api;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA dental TO dental_api;
REVOKE ALL ON dental.flyway_schema_history FROM dental_api;
REVOKE INSERT, UPDATE, DELETE ON dental.registro_auditoria FROM dental_api;
REVOKE DELETE ON dental.facturas, dental.detalles_factura, dental.pagos,
 dental.consultas, dental.pacientes, dental.citas, dental.usuarios, dental.odontogramas,
 dental.odontograma_dientes, dental.odontograma_superficies, dental.consentimientos_pacientes FROM dental_api;
REVOKE UPDATE ON dental.detalles_factura, dental.pagos, dental.odontogramas,
 dental.odontograma_dientes, dental.odontograma_superficies, dental.consentimientos_pacientes FROM dental_api;
GRANT EXECUTE ON FUNCTION dental.siguiente(text) TO dental_api;
REVOKE DELETE ON dental.especialidades FROM dental_api;
