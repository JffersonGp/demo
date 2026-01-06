# Sistema de Gestión de Proyectos

## Descripción

Sistema de gestión de proyectos y tareas desarrollado con **Java 17**, **Spring Boot 3** y **arquitectura hexagonal (Ports & Adapters)**. Implementa principios de **Clean Architecture** y **Domain-Driven Design**.

## Características

- ✅ **Arquitectura Hexagonal** - Separación completa entre dominio, aplicación e infraestructura
- ✅ **Clean Architecture** - Dominio independiente de frameworks externos
- ✅ **Autenticación JWT** - Seguridad con Spring Security y JWT
- ✅ **API REST** - Endpoints documentados con Swagger/OpenAPI
- ✅ **Persistencia JPA** - PostgreSQL con Spring Data JPA
- ✅ **Pruebas Unitarias** - JUnit 5 y Mockito
- ✅ **Frontend Funcional** - HTML/CSS/JavaScript
- ✅ **Contenerización** - Docker y Docker Compose

## Arquitectura

```
src/main/java/com/management/demo/
├── domain/                          # Dominio (independiente)
│   ├── model/                       # Entidades y Value Objects
│   └── exception/                   # Excepciones del dominio
├── application/                     # Casos de uso
│   ├── port/
│   │   ├── in/                     # Puertos de entrada
│   │   └── out/                    # Puertos de salida
│   └── service/                    # Implementación casos de uso
└── infrastructure/                 # Adaptadores
    ├── adapter/
    │   ├── in/web/                 # Controladores REST
    │   └── out/
    │       ├── persistence/        # Adaptadores JPA
    │       ├── audit/              # Auditoría
    │       └── notification/       # Notificaciones
    ├── config/                     # Configuración Spring
    └── security/                   # Configuración seguridad
```

## Modelo de Datos

### User
- `id`: UUID (clave primaria)
- `username`: String (único)
- `email`: String (único)
- `password`: String (encriptado)

### Project
- `id`: UUID (clave primaria)
- `ownerId`: UUID (referencia a User)
- `name`: String
- `status`: DRAFT | ACTIVE
- `deleted`: Boolean (soft delete)

### Task
- `id`: UUID (clave primaria)
- `projectId`: UUID (referencia a Project)
- `title`: String
- `completed`: Boolean
- `deleted`: Boolean (soft delete)

## API Endpoints

### Autenticación
- `POST /api/auth/register` - Registrar usuario
- `POST /api/auth/login` - Iniciar sesión (retorna JWT)

### Proyectos
- `POST /api/projects` - Crear proyecto (requiere JWT)
- `GET /api/projects` - Listar proyectos del usuario (requiere JWT)
- `PATCH /api/projects/{id}/activate` - Activar proyecto (requiere JWT)

### Tareas
- `POST /api/projects/{projectId}/tasks` - Crear tarea (requiere JWT)
- `PATCH /api/tasks/{id}/complete` - Completar tarea (requiere JWT)

## Reglas de Negocio

1. **Activación de proyectos**: Solo se puede activar un proyecto si tiene al menos una tarea activa
2. **Autorización**: Solo el propietario puede modificar proyectos y sus tareas
3. **Tareas completadas**: No se pueden modificar tareas ya completadas
4. **Soft Delete**: Todas las eliminaciones son lógicas
5. **Auditoría**: Activación de proyectos y finalización de tareas generan logs de auditoría
6. **Notificaciones**: Eventos importantes generan notificaciones

## Instalación y Ejecución

### Prerrequisitos
- Docker y Docker Compose
- Java 17+ (para desarrollo local)
- Maven 3.6+ (para desarrollo local)

### Ejecución Rápida

**Opción 1: Script de inicio (Recomendado)**
```bash
# Clonar el repositorio
git clone <repository-url>
cd demo

# Ejecutar con Docker (recomendado)
./start.sh docker

# O ejecutar localmente (requiere PostgreSQL)
./start.sh local
```

**Opción 2: Docker Compose Manual**
```bash
# Clonar y preparar
git clone <repository-url>
cd demo
mvn clean package -DskipTests

# Ejecutar con Docker Compose
docker-compose up --build
```

### Ejecución Local

1. **Configurar PostgreSQL**
   ```bash
   # Instalar PostgreSQL y crear base de datos
   sudo apt-get install postgresql
   sudo -u postgres createdb project_management
   sudo -u postgres createuser project_user
   sudo -u postgres psql -c "ALTER USER project_user PASSWORD 'project_password';"
   sudo -u postgres psql -c "GRANT ALL PRIVILEGES ON DATABASE project_management TO project_user;"
   ```

2. **Configurar variables de entorno (opcional)**
   ```bash
   export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/project_management
   export SPRING_DATASOURCE_USERNAME=project_user
   export SPRING_DATASOURCE_PASSWORD=project_password
   ```

3. **Ejecutar aplicación**
   ```bash
   mvn spring-boot:run
   # O usar el script
   ./start.sh local
   ```

