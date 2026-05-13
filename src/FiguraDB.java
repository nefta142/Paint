
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;

public class FiguraDB {

    void guardarFigura(Connection conexion, int idDibujo, Figura figura, int orden) throws Exception {
        String tipo = obtenerTipoFigura(figura);

        String sqlFigura = """
        INSERT INTO figuras 
        (dibujo_id, tipo, orden_figura, color_borde, color_relleno, relleno)
        VALUES (?, ?, ?, ?, ?, ?)
    """;

        try (PreparedStatement psFigura = conexion.prepareStatement(sqlFigura, Statement.RETURN_GENERATED_KEYS)) {
            psFigura.setInt(1, idDibujo);
            psFigura.setString(2, tipo);
            psFigura.setInt(3, orden);
            psFigura.setString(4, ConversorColor.colorToHex(figura.getColorBorde()));
            psFigura.setString(5, ConversorColor.colorToHex(figura.getColorRelleno()));
            psFigura.setBoolean(6, figura.isRelleno());

            psFigura.executeUpdate();

            ResultSet rs = psFigura.getGeneratedKeys();

            if (rs.next()) {
                int idFigura = rs.getInt(1);
                guardarDatosSegunFigura(conexion, idFigura, figura);
            }
        }
    }

    private String obtenerTipoFigura(Figura figura) {
        if (figura instanceof Punto) {
            return "Punto";
        } else if (figura instanceof Recta) {
            return "Recta";
        } else if (figura instanceof Circunferencia) {
            return "Circunferencia";
        } else if (figura instanceof PoligonoRegular) {
            return "PoligonoRegular";
        } else if (figura instanceof PoligonoIrregular) {
            return "PoligonoIrregular";
        }

        return "Desconocida";
    }

    private void guardarDatosSegunFigura(Connection conexion, int idFigura, Figura figura) throws Exception {
        if (figura instanceof Punto p) {
            guardarPunto(conexion, idFigura, p.getX(), p.getY(), 0);

        } else if (figura instanceof Recta r) {
            guardarPunto(conexion, idFigura, r.getX1(), r.getY1(), 0);
            guardarPunto(conexion, idFigura, r.getX2(), r.getY2(), 1);

        } else if (figura instanceof Circunferencia c) {
            guardarPunto(conexion, idFigura, c.getCentroX(), c.getCentroY(), 0);
            guardarPunto(conexion, idFigura, c.getCentroX() + c.getRadio(), c.getCentroY(), 1);

        } else if (figura instanceof PoligonoRegular pr) {
            guardarPunto(conexion, idFigura, pr.getCentroX(), pr.getCentroY(), 0);
            guardarPunto(conexion, idFigura, pr.getVerticeX(), pr.getVerticeY(), 1);
            guardarPoligonoRegular(conexion, idFigura, pr.getLados());

        } else if (figura instanceof PoligonoIrregular pi) {
            ArrayList<Integer> puntosX = pi.getPuntosX();
            ArrayList<Integer> puntosY = pi.getPuntosY();

            for (int i = 0; i < puntosX.size(); i++) {
                guardarPunto(conexion, idFigura, puntosX.get(i), puntosY.get(i), i);
            }
        }
    }

    private void guardarPunto(Connection conexion, int idFigura, int x, int y, int ordenPunto) throws Exception {
        String sql = """
        INSERT INTO puntos_figura 
        (figura_id, x, y, orden_punto)
        VALUES (?, ?, ?, ?)
    """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idFigura);
            ps.setInt(2, x);
            ps.setInt(3, y);
            ps.setInt(4, ordenPunto);

            ps.executeUpdate();
        }
    }

    private void guardarPoligonoRegular(Connection conexion, int idFigura, int lados) throws Exception {
        String sql = """
        INSERT INTO poligonos_regulares 
        (figura_id, lados)
        VALUES (?, ?)
    """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idFigura);
            ps.setInt(2, lados);

            ps.executeUpdate();
        }
    }

    Figura reconstruirFigura(Connection conexion, int idFigura, String tipo,
            Color colorBorde, Color colorRelleno, boolean relleno) throws Exception {

        ArrayList<java.awt.Point> puntos = obtenerPuntosFigura(conexion, idFigura);

        switch (tipo) {
            case "Punto":
                if (puntos.size() >= 1) {
                    java.awt.Point p = puntos.get(0);
                    return new Punto(p.x, p.y, colorBorde);
                }
                break;

            case "Recta":
                if (puntos.size() >= 2) {
                    java.awt.Point p1 = puntos.get(0);
                    java.awt.Point p2 = puntos.get(1);
                    return new Recta(p1.x, p1.y, p2.x, p2.y, colorBorde);
                }
                break;

            case "Circunferencia":
                if (puntos.size() >= 2) {
                    java.awt.Point centro = puntos.get(0);
                    java.awt.Point puntoRadio = puntos.get(1);

                    int radio = (int) Math.sqrt(
                            Math.pow(puntoRadio.x - centro.x, 2)
                            + Math.pow(puntoRadio.y - centro.y, 2)
                    );

                    return new Circunferencia(
                            centro.x,
                            centro.y,
                            radio,
                            colorBorde,
                            colorRelleno,
                            relleno
                    );
                }
                break;

            case "PoligonoRegular":
                if (puntos.size() >= 2) {
                    java.awt.Point centro = puntos.get(0);
                    java.awt.Point vertice = puntos.get(1);

                    int lados = obtenerLadosPoligonoRegular(conexion, idFigura);

                    return new PoligonoRegular(
                            centro.x,
                            centro.y,
                            vertice.x,
                            vertice.y,
                            lados,
                            colorBorde,
                            colorRelleno,
                            relleno
                    );
                }
                break;

            case "PoligonoIrregular":
                ArrayList<Integer> puntosX = new ArrayList<>();
                ArrayList<Integer> puntosY = new ArrayList<>();

                for (java.awt.Point p : puntos) {
                    puntosX.add(p.x);
                    puntosY.add(p.y);
                }

                return new PoligonoIrregular(
                        puntosX,
                        puntosY,
                        colorBorde,
                        colorRelleno,
                        relleno
                );
        }

        return null;
    }

    private ArrayList<java.awt.Point> obtenerPuntosFigura(Connection conexion, int idFigura) throws Exception {
        ArrayList<java.awt.Point> puntos = new ArrayList<>();

        String sql = """
        SELECT x, y
        FROM puntos_figura
        WHERE figura_id = ?
        ORDER BY orden_punto ASC
    """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idFigura);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int x = rs.getInt("x");
                    int y = rs.getInt("y");

                    puntos.add(new java.awt.Point(x, y));
                }
            }
        }

        return puntos;
    }
    
    private int obtenerLadosPoligonoRegular(Connection conexion, int idFigura) throws Exception {
        String sql = "SELECT lados FROM poligonos_regulares WHERE figura_id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idFigura);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("lados");
                }
            }
        }

        return 3;
    }
}
