import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class GeneradorSVG {

    public static boolean generarSVG(ArrayList<Figura> figuras, String rutaArchivo, int ancho, int alto) {
        StringBuilder svg = new StringBuilder();

        svg.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        svg.append("<svg width=\"").append(ancho).append("\" height=\"").append(alto)
                .append("\" xmlns=\"http://www.w3.org/2000/svg\">\n");

        svg.append("<rect width=\"100%\" height=\"100%\" fill=\"white\" />\n");

        for (Figura figura : figuras) {
            svg.append(figura.toSVG()).append("\n");
        }

        svg.append("</svg>");

        try (FileWriter fw = new FileWriter(rutaArchivo)) {
            fw.write(svg.toString());
            return true;
        } catch (IOException e) {
            System.out.println("Error generando SVG: " + e.getMessage());
            return false;
        }
    }
}
