
# 📦 Reservation Desk

## Descripción del proyecto

Reservation Desk es un sistema de gestión de paquetería y correspondencia diseñado para conjuntos residenciales. Su objetivo es facilitar el registro, la notificación, la entrega y el seguimiento de los envíos recibidos en portería.

El sistema cuenta con una interfaz adaptable a computadores y dispositivos móviles.

## 🎓 Información académica

- Institución: Servicio Nacional de Aprendizaje (SENA).
- Programa: Análisis y Desarrollo de Software (ADSO).
- Ficha: 3410706.
- Desarrollador: Johan Nikolay Gelves Agredo.
- Instructora: Jennifer Andrea Fajardo Bolívar.
- Año: 2026.

## 🛠️ Tecnologías utilizadas

| Tecnología | Función |
|---|---|
| Angular | Desarrollo del frontend |
| TypeScript | Lógica del frontend |
| HTML y CSS | Diseño de interfaces |
| Java | Lenguaje del backend |
| Spring Boot | Desarrollo de la API REST |
| Spring Security | Autenticación y autorización |
| PostgreSQL | Base de datos relacional |
| Hibernate / JPA | Persistencia de datos |
| Maven | Gestión de dependencias |
| Git y GitHub | Control de versiones |
| DBeaver | Administración de base de datos |
| Thunder Client | Pruebas de endpoints |

## 📋 Módulos del sistema

- **Inicio:** panel de control y estadísticas de envíos.
- **Notificar:** registro de paquetes y correspondencia.
- **Entrega:** entrega mediante código QR o validación manual.
- **Historial:** consulta y seguimiento de registros.
- **Usuario:** selección del celador y control del turno operativo.
- **Administración:** gestión de usuarios y residentes.

## 👥 Roles del sistema

### Administrador

- Autenticación mediante credenciales.
- Gestión de usuarios.
- Gestión de residentes.

### Celador

- Registro de paquetes y correspondencia.
- Notificación a residentes mediante WhatsApp.
- Registro de entregas.
- Consulta del historial.
- Turno operativo de dos horas.

## 🏗️ Arquitectura de software

El proyecto utiliza una arquitectura cliente-servidor, con una API REST y una organización del backend por capas.

- Controller: recepción de solicitudes HTTP.
- Service: lógica de negocio.
- Repository: acceso a la base de datos.
- Entity: representación de las entidades.
- DTO: transferencia de datos.
- Config: configuración y seguridad.

## 📁 Estructura del repositorio

    Reservation-Desk/
    ├── backend/
    │   ├── src/
    │   ├── pom.xml
    │   └── mvnw
    ├── frontend/
    │   ├── src/
    │   ├── angular.json
    │   └── package.json
    ├── .gitignore
    └── README.md

## 🗄️ Base de datos

Motor: PostgreSQL.

Nombre: proyecto_reservation_desk.

El modelo relacional está compuesto por nueve tablas:

1. usuario
2. residente
3. envio
4. entrega
5. recibo
6. lote_recibos
7. notificacion
8. seleccion_celador
9. dispositivo_autorizado

Adicionalmente, cuenta con la vista historial_general.

## 🔗 Documentación del proyecto

| Recurso | Enlace |
|---|---|
| Gestión del proyecto | [Jira](https://lordepico96.atlassian.net) |
| Prototipos y paleta de colores | [Figma](https://www.figma.com/design/WMZ6fGbzslLNDzUyIa3jz0/) |
| Arquitectura C4 | [Miro](https://miro.com/app/board/uXjVEHMUiYQ=/) |
| Modelo relacional | [Miro](https://miro.com/app/board/uXjVEHSltJw=/) |
| Código fuente | [GitHub](https://github.com/lordepico96/Reservation-Desk) |

## 🚀 Ejecución local

### Backend

Requisitos: Java, PostgreSQL y configuración de conexión.

Desde la carpeta backend:

    ./mvnw spring-boot:run

Servidor:

    http://localhost:8080

### Frontend

Requisitos: Node.js y npm.

Desde la carpeta frontend:

    npm install
    npm start

Aplicación:

    http://localhost:4200

La configuración local de PostgreSQL no se incluye en el repositorio para evitar publicar credenciales. Debe configurarse antes de ejecutar el backend.

## 📊 Estado del proyecto

- [x] Análisis y diseño.
- [x] Gestión del proyecto en Jira.
- [x] Modelo relacional.
- [x] Diccionario de datos.
- [x] Prototipos de escritorio y móvil.
- [x] Guía de colores.
- [x] Diagramas de arquitectura C4.
- [x] Desarrollo de interfaces Angular.
- [x] Implementación de la API REST.
- [x] Publicación del código en GitHub.
- [ ] Finalización de la integración frontend y backend.
- [ ] Pruebas funcionales completas.
- [ ] Incorporación del script de base de datos al repositorio.
- [ ] Despliegue en la nube.

## 📌 Consideraciones

El proyecto se encuentra en desarrollo como parte del proceso formativo del SENA.

Las notificaciones mediante WhatsApp se realizan mediante enlaces con mensajes preconfigurados y envío manual por parte del operador.

---

**Reservation Desk — Gestión inteligente de paquetería residencial.**

Proyecto integrador ADSO | SENA | 2026
