
import java.awt.Color;
import java.awt.Graphics2D;

public class Recta extends Figura {

    private int x1;
    private int y1;
    private int x2;
    private int y2;

    public Recta(int x1, int y1, int x2, int y2, Color colorBorde) {
        super(colorBorde, null, false);
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    public int getX1() {
        return x1;
    }

    public int getY1() {
        return y1;
    }

    public int getX2() {
        return x2;
    }

    public int getY2() {
        return y2;
    }

    @Override
    public void dibujar(Graphics2D g) {
        g.setColor(colorBorde);
        g.drawLine(x1, y1, x2, y2);
    }

    @Override
    public String toSVG() {
        String color = ConversorColor.colorToHex(colorBorde);

        return "<line x1=\"" + x1 + "\" y1=\"" + y1
                + "\" x2=\"" + x2 + "\" y2=\"" + y2
                + "\" stroke=\"" + color + "\" stroke-width=\"2\" />";
    }

}
