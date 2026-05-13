import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
public class ConexionDB {
    private static final String URL_SERVIDOR = "jdbc:mysql://localhost:3306/";
    private static final String URL_DB = "jdbc:mysql://localhost:3306/Paint";
    private static final String USER = "root";
    private static final String PASS = "";
    
    public static Connection conectarServidor() throws SQLException {
        return DriverManager.getConnection(URL_SERVIDOR, USER, PASS);
    }

    public static Connection conectarBD() throws SQLException {
        return DriverManager.getConnection(URL_DB, USER, PASS);
    }
    
    
    public void crearDByTablas() {
        crearDB();
        crearTablas();
    }

    private void crearDB() {
        String sql = "CREATE DATABASE IF NOT EXISTS Paint";
        try (Connection conexion = ConexionDB.conectarBD(); Statement sentencia = conexion.createStatement()) {

            sentencia.executeUpdate(sql);
            System.out.println("Base de datos Paint creada o ya existente.");

        } catch (SQLException e) {
            System.out.println("Error creando la base de datos: " + e.getMessage());
        }
    }

    private void crearTablas() {
        String tablaDibujos = """
            CREATE TABLE IF NOT EXISTS dibujos (
                id INT AUTO_INCREMENT PRIMARY KEY,
                nombre VARCHAR(100) NOT NULL,
                fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;

        String tablaFiguras = """
            CREATE TABLE IF NOT EXISTS figuras (
                id INT AUTO_INCREMENT PRIMARY KEY,
                dibujo_id INT NOT NULL,
                tipo VARCHAR(30) NOT NULL,
                orden_figura INT NOT NULL,
                color_borde VARCHAR(20) NOT NULL,
                color_relleno VARCHAR(20),
                relleno BOOLEAN NOT NULL,
                FOREIGN KEY (dibujo_id) REFERENCES dibujos(id) ON DELETE CASCADE
            )
        """;

        String tablaPuntos = """
            CREATE TABLE IF NOT EXISTS puntos_figura (
                id INT AUTO_INCREMENT PRIMARY KEY,
                figura_id INT NOT NULL,
                x INT NOT NULL,
                y INT NOT NULL,
                orden_punto INT NOT NULL,
                FOREIGN KEY (figura_id) REFERENCES figuras(id) ON DELETE CASCADE
            )
        """;

        String tablaPoligonosRegulares = """
            CREATE TABLE IF NOT EXISTS poligonos_regulares (
                figura_id INT PRIMARY KEY,
                lados INT NOT NULL,
                FOREIGN KEY (figura_id) REFERENCES figuras(id) ON DELETE CASCADE
            )
        """;

        try (Connection conexion = ConexionDB.conectarBD(); Statement sentencia = conexion.createStatement()) {

            sentencia.executeUpdate(tablaDibujos);
            sentencia.executeUpdate(tablaFiguras);
            sentencia.executeUpdate(tablaPuntos);
            sentencia.executeUpdate(tablaPoligonosRegulares);

            System.out.println("Tablas creadas o ya existentes.");

        } catch (SQLException e) {
            System.out.println("Error creando las tablas: " + e.getMessage());
        }
    }
}