### Acceso a la Aplicación

Una vez iniciada la aplicación, podrás acceder a:

- **Frontend**: http://localhost:8080
- **API REST**: http://localhost:8080/api
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/v3/api-docs

## Estado del Proyecto

✅ **IMPLEMENTACIÓN COMPLETA** - Todos los requisitos han sido cumplidos exitosamente.

### Checklist de Requisitos

- ✅ **Arquitectura Hexagonal** - Implementada con separación completa de capas
- ✅ **Clean Architecture** - Dominio independiente de frameworks
- ✅ **Autenticación JWT** - Spring Security con JWT funcional
- ✅ **API REST Completa** - Todos los endpoints requeridos implementados
- ✅ **Documentación Swagger** - API documentada con OpenAPI 3.0
- ✅ **Persistencia PostgreSQL** - Base de datos relacional con JPA
- ✅ **Reglas de Negocio** - Todas las reglas implementadas y validadas
- ✅ **Pruebas Unitarias** - 5 pruebas críticas implementadas con JUnit 5 y Mockito
- ✅ **Frontend Funcional** - Interfaz HTML/CSS/JavaScript completamente operativa
- ✅ **Docker & Docker Compose** - Contenerización completa
- ✅ **Manejo de Errores** - GlobalExceptionHandler para respuestas consistentes
- ✅ **Auditoría y Notificaciones** - Logs de eventos importantes
- ✅ **Soft Delete** - Eliminación lógica implementada
- ✅ **Autorización** - Control de acceso basado en propietario

### Verificación Rápida

```bash
# Verificar compilación
mvn clean compile

# Ejecutar pruebas unitarias
mvn test

# Generar JAR
mvn clean package -DskipTests

# Verificar estructura hexagonal
find src/main/java -type d | grep -E "(domain|application|infrastructure)"
```

## Credenciales de Prueba

### Usuario de Prueba
- **Usuario**: `admin`
- **Contraseña**: `123456`
- **Email**: `admin@test.com`

### Datos de Prueba
El sistema incluye un proyecto de prueba con tareas para facilitar las pruebas manuales.

## Pruebas

### Ejecutar Pruebas Unitarias
```bash
mvn test
```

### Pruebas Implementadas
- ✅ `ActivateProject_WithTasks_ShouldSucceed`
- ✅ `ActivateProject_WithoutTasks_ShouldFail`
- ✅ `ActivateProject_ByNonOwner_ShouldFail`
- ✅ `CompleteTask_AlreadyCompleted_ShouldFail`
- ✅ `CompleteTask_ShouldGenerateAuditAndNotification`

## Uso del Frontend

### 🎨 **Interfaz Moderna y Profesional**
El frontend ha sido completamente rediseñado con las siguientes características:

#### **Diseño Visual**
- **Interfaz moderna** con gradientes, cards y animaciones suaves
- **Modo oscuro/claro** intercambiable con persistencia local
- **Tipografía profesional** usando Inter font
- **Iconos FontAwesome** para mejor experiencia visual
- **Responsive design** optimizado para móviles y escritorio

#### **Funcionalidades Principales**

1. **Autenticación Elegante**
   - Pantalla de login/registro con animaciones de fondo
   - Validación en tiempo real de formularios
   - Credenciales de demo visibles
   - Transiciones suaves entre vistas

2. **Dashboard Interactivo**
   - **Estadísticas en tiempo real**: proyectos totales, activos, tareas
   - **Animaciones de números** con efecto contador
   - **Cards de proyectos** con barras de progreso
   - **Vista en grid/lista** intercambiable

3. **Gestión de Proyectos**
   - **Creación rápida** con modales elegantes
   - **Estados visuales** (DRAFT/ACTIVE) con colores distintivos
   - **Progreso visual** con barras de progreso animadas
   - **Acciones rápidas** para activar y gestionar

4. **Sistema de Tareas**
   - **Vista expandible** de tareas por proyecto
   - **Checkboxes animados** para completar tareas
   - **Estados visuales** para tareas completadas
   - **Creación inline** de nuevas tareas

5. **Notificaciones Toast**
   - **Notificaciones elegantes** en la esquina superior derecha
   - **Tipos de mensaje**: éxito, error, información, advertencia
   - **Auto-desaparición** después de 5 segundos
   - **Botón de cierre** manual

6. **Navegación Avanzada**
   - **Navbar fijo** con información del usuario
   - **Dropdown de usuario** con opciones de perfil
   - **Switch de tema** integrado en la navegación
   - **Breadcrumbs** y navegación intuitiva

#### **Experiencia de Usuario**
- **Loading screens** con spinners animados
- **Estados vacíos** informativos cuando no hay datos
- **Feedback visual** en todas las interacciones
- **Atajos de teclado**: Ctrl+N para nuevo proyecto, Esc para cerrar modales
- **Persistencia de preferencias**: tema, tokens de sesión

