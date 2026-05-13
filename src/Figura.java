
import java.awt.Color;
import java.awt.Graphics2D;

public abstract class Figura {
    protected Color colorBorde;
    protected Color colorRelleno;
    protected boolean relleno;

    public Figura(Color colorBorde, Color colorRelleno, boolean relleno) {
        this.colorBorde = colorBorde;
        this.colorRelleno = colorRelleno;
        this.relleno = relleno;
    }

    public Color getColorBorde() {
        return colorBorde;
    }

    public Color getColorRelleno() {
        return colorRelleno;
    }

    public boolean isRelleno() {
        return relleno;
    }
    
    public abstract void dibujar(Graphics2D g);
    
    public abstract String toSVG();
}
