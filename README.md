# CoWorkHub — Proyecto final Spring Boot R2

Aplicacion web para la gestion de una red de coworking: sedes, salas con equipamiento,
planes de membresia, miembros y reservas con servicios adicionales, control de horas
incluidas por plan y cancelaciones con cargo segun anticipacion.

**Integrantes:** trabajo individual.

- **Backend:** Java 21, Spring Boot 4.1.x, API REST con JWT, Swagger UI.
- **Frontend:** HTML, CSS y JavaScript (estatico, en `src/main/resources/static`).
- **Base de datos:** MySQL 8 (las tablas y los datos de prueba se crean con
  `ddl-auto=create` + `import.sql` al arrancar).

## Requisitos previos

- Java 21
- Maven (o el wrapper `./mvnw` incluido)
- MySQL 8 en marcha (instalado o con Docker, ver abajo)

## Base de datos

### Opcion A: MySQL instalado

Crear la base `coworkhub` y un usuario `coworkhub` con permisos sobre ella
(contrasena `coworkhub` por defecto; se puede cambiar con `DB_USERNAME`/`DB_PASSWORD`).

### Opcion B: Docker

```bash
docker run -d --name coworkhub-mysql \
  -e MYSQL_DATABASE=coworkhub \
  -e MYSQL_USER=coworkhub \
  -e MYSQL_PASSWORD=coworkhub \
  -e MYSQL_ROOT_PASSWORD=root \
  -p 3306:3306 \
  -v coworkhub-datos:/var/lib/mysql \
  mysql:8.4
```

En Windows (PowerShell/CMD) escribir el comando en una sola linea. Esperar a que
`docker logs coworkhub-mysql` muestre `ready for connections` antes de arrancar.

## Ejecucion

```bash
./mvnw spring-boot:run
# o, en Windows:
mvnw.cmd spring-boot:run
```

Con la base corriendo, el proyecto crea las tablas y carga `import.sql` en cada arranque.

- Backend: http://localhost:8080
- Frontend: http://localhost:8080/index.html
- Swagger UI: http://localhost:8080/doc/swagger-ui.html (redirige desde `/swagger-ui.html`)
- Especificacion OpenAPI: http://localhost:8080/v3/api-docs (copia exportada en `docs/openapi.json`)
- Salud: http://localhost:8080/actuator/health

Configuracion por variables de entorno: `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`
(ver `src/main/resources/application.properties`).

## Usuarios de prueba

| Usuario | Contrasena | Rol | Miembro vinculado |
| :--- | :--- | :--- | :--- |
| `admin` | `admin123` | `ADMIN` | — |
| `recepcion` | `recepcion123` | `RECEPTIONIST` | — |
| `ana` | `ana123` | `MEMBER` | Ana Gomez (id 1) |
| `carlos` | `carlos123` | `MEMBER` | Carlos Ruiz (id 2) |

## Roles y permisos

| Rol | Que puede hacer |
| :--- | :--- |
| `ADMIN` | Todo. Es el unico que crea, modifica o elimina catalogos (sedes, salas, equipamientos, servicios y planes). |
| `RECEPTIONIST` | Gestiona los miembros y todas las reservas (confirmar, completar, cancelar cualquiera). |
| `MEMBER` | Consulta catalogos y disponibilidad. Crea, ve, modifica servicios y cancela **solo sus** reservas; ve **solo su** consumo. |

Autenticacion: `POST /auth/login` devuelve un JWT valido por 60 minutos.
Todos los endpoints protegidos llevan `Authorization: Bearer <token>`.
`GET /auth/perfil` devuelve usuario, rol y `miembroId` del token.

## Reglas de negocio principales

- Sin reservas cruzadas en una sala (RN-01), tambien con solicitudes simultaneas
  (bloqueo pesimista de la fila de la sala).
- Duracion de 30 min a 8 h en multiplos de 30 min, dentro del horario de la sede,
  con al menos 1 h de anticipacion (RN-02/RN-03).
- Las horas incluidas del plan no se cobran; el excedente vale
  `hourlyRate * (1 - overageDiscount)` (RN-07). El descuento se acepta como
  fraccion (`0.20`) o como porcentaje (`20`); ambos equivalen al 20%.
- Cancelacion: >= 24 h sin cargo; entre 24 h y 2 h, 50% del costo de la sala;
  menos de 2 h no se puede cancelar (RN-08).
- Todos los errores responden `{error, codigo, timestamp}` con 400/401/403/404/409.

Ejemplos con curl:

```bash
curl -X POST http://localhost:8080/auth/login -H 'Content-Type: application/json' \
  -d '{"username":"ana","password":"ana123"}'

curl http://localhost:8080/api/salas -H 'Authorization: Bearer <token>'
```

## Pruebas

- Escenarios de aceptacion (14): coleccion de Postman en `postman/CoWorkHub.postman_collection.json`.
- Pruebas unitarias de reglas de negocio: `./mvnw test`.

## Evidencias de funcionamiento

Verificado contra la aplicacion en ejecucion (backend + MySQL de los pasos anteriores):

- `./mvnw test`: 8 pruebas unitarias de reglas de negocio OK (RN-01, RN-02, RN-03, RN-07, RN-08).
- Los 14 escenarios de aceptacion de la tabla 16 reproducidos por HTTP (ver coleccion de
  Postman en `postman/`): reserva con servicios y costo calculado, cruce RN-01 (incluidas
  dos solicitudes simultaneas → una 201 y una 409), reserva pegada, duraciones y horarios
  invalidos, cancelaciones a mas de 24 h / 5 h / 1 h con su cargo, transiciones de estado,
  permisos por rol y por dueno (401/403), borrado en uso, validaciones 400 y filtro de
  miembros suspendidos.
- `GET /actuator/health` → `{"status":"UP", ...}`; Swagger UI en `/doc/swagger-ui.html` y
  especificacion exportada en `docs/openapi.json`.

## Estructura por capas

- `presentation` — controladores REST, DTOs `record` validados y `@RestControllerAdvice`.
- `business` — servicios (interfaz + implementacion) con las reglas RN-01..RN-13.
- `persistence` — entidades JPA y repositorios.
- `security` — JWT stateless, filtro, handlers 401/403 con el cuerpo de error unico.
- `config` — beans (`Clock`, `PasswordEncoder`), OpenAPI/Swagger.
