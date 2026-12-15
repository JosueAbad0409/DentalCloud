-- Ejecutar como propietario tras migrar. El rol LOGIN dental_api se crea antes
-- desde la consola de administración con su propia contraseña.
BEGIN;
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
COMMIT;
