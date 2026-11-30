# Proyecto Maven con Java 23 y JUnit 5

Este es un proyecto base configurado para **Java 23** utilizando **Apache Maven** y **JUnit 5** (Jupiter).

## 🚀 Requisitos

- **JDK 23** instalado y configurado en el PATH (`java -version`).
- **Apache Maven 3.8+** instalado (`mvn -version`).

## 📁 Estructura del Proyecto

```text
java23-maven-app/
├── pom.xml
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   └── java/
    │       └── com/
    │           └── example/
    │               └── App.java
    └── test/
        └── java/
            └── com/
                └── example/
                    └── AppTest.java
```

## 🛠️ Comandos Comunes

- **Compilar el proyecto:**
  ```bash
  mvn clean compile
  ```

- **Ejecutar pruebas unitarias (JUnit 5):**
  ```bash
  mvn test
  ```

- **Empaquetar en un archivo JAR:**
  ```bash
  mvn clean package
  ```

- **Ejecutar la aplicación empaquetada:**
  ```bash
  java -jar target/java23-maven-app-1.0.0-SNAPSHOT.jar
  ```

