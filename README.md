# chess-software

Sistema de salas para jugar al ajedrez entre dos usuarios, con un **frontend** y un **backend**
separados, y arquitectura hexagonal en ambos.

Proyecto de Ingeniería de Software 2 · Escuela de Ingeniería Informática · ULPGC.

> En construcción. Este README se va completando a medida que avanza el proyecto.

## 1. Objetivo de la entrega

- Un frontend con tablero de ajedrez donde crear una sala, unirse a una existente y jugar.
- Un backend ejecutable por separado que coordina salas y partidas, valida los movimientos
  y registra las partidas para poder consultarlas y reproducirlas después.
- Un mecanismo para poner en contacto a dos usuarios mediante un código de sala.

## 2. Cómo compilar y ejecutar

### 2.1. Dependencias

| Herramienta | Versión | Para qué |
|---|---|---|
| JDK | 21 | Compilar y ejecutar el backend |
| Maven | 3.9.9, vía Maven Wrapper | No hace falta instalarlo: `mvnw` lo descarga |
| JUnit | 5.10.2 | Solo pruebas |

### 2.2. Backend

Desde la carpeta `backend/`:

```bash
# Linux / macOS / Git Bash
./mvnw test

# Windows (cmd o PowerShell)
mvnw.cmd test
```

Si `java` no está en el `PATH`, define antes `JAVA_HOME` apuntando a un JDK 21.

## 3. Estructura del repositorio

```
chess-software/
├── backend/    aplicación Java (Maven)
├── docs/       capturas y material del README
└── README.md
```
