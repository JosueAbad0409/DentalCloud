# DentalCloud · Java 21 y Spring Boot

Para instalar o actualizar revisa ARRANQUE_SUPABASE.md. El despliegue usa Dockerfile y pom.xml en la raíz del repositorio. Si copias sobre el proyecto anterior elimina el archivo obsoleto src/main/java/com/dentalcloud/api/dto/request/DoctorRequestDto.java. Conserva las migraciones ya aplicadas. El directorio src/main/resources/static contiene el contrato OpenAPI.

## Reglas de esta versión

- Solo administración gestiona especialidades y usuarios. Una especialidad se registra con nombre. El sistema genera el identificador, evita duplicados por espacios o mayúsculas y recupera la misma referencia al volver a crear una especialidad retirada.
- Una cuenta de odontólogo tiene un perfil clínico y una especialidad. Una misma especialidad admite varios odontólogos. Cada alta de cuenta y perfil se guarda en una transacción. El rol permanece fijo al editar. Un cambio de correo revoca sesiones y enlaces de recuperación.
- GET /api/v1/doctors es un directorio de lectura. Los perfiles históricos pueden aparecer inactivos para resolver nombres. Los consumidores deben filtrar por activo para asignar nuevas citas. No se publican correos ni teléfonos por esta ruta.
- Las cuentas vinculadas aportan el nombre y correo. Los identificadores clínicos se conservan. Los cambios del catálogo se consultan por especialidad_id. La auditoría registra altas, ediciones y retiros.
- El modo de demostración está destinado a bases de prueba. En la clínica usa SEED_DEMO=false.

## Verificación local

Se compiló el código principal con Java 21 y las dependencias de la aplicación. Se ejecutó Spring Boot con PostgreSQL local y el rol dental_api separado del migrador. Para la prueba de actualización se inició la versión anterior, se aplicó V3 y se compararon los identificadores de dos consultas sintéticas y sus odontólogos antes y después de vincular un perfil. Se probaron también duplicados, restricciones de rol, cambios de estado, revocación y citas pendientes. La suite JUnit de integración exige RUN_DB_TESTS=true y un servidor PostgreSQL local de prueba con permisos de crear bases. Nunca uses el proyecto de producción para esos tests.
