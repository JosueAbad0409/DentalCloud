SET LOCAL search_path=dental,extensions,public;
CREATE TABLE especialidades (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 nombre text NOT NULL CHECK (length(nombre) BETWEEN 1 AND 250 AND nombre=btrim(nombre)),
 activo boolean NOT NULL DEFAULT true,
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX especialidad_nombre ON especialidades(lower(nombre));
CREATE TRIGGER actualizar BEFORE UPDATE ON especialidades FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON especialidades FOR EACH ROW EXECUTE FUNCTION auditar();

-- Conservar el texto original y todos los identificadores clínicos anteriores.
ALTER TABLE doctores ADD COLUMN especialidad_id uuid REFERENCES especialidades,
 ALTER COLUMN especialidad DROP NOT NULL;
CREATE TEMP TABLE catalogo_previo ON COMMIT DROP AS
 SELECT id, CASE lower(etiqueta)
 WHEN 'implantólogo' THEN 'Implantología'
 WHEN 'rehabilitadora oral' THEN 'Rehabilitación oral'
 ELSE coalesce(nullif(etiqueta,''),'Por definir') END nombre
 FROM (SELECT id,btrim(regexp_replace(especialidad,'[[:space:]]+',' ','g')) etiqueta FROM doctores) d;
INSERT INTO especialidades(nombre) SELECT min(nombre) FROM catalogo_previo GROUP BY lower(nombre);
UPDATE doctores d SET especialidad_id=e.id FROM catalogo_previo p
 JOIN especialidades e ON lower(e.nombre)=lower(p.nombre) WHERE d.id=p.id;
ALTER TABLE doctores ALTER COLUMN especialidad_id SET NOT NULL;
CREATE INDEX doctores_especialidad ON doctores(especialidad_id);
-- Mantener deshabilitadas las cuentas cuyo perfil ya estaba desactivado.
UPDATE usuarios u SET activo=false FROM doctores d WHERE d.id=u.doctor_id AND NOT d.activo AND u.activo;
UPDATE doctores d SET nombre=u.nombre,email=u.email,activo=u.activo FROM usuarios u WHERE d.id=u.doctor_id;

-- Los ejemplos de V2 sin actividad no son personal de la clínica.
ALTER TABLE doctores ADD COLUMN ejemplo boolean NOT NULL DEFAULT false;
UPDATE doctores d SET ejemplo=true
 WHERE (nombre,especialidad) IN (('Dr. Sebastián Cáceres','Implantólogo'),('Dra. Cristina Luna','Rehabilitadora Oral'))
 AND email IS NULL AND telefono IS NULL
 AND NOT EXISTS(SELECT 1 FROM usuarios WHERE doctor_id=d.id)
 AND NOT EXISTS(SELECT 1 FROM citas WHERE doctor_id=d.id)
 AND NOT EXISTS(SELECT 1 FROM consultas WHERE doctor_id=d.id);
