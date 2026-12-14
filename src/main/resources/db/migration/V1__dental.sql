CREATE SCHEMA IF NOT EXISTS dental;
REVOKE ALL ON SCHEMA dental FROM PUBLIC;
CREATE SCHEMA IF NOT EXISTS extensions;
CREATE EXTENSION IF NOT EXISTS pgcrypto WITH SCHEMA extensions;
CREATE EXTENSION IF NOT EXISTS citext WITH SCHEMA extensions;
CREATE EXTENSION IF NOT EXISTS btree_gist WITH SCHEMA extensions;
SET LOCAL search_path=dental,extensions,public;
CREATE TYPE rol_usuario AS ENUM ('admin','doctor','recepcion');
CREATE TYPE estado_cita AS ENUM ('agendada','confirmada','en_espera','en_consulta','atendida','cancelada','no_asistio');
CREATE TYPE estado_factura AS ENUM ('pendiente','parcial','cobrada','anulada');
CREATE TYPE estado_dental AS ENUM ('sano','caries','obturacion','sellante','corona','implante','ausente','extraccion_indicada','endodoncia','fractura','puente','protesis');
CREATE TYPE metodo_pago AS ENUM ('efectivo','tarjeta','transferencia');
CREATE TABLE secuenciales (prefijo text, anio int, valor int NOT NULL, PRIMARY KEY(prefijo,anio));
CREATE FUNCTION siguiente(p text) RETURNS text LANGUAGE plpgsql AS $$
DECLARE y int:=extract(year from now() at time zone 'America/Guayaquil'); n text;
BEGIN
 INSERT INTO secuenciales VALUES(p,y,1) ON CONFLICT(prefijo,anio) DO UPDATE SET valor=secuenciales.valor+1 RETURNING valor::text INTO n;
 RETURN p||'-'||y||'-'||lpad(n,greatest(4,length(n)),'0');
END $$;
CREATE FUNCTION actualizar() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN NEW.actualizado_el=clock_timestamp(); RETURN NEW; END $$;

