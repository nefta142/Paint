
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import javax.swing.JPanel;

public class PanelLienzo extends JPanel {

    private ArrayList<Figura> figuras;

    public PanelLienzo() {
        figuras = new ArrayList<>();
        setBackground(java.awt.Color.WHITE);
    }
    
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2 = (Graphics2D) g;
        
        for (Figura x : figuras) {
            x.dibujar(g2);
        }
    }
    
    public void agregarFigura(Figura f){
        figuras.add(f);
        repaint();
    }
    public void limpiar(){
        figuras.clear();
        repaint();
    }
    
    public ArrayList<Figura> getFiguras(){
        return figuras;
    }
}
