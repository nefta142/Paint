
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

public class PoligonoRegular extends Figura {

    private int centroX;
    private int centroY;
    private int verticeX;
    private int verticeY;
    private int lados;

    public PoligonoRegular(int centroX, int centroY, int verticeX, int verticeY, int lados, Color colorBorde, Color colorRelleno, boolean relleno) {
        super(colorBorde, colorRelleno, relleno);
        this.centroX = centroX;
        this.centroY = centroY;
        this.verticeX = verticeX;
        this.verticeY = verticeY;
        this.lados = lados;
    }

    public int getCentroX() {
        return centroX;
    }

    public int getCentroY() {
        return centroY;
    }

    public int getVerticeX() {
        return verticeX;
    }

    public int getVerticeY() {
        return verticeY;
    }

    public int getLados() {
        return lados;
    }

    @Override
    public void dibujar(Graphics2D g) {
        Polygon poligono = crearPoligono();

        if (relleno && colorRelleno != null) {
            g.setColor(colorRelleno);
            g.fillPolygon(poligono);
        }
        g.setColor(colorBorde);
        g.drawPolygon(poligono);
    }

    private Polygon crearPoligono() {
        Polygon poligono = new Polygon();

        double radio = Math.sqrt(Math.pow(verticeX - centroX, 2) + Math.pow(verticeY - centroY, 2));
        double anguloInicial = Math.atan2(verticeY - centroY, verticeX - centroX);

        for (int t = 0; t < lados; t++) {
            double angulo = anguloInicial + t * 2 * Math.PI / lados;
            int x = (int) Math.round(centroX + radio * Math.cos(angulo));
            int y = (int) Math.round(centroY + radio * Math.sin(angulo));

            poligono.addPoint(x, y);
        }

        return poligono;
    }

    @Override
    public String toSVG() {
        String borde = ConversorColor.colorToHex(colorBorde);
        String fill = "none";

        if (relleno && colorRelleno != null) {
            fill = ConversorColor.colorToHex(colorRelleno);
        }

        java.awt.Polygon poligono = crearPoligono();

        String puntos = "";

        for (int i = 0; i < poligono.npoints; i++) {
            puntos += poligono.xpoints[i] + "," + poligono.ypoints[i] + " ";
        }

        return "<polygon points=\"" + puntos.trim()
                + "\" stroke=\"" + borde
                + "\" stroke-width=\"2\" fill=\"" + fill + "\" />";
    }
}