CREATE TABLE configuracion_clinica (
 id integer PRIMARY KEY CHECK(id=1),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 nombre text NOT NULL, ruc text NOT NULL CHECK(ruc SIMILAR TO '[0-9]{10}001'),
 porcentaje_impuesto numeric(5,2) NOT NULL CHECK(porcentaje_impuesto BETWEEN 0 AND 100),
 moneda text NOT NULL DEFAULT 'USD' CHECK(moneda='USD'), ciudad text NOT NULL, pais text DEFAULT 'Ecuador', telefono text, direccion text, email text
);
CREATE TRIGGER actualizar BEFORE UPDATE ON configuracion_clinica FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE TABLE horarios_atencion (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 dia int UNIQUE NOT NULL CHECK(dia BETWEEN 1 AND 7), apertura time NOT NULL, cierre time NOT NULL CHECK(cierre>apertura)
);
CREATE TRIGGER actualizar BEFORE UPDATE ON horarios_atencion FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE TABLE doctores (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 nombre text NOT NULL, especialidad text NOT NULL, color text NOT NULL, telefono text, email citext, activo boolean NOT NULL DEFAULT true
);
CREATE TRIGGER actualizar BEFORE UPDATE ON doctores FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE TABLE usuarios (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 email citext NOT NULL UNIQUE, nombre text NOT NULL, hash_contrasena text NOT NULL, rol rol_usuario NOT NULL,
 doctor_id uuid UNIQUE REFERENCES doctores, activo boolean NOT NULL DEFAULT true, intentos_fallidos int NOT NULL DEFAULT 0, bloqueado_hasta timestamptz,
 CHECK((rol='doctor')=(doctor_id IS NOT NULL))
);
CREATE TRIGGER actualizar BEFORE UPDATE ON usuarios FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON usuarios(doctor_id);
CREATE TABLE tokens_sesion (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 usuario_id uuid NOT NULL REFERENCES usuarios, hash_token text UNIQUE NOT NULL, agente_usuario text, direccion_ip inet, expira_el timestamptz NOT NULL, revocado_el timestamptz
);
CREATE TRIGGER actualizar BEFORE UPDATE ON tokens_sesion FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON tokens_sesion(usuario_id);
CREATE TABLE recuperacion_contrasenas (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 usuario_id uuid NOT NULL REFERENCES usuarios, hash_codigo text NOT NULL, intentos int NOT NULL DEFAULT 0, expira_el timestamptz NOT NULL, verificado_el timestamptz, hash_permiso text UNIQUE, usado_el timestamptz
);
CREATE TRIGGER actualizar BEFORE UPDATE ON recuperacion_contrasenas FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON recuperacion_contrasenas(usuario_id);
CREATE TABLE pacientes (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 numero_expediente text NOT NULL DEFAULT siguiente('EXP'), tipo_identificacion text NOT NULL CHECK(tipo_identificacion IN ('cedula','ruc','pasaporte')),
 numero_identificacion text NOT NULL, nombres text NOT NULL, apellidos text NOT NULL, fecha_nacimiento date NOT NULL, sexo text, telefono text, email citext, direccion text,
 contacto_emergencia jsonb, anamnesis jsonb, estado text NOT NULL DEFAULT 'activo' CHECK(estado IN ('activo','inactivo')), eliminado_el timestamptz
);
CREATE TRIGGER actualizar BEFORE UPDATE ON pacientes FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE UNIQUE INDEX expediente_activo ON pacientes(numero_expediente) WHERE eliminado_el IS NULL;
CREATE UNIQUE INDEX documento_activo ON pacientes(tipo_identificacion,numero_identificacion) WHERE eliminado_el IS NULL;
CREATE TABLE citas (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 paciente_id uuid NOT NULL REFERENCES pacientes, doctor_id uuid NOT NULL REFERENCES doctores, inicia_el timestamptz NOT NULL, termina_el timestamptz NOT NULL, duracion_minutos int NOT NULL CHECK(duracion_minutos IN (15,30,45,60,90)),
 motivo text, notas text, estado estado_cita NOT NULL DEFAULT 'agendada',
 CHECK(termina_el>inicia_el AND termina_el=inicia_el+duracion_minutos*interval '1 minute'),
 EXCLUDE USING gist (doctor_id WITH =, tstzrange(inicia_el,termina_el,'[)') WITH &&) WHERE (estado <> 'cancelada')
);
CREATE TRIGGER actualizar BEFORE UPDATE ON citas FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON citas(paciente_id);
CREATE INDEX ON citas(doctor_id);
CREATE TABLE codigos_cie10 (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 codigo text UNIQUE NOT NULL, descripcion text NOT NULL
);
CREATE TRIGGER actualizar BEFORE UPDATE ON codigos_cie10 FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE TABLE categorias_tratamiento (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 nombre text UNIQUE NOT NULL
);
CREATE TRIGGER actualizar BEFORE UPDATE ON categorias_tratamiento FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE TABLE tratamientos (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 categoria_id uuid NOT NULL REFERENCES categorias_tratamiento, codigo text UNIQUE NOT NULL, nombre text NOT NULL, precio numeric(12,2) NOT NULL CHECK(precio>=0), activo boolean NOT NULL DEFAULT true, eliminado_el timestamptz
);
CREATE TRIGGER actualizar BEFORE UPDATE ON tratamientos FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON tratamientos(categoria_id);
CREATE TABLE consultas (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 paciente_id uuid NOT NULL REFERENCES pacientes, doctor_id uuid NOT NULL REFERENCES doctores, cita_id uuid UNIQUE REFERENCES citas, fecha timestamptz NOT NULL DEFAULT now(), motivo text, diagnostico text, cie10 text REFERENCES codigos_cie10(codigo), notas text, receta text, estado text NOT NULL DEFAULT 'finalizada', eliminado_el timestamptz
);
CREATE TRIGGER actualizar BEFORE UPDATE ON consultas FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON consultas(paciente_id);
CREATE INDEX ON consultas(doctor_id);
CREATE INDEX ON consultas(cita_id);
CREATE TABLE procedimientos_consulta (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 consulta_id uuid NOT NULL REFERENCES consultas ON DELETE CASCADE, tratamiento_id uuid REFERENCES tratamientos, descripcion text, pieza int,
 cantidad int NOT NULL CHECK(cantidad>0), precio_unitario numeric(12,2) NOT NULL CHECK(precio_unitario>=0),
 porcentaje_descuento numeric(5,2) NOT NULL DEFAULT 0 CHECK(porcentaje_descuento BETWEEN 0 AND 100),
 total_linea numeric(16,2) GENERATED ALWAYS AS (cantidad*precio_unitario*(1-porcentaje_descuento/100)) STORED,
 CHECK(tratamiento_id IS NOT NULL OR length(trim(coalesce(descripcion,'')))>0)
);
CREATE TRIGGER actualizar BEFORE UPDATE ON procedimientos_consulta FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON procedimientos_consulta(consulta_id);
CREATE INDEX ON procedimientos_consulta(tratamiento_id);
CREATE TABLE odontogramas (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 paciente_id uuid NOT NULL REFERENCES pacientes, consulta_id uuid REFERENCES consultas, version int NOT NULL, denticion text NOT NULL CHECK(denticion IN ('adulto','infantil')), observaciones text, UNIQUE(paciente_id,version)
);
CREATE TRIGGER actualizar BEFORE UPDATE ON odontogramas FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON odontogramas(paciente_id);
CREATE INDEX ON odontogramas(consulta_id);
CREATE TABLE odontograma_dientes (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 odontograma_id uuid NOT NULL REFERENCES odontogramas, pieza int NOT NULL, estado estado_dental NOT NULL, notas text, UNIQUE(odontograma_id,pieza)
);
CREATE TRIGGER actualizar BEFORE UPDATE ON odontograma_dientes FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON odontograma_dientes(odontograma_id);
CREATE TABLE odontograma_superficies (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 diente_id uuid NOT NULL REFERENCES odontograma_dientes, superficie text NOT NULL CHECK(superficie IN ('vestibular','lingual','mesial','distal','oclusal')), estado estado_dental NOT NULL, UNIQUE(diente_id,superficie)
);
CREATE TRIGGER actualizar BEFORE UPDATE ON odontograma_superficies FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON odontograma_superficies(diente_id);
CREATE TABLE planes_tratamiento (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 paciente_id uuid NOT NULL REFERENCES pacientes, nombre text NOT NULL, notas text, estado text NOT NULL DEFAULT 'pendiente', aprobado_el timestamptz
);
CREATE TRIGGER actualizar BEFORE UPDATE ON planes_tratamiento FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON planes_tratamiento(paciente_id);
CREATE TABLE items_plan (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 plan_id uuid NOT NULL REFERENCES planes_tratamiento ON DELETE CASCADE, estado text NOT NULL DEFAULT 'pendiente', tratamiento_id uuid REFERENCES tratamientos, descripcion text, pieza int,
 cantidad int NOT NULL CHECK(cantidad>0), precio_unitario numeric(12,2) NOT NULL CHECK(precio_unitario>=0),
 porcentaje_descuento numeric(5,2) NOT NULL DEFAULT 0 CHECK(porcentaje_descuento BETWEEN 0 AND 100),
 total_linea numeric(16,2) GENERATED ALWAYS AS (cantidad*precio_unitario*(1-porcentaje_descuento/100)) STORED,
 CHECK(tratamiento_id IS NOT NULL OR length(trim(coalesce(descripcion,'')))>0)
);
CREATE TRIGGER actualizar BEFORE UPDATE ON items_plan FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON items_plan(plan_id);
CREATE INDEX ON items_plan(tratamiento_id);
CREATE TABLE facturas (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 paciente_id uuid NOT NULL REFERENCES pacientes, consulta_id uuid UNIQUE REFERENCES consultas, numero_factura text UNIQUE NOT NULL DEFAULT siguiente('FAC'), fecha timestamptz NOT NULL DEFAULT now(),
 subtotal numeric(16,2) NOT NULL, porcentaje_impuesto numeric(5,2) NOT NULL, impuesto numeric(16,2) NOT NULL, total numeric(16,2) NOT NULL CHECK(total=subtotal+impuesto),
 monto_pagado numeric(16,2) NOT NULL DEFAULT 0 CHECK(monto_pagado BETWEEN 0 AND total),
 saldo numeric(16,2) GENERATED ALWAYS AS (GREATEST(0,total-monto_pagado)) STORED,
 estado estado_factura NOT NULL DEFAULT 'pendiente', motivo_anulacion text, anulada_el timestamptz,
 CHECK(estado<>'anulada' OR (anulada_el IS NOT NULL AND length(trim(coalesce(motivo_anulacion,'')))>0))
);
CREATE TRIGGER actualizar BEFORE UPDATE ON facturas FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON facturas(paciente_id);
CREATE INDEX ON facturas(consulta_id);
CREATE TABLE detalles_factura (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 factura_id uuid NOT NULL REFERENCES facturas, tratamiento_id uuid REFERENCES tratamientos, descripcion text, pieza int,
 cantidad int NOT NULL CHECK(cantidad>0), precio_unitario numeric(12,2) NOT NULL CHECK(precio_unitario>=0),
 porcentaje_descuento numeric(5,2) NOT NULL DEFAULT 0 CHECK(porcentaje_descuento BETWEEN 0 AND 100),
 total_linea numeric(16,2) GENERATED ALWAYS AS (cantidad*precio_unitario*(1-porcentaje_descuento/100)) STORED,
 CHECK(tratamiento_id IS NOT NULL OR length(trim(coalesce(descripcion,'')))>0)
);
CREATE TRIGGER actualizar BEFORE UPDATE ON detalles_factura FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON detalles_factura(factura_id);
CREATE INDEX ON detalles_factura(tratamiento_id);
CREATE TABLE pagos (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 factura_id uuid NOT NULL REFERENCES facturas, monto numeric(16,2) NOT NULL CHECK(monto>0), metodo metodo_pago NOT NULL, cuotas int NOT NULL DEFAULT 1 CHECK(cuotas IN (1,3,6,12) AND (metodo='tarjeta' OR cuotas=1)), referencia text, fecha timestamptz NOT NULL DEFAULT now()
);
CREATE TRIGGER actualizar BEFORE UPDATE ON pagos FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON pagos(factura_id);
CREATE TABLE plantillas_consentimiento (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 nombre text UNIQUE NOT NULL, contenido text NOT NULL, activo boolean NOT NULL DEFAULT true
);
CREATE TRIGGER actualizar BEFORE UPDATE ON plantillas_consentimiento FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE TABLE consentimientos_pacientes (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 paciente_id uuid NOT NULL REFERENCES pacientes, plantilla_id uuid NOT NULL REFERENCES plantillas_consentimiento, contenido text NOT NULL, aceptante text NOT NULL, identificacion_aceptante text, firma text NOT NULL
);
CREATE TRIGGER actualizar BEFORE UPDATE ON consentimientos_pacientes FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON consentimientos_pacientes(paciente_id);
CREATE INDEX ON consentimientos_pacientes(plantilla_id);
CREATE TABLE archivos_pacientes (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 paciente_id uuid NOT NULL REFERENCES pacientes, nombre text NOT NULL, categoria text NOT NULL, clave text NOT NULL UNIQUE, mime text NOT NULL, bytes int NOT NULL CHECK(bytes BETWEEN 0 AND 26214400), checksum_sha256 text NOT NULL, descripcion text
);
CREATE TRIGGER actualizar BEFORE UPDATE ON archivos_pacientes FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON archivos_pacientes(paciente_id);
CREATE TABLE registro_auditoria (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 creado_el timestamptz NOT NULL DEFAULT now(),
 actualizado_el timestamptz NOT NULL DEFAULT now(),
 usuario_id uuid REFERENCES usuarios, accion text NOT NULL, entidad text NOT NULL, entidad_id text NOT NULL, cambios jsonb NOT NULL, direccion_ip inet
);
CREATE TRIGGER actualizar BEFORE UPDATE ON registro_auditoria FOR EACH ROW EXECUTE FUNCTION actualizar();
CREATE INDEX ON registro_auditoria(usuario_id);
CREATE INDEX ON citas(inicia_el);
CREATE INDEX ON consultas(fecha);
CREATE INDEX ON facturas(fecha);
CREATE INDEX ON pagos(fecha);
CREATE INDEX ON archivos_pacientes(creado_el);
CREATE INDEX ON registro_auditoria(creado_el);
CREATE VIEW saldos_pacientes AS SELECT p.id paciente_id,coalesce(sum(f.saldo),0) saldo FROM pacientes p LEFT JOIN facturas f ON f.paciente_id=p.id AND f.estado<>'anulada' GROUP BY p.id;
CREATE FUNCTION auditar() RETURNS trigger LANGUAGE plpgsql SECURITY DEFINER SET search_path=dental,pg_catalog AS $$
DECLARE a jsonb:=coalesce(to_jsonb(OLD),'{}'); b jsonb:=coalesce(to_jsonb(NEW),'{}'); diff jsonb; op text:=TG_OP;
BEGIN
 SELECT jsonb_object_agg(k,CASE WHEN k IN ('anamnesis','firma','contenido','notas','diagnostico','receta','hash_contrasena','clave','contacto_emergencia','numero_identificacion','direccion','telefono','email','motivo','descripcion','nombres','apellidos','fecha_nacimiento','aceptante','identificacion_aceptante') THEN '{"modificado":true}'::jsonb ELSE jsonb_build_object('antes',a->k,'despues',b->k) END) INTO diff FROM jsonb_object_keys(a||b) k WHERE a->k IS DISTINCT FROM b->k AND k<>'actualizado_el';
 IF TG_OP='UPDATE' AND b->>'estado'='anulada' AND a->>'estado'<>'anulada' THEN op:='ANULAR';
 ELSIF TG_OP='UPDATE' AND b->>'eliminado_el' IS NOT NULL THEN op:='DELETE'; END IF;
 INSERT INTO registro_auditoria(usuario_id,accion,entidad,entidad_id,cambios,direccion_ip) VALUES(nullif(current_setting('app.uid',true),'')::uuid,op,TG_TABLE_NAME,coalesce(b->>'id',a->>'id'),coalesce(diff,'{}'),nullif(current_setting('app.ip',true),'')::inet);
 RETURN NULL;
END $$;
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON pacientes FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON citas FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON consultas FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON procedimientos_consulta FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON facturas FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON detalles_factura FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON pagos FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON configuracion_clinica FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON horarios_atencion FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON usuarios FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON doctores FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON tratamientos FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON archivos_pacientes FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON consentimientos_pacientes FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON plantillas_consentimiento FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON planes_tratamiento FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON items_plan FOR EACH ROW EXECUTE FUNCTION auditar();
CREATE TRIGGER log AFTER INSERT OR UPDATE OR DELETE ON odontogramas FOR EACH ROW EXECUTE FUNCTION auditar();
