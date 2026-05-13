
import java.awt.Color;

public class ConversorColor {
     public static String colorToHex(Color color) {
        if (color == null) {
            return null;
        }

        return String.format("#%02x%02x%02x",
                color.getRed(),
                color.getGreen(),
                color.getBlue()
        );
    }

    public static Color hexToColor(String hex) {
        if (hex == null || hex.isEmpty()) {
            return null;
        }

        return Color.decode(hex);
    }
}
