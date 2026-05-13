
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;

public class ModeloPaint {

    public void guardarDibujo(String nombre, ArrayList<Figura> figuras) {
        String sqlDibujo = "INSERT INTO dibujos (nombre) VALUES (?)";

        try (Connection conexion = ConexionDB.conectarBD(); PreparedStatement psDibujo = conexion.prepareStatement(sqlDibujo, Statement.RETURN_GENERATED_KEYS)) {

            psDibujo.setString(1, nombre);
            psDibujo.executeUpdate();

            ResultSet rs = psDibujo.getGeneratedKeys();

            if (rs.next()) {
                int idDibujo = rs.getInt(1);

                FiguraDB figuradb = new FiguraDB();

                for (int i = 0; i < figuras.size(); i++) {
                    figuradb.guardarFigura(conexion, idDibujo, figuras.get(i), i);
                }

                System.out.println("Dibujo guardado correctamente.");
            }

        } catch (Exception e) {
            System.out.println("Error guardando dibujo: " + e.getMessage());
        }
    }

    public ArrayList<String> obtenerNombreDibujo() {
        ArrayList<String> lista = new ArrayList<>();

        String sql = "SELECT nombre FROM dibujos ORDER BY fecha_creacion DESC";

        try (Connection conexion = ConexionDB.conectarBD(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(rs.getString("nombre"));
            }

        } catch (Exception e) {
            System.out.println("Error obteniendo dibujos: " + e.getMessage());
        }
        return lista;
    }

    public int obtenerIdDibujoPorNombre(String nombre) {
        String sql = "SELECT id FROM dibujos WHERE nombre = ? ORDER BY fecha_creacion DESC LIMIT 1";

        try (Connection conexion = ConexionDB.conectarBD(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nombre);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }

        } catch (Exception e) {
            System.out.println("Error obteniendo id del dibujo: " + e.getMessage());
        }

        return -1;
    }

    public ArrayList<Figura> cargarDibujo(String nombreDibujo) {
        ArrayList<Figura> figuras = new ArrayList<>();

        int idDibujo = obtenerIdDibujoPorNombre(nombreDibujo);

        if (idDibujo == -1) {
            System.out.println("No se encontró el dibujo: " + nombreDibujo);
            return figuras;
        }

        String sql = """
        SELECT id, tipo, color_borde, color_relleno, relleno
        FROM figuras
        WHERE dibujo_id = ?
        ORDER BY orden_figura ASC
    """;

        try (Connection conexion = ConexionDB.conectarBD(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idDibujo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idFigura = rs.getInt("id");
                    String tipo = rs.getString("tipo");

                    Color colorBorde = ConversorColor.hexToColor(rs.getString("color_borde"));
                    Color colorRelleno = ConversorColor.hexToColor(rs.getString("color_relleno"));
                    boolean relleno = rs.getBoolean("relleno");

                    FiguraDB figuradb = new FiguraDB();

                    Figura figura = figuradb.reconstruirFigura(
                            conexion,
                            idFigura,
                            tipo,
                            colorBorde,
                            colorRelleno,
                            relleno
                    );

                    if (figura != null) {
                        figuras.add(figura);
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error cargando dibujo: " + e.getMessage());
        }

        return figuras;
    }

    public boolean borrarDibujo(String nombreDibujo) {
        int idDibujo = obtenerIdDibujoPorNombre(nombreDibujo);

        if (idDibujo == -1) {
            System.out.println("No se encontró el dibujo: " + nombreDibujo);
            return false;
        }

        String sql = "DELETE FROM dibujos WHERE id = ?";

        try (Connection conexion = ConexionDB.conectarBD(); PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idDibujo);

            int filasAfectadas = ps.executeUpdate();

            return filasAfectadas > 0;

        } catch (Exception e) {
            System.out.println("Error borrando dibujo: " + e.getMessage());
            return false;
        }
    }

    public boolean modificarDibujo(String nombreDibujo, ArrayList<Figura> figuras) {
        int idDibujo = obtenerIdDibujoPorNombre(nombreDibujo);

        if (idDibujo == -1) {
            System.out.println("No se encontró el dibujo: " + nombreDibujo);
            return false;
        }

        String sqlBorrarFiguras = "DELETE FROM figuras WHERE dibujo_id = ?";

        try (Connection conexion = ConexionDB.conectarBD(); PreparedStatement psBorrar = conexion.prepareStatement(sqlBorrarFiguras)) {

            psBorrar.setInt(1, idDibujo);
            psBorrar.executeUpdate();

            FiguraDB figuradb = new FiguraDB();

            for (int i = 0; i < figuras.size(); i++) {
                figuradb.guardarFigura(conexion, idDibujo, figuras.get(i), i);
            }

            return true;

        } catch (Exception e) {
            System.out.println("Error modificando dibujo: " + e.getMessage());
            return false;
        }
    }

}
