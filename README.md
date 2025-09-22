# MS-Pagos - Microservicio de Pagos TechTrend

![CI/CD Status](https://github.com/techtrend/ms-pagos/workflows/CI/CD%20Pipeline%20-%20MS%20Pagos/badge.svg)
![Coverage](https://img.shields.io/codecov/c/github/techtrend/ms-pagos/main)
![Version](https://img.shields.io/badge/version-1.0.0-blue)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-green)

## 📋 Descripción

**MS-Pagos** es un microservicio desarrollado por el equipo TechTrend para la gestión integral de pagos. Implementa una arquitectura robusta siguiendo las mejores prácticas de desarrollo, con cobertura de pruebas superior al 80% y análisis de calidad de código con SonarQube.

## 🏗️ Arquitectura

El microservicio sigue el patrón de arquitectura en capas:

```
├── Controller (REST API)
├── Service (Lógica de Negocio)
├── Repository (Acceso a Datos)
└── Model (Entidades de Dominio)
```

### Componentes Principales

- **Payment**: Entidad principal que representa un pago
- **PaymentStatus**: Enumeración de estados del pago (PENDING, APPROVED, REJECTED, CANCELLED)
- **PaymentService**: Servicio con la lógica de negocio
- **PaymentRepository**: Repositorio JPA para persistencia
- **PaymentController**: Controlador REST con documentación OpenAPI

## 🚀 Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| Java | 17 | Lenguaje de programación |
| Spring Boot | 3.2.0 | Framework principal |
| Spring Data JPA | 3.2.0 | Persistencia de datos |
| H2 Database | 2.2.224 | Base de datos en memoria |
| JUnit 5 | 5.10.1 | Framework de pruebas |
| Mockito | 5.7.0 | Mocking para pruebas |
| JaCoCo | 0.8.8 | Cobertura de código |
| SpringDoc OpenAPI | 2.2.0 | Documentación API |
| Maven | 3.9+ | Gestión de dependencias |

## 📦 Instalación y Configuración

### Prerrequisitos

- Java 17 o superior
- Maven 3.9 o superior
- Git

### Instalación

1. **Clonar el repositorio**
   ```bash
   git clone https://github.com/techtrend/ms-pagos.git
   cd ms-pagos
   ```

2. **Compilar el proyecto**
   ```bash
   mvn clean compile
   ```

3. **Ejecutar pruebas**
   ```bash
   mvn test
   ```

4. **Generar JAR**
   ```bash
   mvn package
   ```

5. **Ejecutar la aplicación**
   ```bash
   java -jar target/ms-pagos-1.0.0.jar
   ```

## 🔧 Configuración

### Variables de Entorno

| Variable | Descripción | Valor por Defecto |
|----------|-------------|-------------------|
| `SERVER_PORT` | Puerto del servidor | `8080` |
| `DB_URL` | URL de la base de datos | `jdbc:h2:mem:testdb` |
| `DB_USERNAME` | Usuario de la base de datos | `sa` |
| `DB_PASSWORD` | Contraseña de la base de datos | `password` |

### Perfiles de Spring

- **default**: Configuración para desarrollo local
- **test**: Configuración para pruebas
- **prod**: Configuración para producción

## 📖 API Documentation

### Endpoints Principales

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/api/v1/payments` | Crear nuevo pago |
| `GET` | `/api/v1/payments` | Obtener todos los pagos |
| `GET` | `/api/v1/payments/{id}` | Obtener pago por ID |
| `GET` | `/api/v1/payments/reference/{ref}` | Obtener pago por referencia |
| `PUT` | `/api/v1/payments/{id}/process` | Procesar pago |
| `PUT` | `/api/v1/payments/{id}/cancel` | Cancelar pago |

### Documentación Interactiva

Una vez ejecutada la aplicación, la documentación OpenAPI estará disponible en:
- **Swagger UI**: http://localhost:8080/api/v1/swagger-ui.html
- **API Docs**: http://localhost:8080/api/v1/v3/api-docs

### Ejemplo de Petición

```json
POST /api/v1/payments
{
    "referenceNumber": "PAY001",
    "amount": 100.50,
    "description": "Pago de servicio",
    "payerEmail": "cliente@example.com"
}
```

### Ejemplo de Respuesta

```json
{
    "id": 1,
    "referenceNumber": "PAY001",
    "amount": 100.50,
    "description": "Pago de servicio",
    "payerEmail": "cliente@example.com",
    "status": "PENDING",
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": null,
    "processedAt": null
}
```

## 🧪 Pruebas

### Ejecución de Pruebas

```bash
# Ejecutar todas las pruebas
mvn test

# Ejecutar solo pruebas unitarias
mvn test -Dtest="*Test"

# Ejecutar con reporte de cobertura
mvn test jacoco:report
```

### Cobertura de Código

El proyecto mantiene una cobertura de código superior al **80%**:

- **Pruebas Unitarias**: Cobertura de servicios y controladores
- **Pruebas de Integración**: Cobertura de repositorios
- **Pruebas Parametrizadas**: Múltiples escenarios de validación

### Estructura de Pruebas

```
src/test/java/
├── controller/
│   └── PaymentControllerTest.java
├── service/impl/
│   └── PaymentServiceImplTest.java
└── repository/
    └── PaymentRepositoryTest.java
```

## 🐳 Docker

### Construcción de Imagen

```bash
# Construir imagen Docker
docker build -t techtrend/ms-pagos:latest .

# Ejecutar contenedor
docker run -p 8080:8080 techtrend/ms-pagos:latest
```

### Docker Compose

```yaml
version: '3.8'
services:
  ms-pagos:
    image: techtrend/ms-pagos:latest
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - SERVER_PORT=8080
```

## 🔄 CI/CD

### GitHub Actions

El proyecto incluye un pipeline completo de CI/CD que ejecuta:

1. **Tests y Análisis de Calidad**
   - Pruebas unitarias y de integración
   - Análisis de cobertura con JaCoCo
   - Verificación de cobertura mínima (80%)

2. **Análisis SonarCloud**
   - Análisis de calidad de código
   - Detección de vulnerabilidades
   - Revisión de código duplicado

3. **Build y Artefactos**
   - Compilación de la aplicación
   - Generación de JAR
   - Subida de artefactos

4. **Seguridad**
   - Escaneo de vulnerabilidades con Trivy
   - Análisis de dependencias

5. **Docker**
   - Build de imagen Docker
   - Push a Docker Hub

### SonarQube

Configuración para análisis local:

```bash
mvn clean verify sonar:sonar \
  -Dsonar.projectKey=ms-pagos \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.login=<your-token>
```

## 📊 Monitoreo y Observabilidad

### Health Checks

- **Endpoint**: `/api/v1/actuator/health`
- **Métricas**: `/api/v1/actuator/metrics`
- **Info**: `/api/v1/actuator/info`

### Logging

El sistema utiliza SLF4J con Logback:

```yaml
logging:
  level:
    com.techtrend: DEBUG
    org.springframework.web: DEBUG
```

## 🤝 Contribución

### Flujo de Trabajo

1. Fork del repositorio
2. Crear rama feature: `git checkout -b feature/nueva-funcionalidad`
3. Commit de cambios: `git commit -am 'Agregar nueva funcionalidad'`
4. Push a la rama: `git push origin feature/nueva-funcionalidad`
5. Crear Pull Request

### Estándares de Código

- **Cobertura mínima**: 80%
- **Análisis SonarQube**: Quality Gate debe pasar
- **Convenciones**: Google Java Style Guide
- **Documentación**: JavaDoc para clases y métodos públicos

### Pruebas

- **Naming**: `debe[AccionEsperada]Cuando[Condicion]`
- **Estructura**: Given-When-Then
- **Parametrizadas**: Usar `@ParameterizedTest` para múltiples escenarios

## 📝 Licencia

Este proyecto está licenciado bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para más detalles.

## 👥 Equipo

- **TechTrend Team** - *Desarrollo inicial* - [TechTrend](https://github.com/techtrend)

## 📞 Soporte

Para soporte técnico:
- **Email**: support@techtrend.com
- **Issues**: [GitHub Issues](https://github.com/techtrend/ms-pagos/issues)
- **Wiki**: [Documentación](https://github.com/techtrend/ms-pagos/wiki)

---

⭐ **¡No olvides dar una estrella al proyecto si te fue útil!** ⭐