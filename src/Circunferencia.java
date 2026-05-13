
import java.awt.Color;
import java.awt.Graphics2D;

public class Circunferencia extends Figura {

    private int centroX;
    private int centroY;
    private int radio;

    public Circunferencia(int centroX, int centroY, int radio, Color colorBorde, Color colorRelleno, boolean relleno) {
        super(colorBorde, colorRelleno, relleno);
        this.centroX = centroX;
        this.centroY = centroY;
        this.radio = radio;
    }

    public int getCentroX() {
        return centroX;
    }

    public int getCentroY() {
        return centroY;
    }

    public int getRadio() {
        return radio;
    }

    @Override
    public void dibujar(Graphics2D g) {
        int x = centroX - radio;
        int y = centroY - radio;
        int diametro = radio * 2;

        if (relleno && colorRelleno != null) {
            g.setColor(colorRelleno);
            g.fillOval(x, y, diametro, diametro);
        }
        g.setColor(colorBorde);
        g.drawOval(x, y, diametro, diametro);
    }

    @Override
    public String toSVG() {
        String borde = ConversorColor.colorToHex(colorBorde);
        String fill = "none";

        if (relleno && colorRelleno != null) {
            fill = ConversorColor.colorToHex(colorRelleno);
        }

        return "<circle cx=\"" + centroX + "\" cy=\"" + centroY
                + "\" r=\"" + radio
                + "\" stroke=\"" + borde
                + "\" stroke-width=\"2\" fill=\"" + fill + "\" />";
    }
}
