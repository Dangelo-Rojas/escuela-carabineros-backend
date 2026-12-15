# Escuela de Carabineros — Backend (microservicios) 🛡️

Microservicios en **Spring Boot 4 + MySQL** que usa la app móvil [escuela-carabineros](https://github.com/Dangelo-Rojas/escuela-carabineros) para guardar cuentas y evaluaciones en un servidor.

> Evaluación Parcial 4 · DSY1105 Desarrollo de Aplicaciones Móviles · Duoc UC. Prototipo con datos ficticios.

## 👥 Integrantes

| Nombre | GitHub |
|---|---|
| Dangelo Rojas Pinto | @Dangelo-Rojas |
| Benjamin Bastias Perez | @BasZG |

### Roles del equipo

- **Dangelo Rojas:** implementación inicial de los microservicios Spring Boot, endpoints y persistencia MySQL.
- **Benjamín Bastías:** pruebas unitarias de `UsuarioService` y `EvaluacionService` con Mockito, incluyendo reglas de cuentas, fechas y filtro por docente.

Para ejecutar las pruebas sin iniciar MySQL, usar Java 21 y correr `./mvnw test` dentro de `ms-usuarios` y `ms-evaluaciones` por separado.

## 🧩 Microservicios

| Microservicio | Puerto | Base de datos | Responsabilidad |
|---|---|---|---|
| `ms-usuarios` | 8081 | `esfocar_usuarios` | Cuentas de docentes, instructores y administradores; roles; acceso; login |
| `ms-evaluaciones` | 8082 | `esfocar_evaluaciones` | Evaluaciones aplicadas en terreno (nota, sede, criterios, comentario, ubicación) |

Cada microservicio sigue la arquitectura en capas: `controller` (endpoints REST) → `service` (reglas de negocio) → `repository` (Spring Data JPA) → `model` (entidad / tabla), con `dto` para los datos que viajan como JSON y `exception` para respuestas de error uniformes.

## 🔗 Endpoints

Desde el emulador Android, `localhost` del PC es `10.0.2.2`.

### ms-usuarios — `http://localhost:8081/api/v1/usuarios`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/v1/usuarios` | Lista todos los usuarios |
| GET | `/api/v1/usuarios/{id}` | Busca un usuario |
| POST | `/api/v1/usuarios` | Crea un usuario |
| PUT | `/api/v1/usuarios/{id}` | Edita nombre, correo, rol, acceso o contraseña |
| DELETE | `/api/v1/usuarios/{id}` | Elimina un usuario |
| POST | `/api/v1/usuarios/login` | Valida correo y contraseña |

### ms-evaluaciones — `http://localhost:8082/api/v1/evaluaciones`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/v1/evaluaciones?docente={correo}` | Lista evaluaciones (filtro opcional por docente) |
| GET | `/api/v1/evaluaciones/{id}` | Busca una evaluación |
| POST | `/api/v1/evaluaciones` | Registra una evaluación |
| PUT | `/api/v1/evaluaciones/{id}` | Actualiza una evaluación |
| DELETE | `/api/v1/evaluaciones/{id}` | Elimina una evaluación |

Respuestas de error en JSON: `400` datos inválidos, `404` no existe, `409` regla de negocio (correo repetido, contraseña incorrecta, último administrador).

Documentación interactiva (Swagger): `http://localhost:8081/swagger-ui.html` y `http://localhost:8082/swagger-ui.html`.

## ▶️ Cómo ejecutar

1. Encender **MySQL** en XAMPP o Laragon (usuario `root`, sin contraseña). Las bases se crean solas.
2. Doble clic en **`iniciar-microservicios.bat`** (abre una ventana por microservicio), o en cada carpeta:
   ```bash
   mvnw spring-boot:run
   ```
3. Al primer arranque, `ms-usuarios` crea una cuenta demo por rol: `admin@esfocar.cl / admin123` (Administrador), `coordinador@esfocar.cl / coord123` (Coordinador), `docente@esfocar.cl / demo123` (Docente) e `instructor@esfocar.cl / instr123` (Instructor). Si la base ya tenía usuarios, no se crean de nuevo.

## 🛠️ Tecnologías

Java 21 · Spring Boot 4.0.6 · Spring Web MVC · Spring Data JPA · Bean Validation · MySQL · springdoc-openapi (Swagger)