#### **Tecnologías Frontend**
- **HTML5 semántico** con estructura moderna
- **CSS3 avanzado** con variables CSS, gradientes y animaciones
- **JavaScript ES6+** con async/await y módulos
- **FontAwesome 6** para iconografía
- **Google Fonts (Inter)** para tipografía profesional

### 📱 **Responsividad**
- **Móvil first**: Optimizado para pantallas pequeñas
- **Tablet friendly**: Layouts adaptables para tablets
- **Desktop enhanced**: Aprovecha pantallas grandes
- **Touch optimized**: Botones y áreas táctiles apropiadas

### 🚀 **Guía de Uso**

1. **Primer Acceso**
   - Acceder a http://localhost:8080
   - Ver pantalla de bienvenida animada
   - Registro/login con validación instantánea

2. **Dashboard Principal**
   - Ver estadísticas animadas de proyectos
   - Navegación fluida entre secciones
   - Cambio de tema claro/oscuro

3. **Gestión de Proyectos**
   - Crear proyectos con modal elegante
   - Ver proyectos en grid o lista
   - Activar proyectos con un clic

4. **Gestión de Tareas**
   - Expandir vista de tareas
   - Crear tareas inline
   - Completar con animaciones

5. **Configuración**
   - Cambiar tema desde el navbar
   - Gestionar perfil de usuario
   - Ver notificaciones toast

## Decisiones Técnicas

### Arquitectura Hexagonal
- **Dominio independiente**: No depende de Spring, JPA ni otros frameworks
- **Puertos y Adaptadores**: Separación clara entre lógica de negocio e infraestructura
- **Inversión de dependencias**: El dominio define interfaces que infraestructura implementa

### Seguridad
- **JWT Stateless**: Tokens sin estado para escalabilidad
- **BCrypt**: Encriptación robusta de contraseñas
- **Role-based**: Autorización basada en roles (USER)

### Persistencia
- **UUID como IDs**: Evita problemas de concurrencia y exposición de datos
- **Soft Delete**: Preserva integridad referencial
- **JPA con PostgreSQL**: Base de datos relacional robusta

### Testing
- **Mockito**: Mocks para pruebas unitarias aisladas
- **JUnit 5**: Framework moderno de testing
- **Enfoque en casos críticos**: Pruebas de reglas de negocio importantes

### Frontend
- **Vanilla JavaScript**: Sin frameworks para simplicidad
- **Responsive**: Adaptable a diferentes tamaños de pantalla
- **LocalStorage**: Persistencia local del token JWT

## Extensiones Futuras

- [ ] Paginación en listados
- [ ] Filtros y búsqueda
- [ ] Asignación de tareas a usuarios
- [ ] Fechas de vencimiento
- [ ] Notificaciones en tiempo real
- [ ] Integración con sistemas externos
- [ ] API de reporting
- [ ] Métricas y dashboard

## Tecnologías Utilizadas

### **Backend**
- **Java 17** - Runtime moderno con características avanzadas
- **Spring Boot 3** - Framework de aplicaciones robuste
- **Spring Security** - Autenticación y autorización empresarial
- **Spring Data JPA** - Persistencia de datos simplificada
- **JWT (jjwt)** - Tokens de autenticación seguros
- **PostgreSQL/H2** - Bases de datos relacionales

### **Frontend Moderno**
- **HTML5** - Estructura semántica moderna
- **CSS3** - Estilos avanzados con:
  - Variables CSS para consistencia de tema
  - Flexbox y Grid para layouts responsivos
  - Animaciones y transiciones suaves
  - Modo oscuro/claro dinámico
- **JavaScript ES6+** - Funcionalidad moderna con:
  - Async/await para operaciones asíncronas
  - Módulos y clases ES6
  - Fetch API para comunicación con servidor
  - LocalStorage para persistencia de preferencias
- **FontAwesome 6** - Iconografía profesional
- **Google Fonts (Inter)** - Tipografía moderna y legible

### **Arquitectura y Patrones**
- **Clean Architecture** - Separación de responsabilidades
- **Hexagonal Architecture** - Puertos y adaptadores
- **Domain-Driven Design** - Modelado centrado en el dominio
- **CQRS** - Separación de comandos y consultas
- **Repository Pattern** - Abstracción de persistencia

### **Testing y Calidad**
- **JUnit 5** - Framework de testing moderno
- **Mockito** - Mocking para tests unitarios
- **Maven** - Gestión de dependencias y build
- **SonarQube Ready** - Análisis de código estático

### **DevOps y Deployment**
- **Docker** - Contenerización de aplicaciones
- **Docker Compose** - Orquestación de servicios
- **Maven Wrapper** - Build reproducible
- **Multi-stage Dockerfile** - Optimización de imágenes

### **Documentación y API**
- **Swagger/OpenAPI 3** - Documentación interactiva de API
- **Javadoc** - Documentación de código
- **README completo** - Guías de instalación y uso

## Contacto

Para preguntas o sugerencias, por favor crear un issue en el repositorio.
