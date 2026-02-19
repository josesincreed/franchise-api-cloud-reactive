# Franchise API – Spring Boot Reactive + AWS Cloud Deployment

## 📌 Overview

Esta solución implementa una API para gestionar franquicias, sucursales y productos con control de stock, desarrollada en **Spring Boot con WebFlux** y desplegada completamente en **AWS utilizando CloudFormation como Infraestructura como Código (IaC)**.

La arquitectura está diseñada bajo principios cloud-native, utilizando programación reactiva no bloqueante y DynamoDB con diseño **Single Table + Global Secondary Indexes (GSI)** para consultas eficientes sin operaciones de tipo `Scan`.

---

# 🚀 Tecnologías utilizadas

- Java 21 (21.0.7)
- Spring Boot 3.5.x
- Spring WebFlux (programación reactiva)
- AWS SDK v2
- DynamoDbAsyncClient
- Docker (multi-stage build)
- Amazon DynamoDB
- Amazon ECR
- Amazon ECS Fargate
- Application Load Balancer
- AWS CloudFormation
- Swagger / OpenAPI

---

# 🧠 Arquitectura Técnica

## 🔹 Programación Reactiva

Se utilizó **Spring WebFlux** para manejar flujos no bloqueantes usando `Mono` y `Flux`, ideal para arquitecturas cloud y alta concurrencia.

La integración con DynamoDB se realizó mediante:

DynamoDbAsyncClient

### ¿Por qué?

- Async = No bloqueante
- Compatible con Reactor
- Escalable en entornos cloud
- Ideal para ECS

Ejemplo clave:

```java
Mono.fromFuture(dynamoDbAsyncClient.putItem(request))
```

Estamos convirtiendo un `Future` en un `Mono`, manteniendo el flujo completamente no bloqueante.

En términos técnicos:

> “Integré DynamoDbAsyncClient usando Mono.fromFuture para mantener consistencia con el modelo reactivo de WebFlux.”

---

# 🗄 Diseño de Persistencia – DynamoDB

Se implementó un **Single Table Design** con la siguiente estructura:

PK: FRANCHISE#{franchiseId}  
SK: METADATA | BRANCH#{branchId} | PRODUCT#{productId}

Atributos relevantes:

- branchId
- name
- stock

---

## 📊 Consultas implementadas

### 1️⃣ Obtener todas las franquicias
Se utiliza un GSI para evitar operaciones `Scan`.

### 2️⃣ Obtener sucursales por franquicia
Consulta por PK usando `begins_with("BRANCH#")`.

### 3️⃣ Obtener productos por sucursal
Se utiliza un GSI con:

- Partition Key: branchId
- Sort Key: SK (PRODUCT#)

---

# 🔎 Endpoint: Top Stock por Franquicia

Proceso:

1️⃣ Query por PK (trae todos los items de la franquicia)  
2️⃣ Filtrar solo los que empiezan con PRODUCT#  
3️⃣ Agrupar por branchId  
4️⃣ Tomar el producto con mayor stock por sucursal

Implementado usando:

- Flux
- collectList
- Stream
- Collectors.groupingBy
- Comparator.max

Esto es programación funcional aplicada sobre flujo reactivo.

---

# 🚫 Evitamos Scan

Se implementaron **3 Global Secondary Indexes (GSI)** para evitar operaciones costosas tipo `Scan`:

- GSI1 → Listar franquicias
- GSI2 → Listar sucursales por franquicia
- GSI3 → Listar productos por sucursal

Esto mejora rendimiento y reduce costos en DynamoDB.

---

# 🐳 Docker

Se utilizó un Dockerfile multi-stage:

- Etapa 1 → Build con Maven
- Etapa 2 → Runtime ligero

Esto optimiza tamaño de imagen y seguridad.

---

# ☁ Infraestructura en AWS

La solución fue desplegada completamente en AWS utilizando CloudFormation como infraestructura como código.

Incluye:

- DynamoDB (con GSIs)
- ECR (repositorio de imágenes)
- ECS Fargate
- Application Load Balancer
- Security Groups
- IAM Roles (ExecutionRole + TaskRole)

La API fue:

- Containerizada con Docker
- Publicada en Amazon ECR
- Ejecutada en Amazon ECS Fargate
- Expuesta mediante un Application Load Balancer

---

# 🔐 Seguridad

Se implementaron roles IAM diferenciando:

- ExecutionRole
- TaskRole

Para acceso seguro a recursos AWS.

Además se utilizó:

UpdateExpression + ExpressionAttributeNames

Para evitar conflictos con palabras reservadas como `name` en DynamoDB.

---

# 📘 Swagger – API pública

Swagger está disponible públicamente en:

http://franchise-api-alb-537852366.us-east-1.elb.amazonaws.com/swagger-ui.html

Permite probar todos los endpoints directamente desde el navegador.

---

# 📦 Endpoints Implementados

✔ Crear franquicia  
✔ Crear sucursal  
✔ Crear producto  
✔ Eliminar producto  
✔ Actualizar stock  
✔ Actualizar nombre de franquicia  
✔ Actualizar nombre de sucursal  
✔ Actualizar nombre de producto  
✔ Obtener producto con mayor stock por sucursal  
✔ Listar franquicias  
✔ Listar sucursales por franquicia  
✔ Listar productos por sucursal  
✔ Health check

---

# 🛠 Cómo ejecutar en entorno local

## 🔹 Prerrequisitos

- Java 21
- Maven
- Docker (opcional)
- AWS CLI configurado
- Credenciales AWS con acceso a DynamoDB

---

## 🔹 Clonar repositorio

```bash
git clone <repo>
cd franchise-api
```

---

## 🔹 Configuración

Archivo:

src/main/resources/application.yml

Debe contener:

```yaml
aws:
  region: us-east-1
  dynamodb:
    table-name: FranchiseTableV2
```

---

## 🔹 Ejecutar aplicación

```bash
mvn spring-boot:run
```

La aplicación iniciará en:

http://localhost:8080

Swagger local:

http://localhost:8080/swagger-ui.html

---

## 🔹 Ejecutar con Docker

```bash
mvn clean package
docker build -t franchise-api .
docker run -p 8080:8080 franchise-api
```

---

# 🚀 Cómo desplegar en AWS

## 1️⃣ Deploy infraestructura

```bash
aws cloudformation deploy \
  --template-file infrastructure/cloudformation.yaml \
  --stack-name franchise-api-stack \
  --capabilities CAPABILITY_NAMED_IAM
```

---

## 2️⃣ Build + Push imagen

```bash
mvn clean package
docker build -t franchise-api .
docker tag franchise-api:latest <ECR_URI>:latest
docker push <ECR_URI>:latest
```

---

## 3️⃣ Forzar nuevo deployment en ECS

```bash
aws ecs update-service \
  --cluster franchise-api-cluster \
  --service <service-name> \
  --force-new-deployment
```

---

# 🏆 Decisiones Técnicas

- WebFlux → Arquitectura no bloqueante
- DynamoDbAsyncClient → Integración reactiva real
- Single Table Design → Modelo escalable
- GSI → Evitar Scan y mejorar rendimiento
- ECS Fargate → Serverless container runtime
- CloudFormation → Infraestructura reproducible
- Docker multi-stage → Imagen optimizada
- ALB → Exposición pública segura

---

# 📌 Conclusión

La solución cumple todos los criterios de aceptación y puntos extra:

✔ Persistencia real en nube  
✔ Programación reactiva  
✔ Docker  
✔ Infraestructura como código  
✔ Despliegue completo en AWS  
✔ Optimización de consultas con GSI  
✔ Documentación clara para ejecución local  
