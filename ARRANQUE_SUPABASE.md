# Creación automática en Supabase

## Actualización de la versión anterior

Si DentalCloud ya funciona con Flyway, respalda la base y conserva las variables de Render. Sustituye el código del backend en la raíz de tu repositorio. Mantén V1 y V2 intactas y sube V3 y el archivo repetible de permisos juntos. No es necesario ejecutar SQL a mano. Despliega primero el backend y luego Angular. Evita altas de usuarios durante el cambio.

V3 crea dental.especialidades, convierte los nombres anteriores en referencias y conserva los identificadores de doctores, citas y consultas. El campo anterior doctores.especialidad queda como copia histórica. Las consultas nuevas usan especialidad_id. Para un perfil ya vinculado prevalecen el nombre y el correo de la cuenta. Revisa los perfiles antiguos en Usuarios antes de crear otra persona.

Comprueba que el historial de Flyway contiene la versión 3 con success=true y que /health responde. Si falla la migración revisa el primer error en Render antes de actualizar Angular. No elimines el historial de Flyway. Si tus migraciones difieren de las incluidas, conserva las ya aplicadas y revisa los conflictos de versiones antes del despliegue.

## Preparación por única vez

1. En el proyecto de Supabase abre Connect / Direct connection string. Elige el método Session pooler. Copia el host y la referencia del proyecto. La base de datos ya se llama postgres. No ejecutes el instalador SQL manual.
2. Crea desde Database / Roles el rol de aplicación dental_api con login y contraseña aleatoria propia. No concedas permisos administrativos. Las tablas y sus permisos se crean durante el arranque.
3. En Render, sincroniza el Blueprint actualizado. Si ya existe un Web Service creado a mano, cambia las variables explícitamente en Environment y despliega la nueva revisión. Guarda el certificado CA que corresponda a ese host en Secret Files con el nombre supabase.crt.
4. Configura los siguientes valores en Render. Sustituye HOST y REF por los de Connect y usa contraseñas diferentes para cada cuenta.

```dotenv
AUTO_MIGRATE=true
SPRING_FLYWAY_LOCATIONS=classpath:db/migration,classpath:db/render
DB_URL=jdbc:postgresql://HOST:5432/postgres?sslmode=verify-full&sslrootcert=/etc/secrets/supabase.crt
DB_USER=dental_api.REF
DB_PASSWORD=CONTRASENA_DEL_ROL_DENTAL_API
SPRING_FLYWAY_USER=postgres.REF
SPRING_FLYWAY_PASSWORD=CONTRASENA_POSTGRES_DEL_PROYECTO
SEED_DEMO=false
```

El perfil prod mantiene los demás requisitos del backend. Configura JWT_SECRET aleatorio de 64 bytes en hexadecimal, CORS_ORIGINS con el origen HTTPS, ADMIN_EMAIL y ADMIN_PASSWORD de al menos 16 caracteres. Para los adjuntos usa un bucket privado con las variables S3_ENDPOINT, S3_REGION, S3_BUCKET, S3_ACCESS_KEY y S3_SECRET_KEY. Para recuperación configura SMTP_HOST, SMTP_PORT, SMTP_USER, SMTP_PASSWORD y SMTP_FROM con STARTTLS. Usa los nombres incluidos en render.yaml. No uses credenciales locales de ejemplo en la nube.

## Comprobación

Con el esquema dental vacío o inexistente, Flyway ejecuta V1, V2, V3 y la migración repetible de permisos. Spring crea el administrador si no existen usuarios. En Table Editor cambia de public a dental. Comprueba /health y /api/docs. Las siguientes ejecuciones conservan los datos y aplican solo migraciones pendientes. Para cambiar la estructura agrega una nueva migración versionada y actualiza el archivo repetible si hay permisos nuevos.

Si ya ejecutaste el instalador manual y existe dental sin flyway_schema_history, detente antes de habilitar Flyway. Primero hay que contrastar la estructura y registrar una línea base compatible. No borres tablas ni habilites ddl-auto=create. Usa cuentas de migración dedicadas con los privilegios mínimos posibles. Con esta configuración Render guarda también las credenciales de migración, por lo que debes restringir el acceso a sus variables de entorno.
