
import java.awt.Color;
import java.awt.Graphics2D;

public class Punto extends Figura {

    private int x;
    private int y;

    public Punto(int x, int y, Color colorBorde) {
        super(colorBorde, null, false);
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    @Override
    public void dibujar(Graphics2D g) {
        g.setColor(colorBorde);
        g.fillOval(x - 3, y - 3, 6, 6);
    }

    @Override
    public String toSVG() {
        String color = ConversorColor.colorToHex(colorBorde);

        return "<circle cx=\"" + x + "\" cy=\"" + y + "\" r=\"3\" "
                + "fill=\"" + color + "\" />";
    }
}
