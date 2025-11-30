# Gestión de Recursos Digitales y Categorías

Este proyecto es una aplicación web backend desarrollada con Spring Boot y Thymeleaf para la administración de recursos digitales clasificados por categorías. Implementa operaciones CRUD, eliminación lógica y filtrado de datos.

## Requisitos del Sistema

Para compilar y ejecutar esta aplicación, necesitarás los siguientes componentes instalados:

* **Lenguaje:** Java Development Kit (JDK) 17 o superior.
* **Gestor de Dependencias:** Apache Maven 3.x.
* **Base de Datos:** MySQL 8.x.

## Pasos de Instalación y Ejecución

Sigue estos pasos para poner el proyecto en marcha:

### 1. Configuración de la Base de Datos
1.  Crea una base de datos con el nombre `ec3`.
2.  Ejecuta el script SQL para crear las tablas `categoria` y `recursodigital`:


CREATE DATABASE IF NOT EXISTS ec3;
USE ec3;

DROP TABLE IF EXISTS recursodigital;
DROP TABLE IF EXISTS categoria;

CREATE TABLE categoria (
    id_categoria BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    estado CHAR(1) NOT NULL,
    CONSTRAINT chk_estado_categoria CHECK (estado IN ('A', 'I'))
);

CREATE TABLE recursodigital (
    id_recurso BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    url_ruta VARCHAR(500) NOT NULL,
    descripcion TEXT,
    estado CHAR(1) NOT NULL,
    id_categoria BIGINT NOT NULL,
    
    CONSTRAINT chk_estado_recurso CHECK (estado IN ('A', 'I')),
    
    FOREIGN KEY (id_categoria) REFERENCES categoria(id_categoria)
);



### 2. Configuración del Proyecto
1.  Clona el repositorio desde GitHub: `git clone https://docs.github.com/es/repositories/creating-and-managing-repositories/quickstart-for-repositories`
2.  Abre el proyecto en tu IDE (IntelliJ, Eclipse, apache, etc.).
3.  Asegúrate de que el archivo `application.properties` tenga las credenciales correctas para tu MySQL:
spring.application.name=ec3-nuevo
server.port=9090

spring.datasource.username=root
spring.datasource.password=123456
spring.datasource.url=jdbc:mysql://localhost:3306/ec3

spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true


### 3. Ejecución
1.  Abre la terminal en la carpeta raíz del proyecto.
2.  Ejecuta el proyecto usando Maven:
    ```bash
    mvn spring-boot:run
    ```
3.  Una vez iniciado el servidor, accede a la aplicación en el navegador:
    **Ruta Inicial:** `http://localhost:8090/categorias`

## 👤 Autor

| Desarrollador Principal | [Gabriel Anibal Roncal Ruiz] |
| Ciclo / Curso | [5to Ciclo/ Desarrollo de Servicios Web 1] |