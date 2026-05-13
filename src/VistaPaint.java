
import java.awt.Color;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import javax.swing.JColorChooser;
import javax.swing.JOptionPane;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
/**
 *
 * @author nefta
 */
public class VistaPaint extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VistaPaint.class.getName());
    private Color colorBorde = Color.BLACK;
    private Color colorRelleno = Color.WHITE;

    private int primerX;
    private int primerY;
    private boolean segundoClick = false;

    private ArrayList<Integer> puntosIrregularX = new ArrayList<>();
    private ArrayList<Integer> puntosIrregularY = new ArrayList<>();

    private boolean poligoCruzado(ArrayList<Integer> puntosX, ArrayList<Integer> puntosY) {
        int n = puntosX.size();
        for (int t = 0; t < n; t++) {
            int t2 = (t + 1) % n;

            Line2D lado1 = new Line2D.Double(puntosX.get(t), puntosY.get(t), puntosX.get(t2), puntosY.get(t2));
            for (int k = t + 1; k < n; k++) {
                int k2 = (k + 1) % n;

                if (consecutivos(t, t2, k, k2, n)) {
                    continue;
                }
                Line2D lado2 = new Line2D.Double(puntosX.get(k), puntosY.get(k), puntosX.get(k2), puntosY.get(k2));
                if (lado1.intersectsLine(lado2)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean consecutivos(int a1, int a2, int b1, int b2, int n) {
        return a1 == b1 || a1 == b2 || a2 == b1 || a2 == b2;
    }

    private void cargarDibujos() {
        ModeloPaint modelo = new ModeloPaint();

        jCmbDibujos.removeAllItems();

        ArrayList<String> dibujos = modelo.obtenerNombreDibujo();

        if (dibujos.isEmpty()) {
            jCmbDibujos.addItem("Sin dibujos guardados");
        } else {
            for (String nombre : dibujos) {
                jCmbDibujos.addItem(nombre);
            }
        }
    }

    private void cargarDibujo() {
        String nombre = jCmbDibujos.getSelectedItem().toString();

        if (nombre.equals("Sin dibujos guardados")) {
            JOptionPane.showMessageDialog(this, "No hay ningún dibujo seleccionado.");
            return;
        }

        ModeloPaint modelo = new ModeloPaint();
        ArrayList<Figura> figuras = modelo.cargarDibujo(nombre);

        if (figuras.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No se ha podido cargar el dibujo.");
            return;
        }

        PanelLienzo lienzo = (PanelLienzo) JPanelVisualizado;
        lienzo.limpiar();

        for (Figura figura : figuras) {
            lienzo.agregarFigura(figura);
        }

        segundoClick = false;
        puntosIrregularX.clear();
        puntosIrregularY.clear();

        JOptionPane.showMessageDialog(this, "Dibujo cargado correctamente.");
    }

    private void borrarDibujo() {
        String nombre = jCmbDibujos.getSelectedItem().toString();

        if (nombre.equals("Sin dibujos guardados")) {
            JOptionPane.showMessageDialog(this, "No hay ningún dibujo seleccionado.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que quieres borrar el dibujo \"" + nombre + "\"?",
                "Confirmar borrado",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        ModeloPaint modelo = new ModeloPaint();

        boolean borrado = modelo.borrarDibujo(nombre);

        if (borrado) {
            PanelLienzo lienzo = (PanelLienzo) JPanelVisualizado;
            lienzo.limpiar();

            segundoClick = false;
            puntosIrregularX.clear();
            puntosIrregularY.clear();

            cargarDibujos();

            JOptionPane.showMessageDialog(this, "Dibujo borrado correctamente.");
        } else {
            JOptionPane.showMessageDialog(this, "No se ha podido borrar el dibujo.");
        }
    }

    private void modificarDibujo() {
        String nombre = jCmbDibujos.getSelectedItem().toString();

        if (nombre.equals("Sin dibujos guardados")) {
            JOptionPane.showMessageDialog(this, "No hay ningún dibujo seleccionado.");
            return;
        }

        PanelLienzo lienzo = (PanelLienzo) JPanelVisualizado;

        if (lienzo.getFiguras().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay figuras en el lienzo para guardar.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que quieres modificar el dibujo \"" + nombre + "\"?",
                "Confirmar modificación",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        ModeloPaint modelo = new ModeloPaint();

        boolean modificado = modelo.modificarDibujo(nombre, lienzo.getFiguras());

        if (modificado) {
            JOptionPane.showMessageDialog(this, "Dibujo modificado correctamente.");
            cargarDibujos();
        } else {
            JOptionPane.showMessageDialog(this, "No se ha podido modificar el dibujo.");
        }
    }

    private void exportarSVG() {
        PanelLienzo lienzo = (PanelLienzo) JPanelVisualizado;

        if (lienzo.getFiguras().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay figuras para exportar.");
            return;
        }

        String nombreArchivo = JOptionPane.showInputDialog(this, "Nombre del archivo SVG:");

        if (nombreArchivo == null || nombreArchivo.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debes introducir un nombre para el archivo.");
            return;
        }

        if (!nombreArchivo.toLowerCase().endsWith(".svg")) {
            nombreArchivo += ".svg";
        }

        boolean generado = GeneradorSVG.generarSVG(
                lienzo.getFiguras(),
                nombreArchivo,
                JPanelVisualizado.getWidth(),
                JPanelVisualizado.getHeight()
        );

        if (generado) {
            JOptionPane.showMessageDialog(this, "SVG generado correctamente.");
        } else {
            JOptionPane.showMessageDialog(this, "No se ha podido generar el SVG.");
        }
    }

    /**
     * Creates new form VistaPaint
     */
    public VistaPaint() {
        initComponents();

        ConexionDB modelo = new ConexionDB();
        modelo.crearDByTablas();
        cargarDibujos();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        JBtnGuardar = new javax.swing.JButton();
        jBtnExportar = new javax.swing.JButton();
        jBtnLimpiar = new javax.swing.JButton();
        JPanelVisualizado = new PanelLienzo();
        jBtnCerrar = new javax.swing.JButton();
        jCmbFigura = new javax.swing.JComboBox<>();
        jBtnColor = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jCboxColor = new javax.swing.JCheckBox();
        jLabel2 = new javax.swing.JLabel();
        jCmbLados = new javax.swing.JComboBox<>();
        jBtnColorBorde = new javax.swing.JButton();
        jCmbDibujos = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jBtnCargar = new javax.swing.JButton();
        jBtnModificar = new javax.swing.JButton();
        jBtnActualizar = new javax.swing.JButton();
        jBtnBorrar = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();
        JArchivo = new javax.swing.JMenu();
        jMIGuardado = new javax.swing.JMenuItem();
        jMIExportar = new javax.swing.JMenuItem();
        jMILimpiar = new javax.swing.JMenuItem();
        jMICerrar = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        JBtnGuardar.setText("Guardar");
        JBtnGuardar.addActionListener(this::JBtnGuardarActionPerformed);

        jBtnExportar.setText("Exportar SVG");
        jBtnExportar.addActionListener(this::jBtnExportarActionPerformed);

        jBtnLimpiar.setText("Limpiar");
        jBtnLimpiar.addActionListener(this::jBtnLimpiarActionPerformed);

        JPanelVisualizado.setBackground(new java.awt.Color(255, 255, 255));
        JPanelVisualizado.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                JPanelVisualizadoMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout JPanelVisualizadoLayout = new javax.swing.GroupLayout(JPanelVisualizado);
        JPanelVisualizado.setLayout(JPanelVisualizadoLayout);
        JPanelVisualizadoLayout.setHorizontalGroup(
            JPanelVisualizadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        JPanelVisualizadoLayout.setVerticalGroup(
            JPanelVisualizadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 613, Short.MAX_VALUE)
        );

        jBtnCerrar.setText("Cerrar");
        jBtnCerrar.addActionListener(this::jBtnCerrarActionPerformed);

        jCmbFigura.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Punto", "Recta", "Circunferencia", "Polígono regular", "Polígono irregular" }));
        jCmbFigura.addActionListener(this::jCmbFiguraActionPerformed);

        jBtnColor.setText("Escoger color de relleno");
        jBtnColor.addActionListener(this::jBtnColorActionPerformed);

        jLabel1.setText("Numero de lados:");

        jCboxColor.setText("Color de relleno");

        jLabel2.setText("Escoger Figura:");

        jCmbLados.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "3", "4", "5", "6", "7", "8", "9", "10", "11", "12" }));

        jBtnColorBorde.setText("Escoger color de borde");
        jBtnColorBorde.addActionListener(this::jBtnColorBordeActionPerformed);

        jLabel3.setText("Dibujos guardados:");

        jBtnCargar.setText("Cargar Dibujo");
        jBtnCargar.addActionListener(this::jBtnCargarActionPerformed);

        jBtnModificar.setText("Modificar Dibujo");
        jBtnModificar.addActionListener(this::jBtnModificarActionPerformed);

        jBtnActualizar.setText("Actualizar Lista ");
        jBtnActualizar.addActionListener(this::jBtnActualizarActionPerformed);

        jBtnBorrar.setText("Borrar Dibujo");
        jBtnBorrar.addActionListener(this::jBtnBorrarActionPerformed);

        JArchivo.setText("Archivo");

        jMIGuardado.setText("Guardar");
        jMIGuardado.addActionListener(this::jMIGuardadoActionPerformed);
        JArchivo.add(jMIGuardado);

        jMIExportar.setText("Exportar");
        jMIExportar.addActionListener(this::jMIExportarActionPerformed);
        JArchivo.add(jMIExportar);

        jMILimpiar.setText("Limpiar");
        jMILimpiar.addActionListener(this::jMILimpiarActionPerformed);
        JArchivo.add(jMILimpiar);

        jMICerrar.setText("Cerrar");
        jMICerrar.addActionListener(this::jMICerrarActionPerformed);
        JArchivo.add(jMICerrar);

        jMenuBar1.add(JArchivo);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(JPanelVisualizado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(JBtnGuardar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jBtnExportar)
                        .addGap(18, 18, 18)
                        .addComponent(jBtnLimpiar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jBtnCerrar))))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jCmbFigura, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jCmbLados, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(118, 118, 118)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jBtnColor)
                        .addGap(18, 18, 18)
                        .addComponent(jBtnColorBorde))
                    .addComponent(jCboxColor))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 232, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jCmbDibujos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jBtnModificar)
                    .addComponent(jBtnCargar))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jBtnBorrar)
                    .addComponent(jBtnActualizar))
                .addGap(14, 14, 14))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(jCboxColor)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jBtnColor)
                            .addComponent(jCmbFigura, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jCmbLados, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jBtnColorBorde)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jCmbDibujos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jBtnCargar)
                            .addComponent(jBtnBorrar))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jBtnModificar)
                            .addComponent(jBtnActualizar))))
                .addGap(18, 18, 18)
                .addComponent(JPanelVisualizado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(JBtnGuardar)
                    .addComponent(jBtnExportar)
                    .addComponent(jBtnLimpiar)
                    .addComponent(jBtnCerrar))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jBtnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnLimpiarActionPerformed
        // TODO add your handling code here:
        PanelLienzo lienzo = (PanelLienzo) JPanelVisualizado;
        lienzo.limpiar();
        segundoClick = false;
        puntosIrregularX.clear();
        puntosIrregularY.clear();
    }//GEN-LAST:event_jBtnLimpiarActionPerformed

    private void jBtnColorBordeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnColorBordeActionPerformed
        // TODO add your handling code here:
        Color colorSeleccionado = JColorChooser.showDialog(this, "Seleccione un color para el borde", colorBorde);
        if (colorSeleccionado != null) {
            colorBorde = colorSeleccionado;
        }
    }//GEN-LAST:event_jBtnColorBordeActionPerformed

    private void jBtnColorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnColorActionPerformed
        // TODO add your handling code here:
        Color colorSeleccionado = JColorChooser.showDialog(this, "Seleccione un color para el relleno", colorRelleno);
        if (colorSeleccionado != null) {
            colorRelleno = colorSeleccionado;
        }
    }//GEN-LAST:event_jBtnColorActionPerformed

    private void JPanelVisualizadoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_JPanelVisualizadoMouseClicked
        // TODO add your handling code here:
        PanelLienzo lienzo = (PanelLienzo) JPanelVisualizado;

        String figuraSeleccionada = jCmbFigura.getSelectedItem().toString();
        int x = evt.getX();
        int y = evt.getY();

        switch (figuraSeleccionada) {
            case "Punto":
                lienzo.agregarFigura(new Punto(x, y, colorBorde));
                break;
            case "Recta":
                if (!segundoClick) {
                    primerX = x;
                    primerY = y;
                    segundoClick = true;
                } else {
                    lienzo.agregarFigura(new Recta(primerX, primerY, x, y, colorBorde));
                    segundoClick = false;
                }
                break;
            case "Circunferencia":
                if (!segundoClick) {
                    primerX = x;
                    primerY = y;
                    segundoClick = true;
                } else {
                    int radio = (int) Math.sqrt(Math.pow(x - primerX, 2) + Math.pow(y - primerY, 2));
                    boolean relleno = jCboxColor.isSelected();
                    lienzo.agregarFigura(new Circunferencia(primerX, primerY, radio, colorBorde, colorRelleno, relleno));
                    segundoClick = false;
                }
                break;
            case "Polígono regular":
                if (!segundoClick) {
                    primerX = x;
                    primerY = y;
                    segundoClick = true;
                } else {
                    int lados = Integer.parseInt(jCmbLados.getSelectedItem().toString());
                    boolean relleno = jCboxColor.isSelected();

                    lienzo.agregarFigura(new PoligonoRegular(primerX, primerY, x, y, lados, colorBorde, colorRelleno, relleno));
                    segundoClick = false;
                }
                break;
            case "Polígono irregular":
                int ladosIrregular = Integer.parseInt(jCmbLados.getSelectedItem().toString());
                puntosIrregularX.add(x);
                puntosIrregularY.add(y);

                if (puntosIrregularX.size() == ladosIrregular) {

                    if (poligoCruzado(puntosIrregularX, puntosIrregularY)) {
                        JOptionPane.showMessageDialog(this, "El polígono irregular no puede cruzar sus lados", "Polígono no valido", JOptionPane.WARNING_MESSAGE);
                        puntosIrregularX.clear();
                        puntosIrregularY.clear();
                        break;
                    }
                    boolean relleno = jCboxColor.isSelected();

                    lienzo.agregarFigura(new PoligonoIrregular(puntosIrregularX, puntosIrregularY, colorBorde, colorRelleno, relleno));
                    puntosIrregularX.clear();
                    puntosIrregularY.clear();
                }

                break;
        }

    }//GEN-LAST:event_JPanelVisualizadoMouseClicked

    private void jCmbFiguraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCmbFiguraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jCmbFiguraActionPerformed

    private void jBtnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnCerrarActionPerformed
        // TODO add your handling code here:
        System.exit(0);
    }//GEN-LAST:event_jBtnCerrarActionPerformed

    private void jMICerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMICerrarActionPerformed
        // TODO add your handling code here:
        System.exit(0);
    }//GEN-LAST:event_jMICerrarActionPerformed

    private void jMILimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMILimpiarActionPerformed
        // TODO add your handling code here:
        PanelLienzo lienzo = (PanelLienzo) JPanelVisualizado;
        lienzo.limpiar();
        segundoClick = false;
        puntosIrregularX.clear();
        puntosIrregularY.clear();
    }//GEN-LAST:event_jMILimpiarActionPerformed

    private void JBtnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JBtnGuardarActionPerformed
        // TODO add your handling code here:
        String nombre = JOptionPane.showInputDialog(this, "Introduce el nombre del dibujo:");

        if (nombre == null || nombre.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debes introducir un nombre.");
            return;
        }

        PanelLienzo lienzo = (PanelLienzo) JPanelVisualizado;

        if (lienzo.getFiguras().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay figuras para guardar.");
            return;
        }

        ModeloPaint modelo = new ModeloPaint();
        modelo.guardarDibujo(nombre, lienzo.getFiguras());

        JOptionPane.showMessageDialog(this, "Dibujo guardado correctamente.");
    }//GEN-LAST:event_JBtnGuardarActionPerformed

    private void jMIGuardadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMIGuardadoActionPerformed
        // TODO add your handling code here
        String nombre = JOptionPane.showInputDialog(this, "Introduce el nombre del dibujo:");

        if (nombre == null || nombre.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debes introducir un nombre.");
            return;
        }

        PanelLienzo lienzo = (PanelLienzo) JPanelVisualizado;

        if (lienzo.getFiguras().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay figuras para guardar.");
            return;
        }

        ModeloPaint modelo = new ModeloPaint();
        modelo.guardarDibujo(nombre, lienzo.getFiguras());

        JOptionPane.showMessageDialog(this, "Dibujo guardado correctamente.");
    }//GEN-LAST:event_jMIGuardadoActionPerformed

    private void jBtnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnActualizarActionPerformed
        // TODO add your handling code here:
        cargarDibujos();
    }//GEN-LAST:event_jBtnActualizarActionPerformed

    private void jBtnCargarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnCargarActionPerformed
        // TODO add your handling code here:
        cargarDibujo();
    }//GEN-LAST:event_jBtnCargarActionPerformed

    private void jBtnBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnBorrarActionPerformed
        // TODO add your handling code here:
        borrarDibujo();
    }//GEN-LAST:event_jBtnBorrarActionPerformed

    private void jBtnModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnModificarActionPerformed
        // TODO add your handling code here:
        modificarDibujo();
    }//GEN-LAST:event_jBtnModificarActionPerformed

    private void jBtnExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnExportarActionPerformed
        // TODO add your handling code here:
        exportarSVG();
    }//GEN-LAST:event_jBtnExportarActionPerformed

    private void jMIExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMIExportarActionPerformed
        // TODO add your handling code here:
        exportarSVG();
    }//GEN-LAST:event_jMIExportarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new VistaPaint().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JMenu JArchivo;
    private javax.swing.JButton JBtnGuardar;
    private javax.swing.JPanel JPanelVisualizado;
    private javax.swing.JButton jBtnActualizar;
    private javax.swing.JButton jBtnBorrar;
    private javax.swing.JButton jBtnCargar;
    private javax.swing.JButton jBtnCerrar;
    private javax.swing.JButton jBtnColor;
    private javax.swing.JButton jBtnColorBorde;
    private javax.swing.JButton jBtnExportar;
    private javax.swing.JButton jBtnLimpiar;
    private javax.swing.JButton jBtnModificar;
    private javax.swing.JCheckBox jCboxColor;
    private javax.swing.JComboBox<String> jCmbDibujos;
    private javax.swing.JComboBox<String> jCmbFigura;
    private javax.swing.JComboBox<String> jCmbLados;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JMenuItem jMICerrar;
    private javax.swing.JMenuItem jMIExportar;
    private javax.swing.JMenuItem jMIGuardado;
    private javax.swing.JMenuItem jMILimpiar;
    private javax.swing.JMenuBar jMenuBar1;
    // End of variables declaration//GEN-END:variables
}
