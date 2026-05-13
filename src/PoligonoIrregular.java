
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.ArrayList;

public class PoligonoIrregular extends Figura {

    private ArrayList<Integer> puntosX;
    private ArrayList<Integer> puntosY;

    public PoligonoIrregular(ArrayList<Integer> puntosX, ArrayList<Integer> puntosY, Color colorBorde, Color colorRelleno, boolean relleno) {
        super(colorBorde, colorRelleno, relleno);
        this.puntosX = new ArrayList<>(puntosX);
        this.puntosY = new ArrayList<>(puntosY);
    }

    public ArrayList<Integer> getPuntosX() {
        return puntosX;
    }

    public ArrayList<Integer> getPuntosY() {
        return puntosY;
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

        for (int t = 0; t < puntosX.size(); t++) {
            poligono.addPoint(puntosX.get(t), puntosY.get(t));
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

        String puntos = "";

        for (int i = 0; i < puntosX.size(); i++) {
            puntos += puntosX.get(i) + "," + puntosY.get(i) + " ";
        }

        return "<polygon points=\"" + puntos.trim()
                + "\" stroke=\"" + borde
                + "\" stroke-width=\"2\" fill=\"" + fill + "\" />";
    }
}
