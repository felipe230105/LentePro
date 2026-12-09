# LentePro

Sistema de gestión de arriendos de equipos audiovisuales en Java, JavaFX y Maven con persistencia JDBC/DAO.

## Integrantes
- Mauricio Vasquez
- Felipe Opazo
- Tomas Oyarce

## Estructura
- `src/main/java/com/example/lentepro/` — `model`, `dao`, `connection`, `controller` y `scripSQL/lenteProMV.sql`
- `src/main/resources/com/example/lentepro/` — `principal-view.fxml`, `formulario-view.fxml` y `estilos.css`
- `pom.xml`, `mvnw`, `mvnw.cmd` — configuración Maven

## Poner en marcha
1. Clonar el repositorio o descargar el ZIP desde GitHub y abrir el proyecto en el IDE.
2. Ejecutar `src/main/java/com/example/lentepro/scripSQL/lenteProMV.sql` en el gestor de base de datos.
4. Ajustar credenciales en `ConexionBD.java` si es requerido.
5. Ejecutar desde `Launcher.java`.
