/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.vista;

import com.mycompany.modelo.ConsolaVideojuegos;
import com.mycompany.modelo.EquipoReparacion;
import com.mycompany.modelo.Laptop;
import com.mycompany.modelo.Smartphone;
import com.mycompany.servicio.GestorTaller;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author antiblex
 */
public class FrmTechRepair extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmTechRepair.class.getName());

    /**
     * Creates new form FrmTechRepair
     */
    public FrmTechRepair() {
        initComponents();
        this.gestor = new GestorTaller();
        this.ordenesVisibles = new ArrayList<>();
        configurarComponentes();
    }
    
    private final GestorTaller gestor;
    private DefaultTableModel modeloTabla;
    private List<EquipoReparacion> ordenesVisibles;

    private void configurarComponentes(){
        cmbTipoEquipo.setModel(new DefaultComboBoxModel<>(new String[]{"Smartphone", "Laptop", "Consola de Videojuegos"}));
        cmbSistemaOperativo.setModel(new DefaultComboBoxModel<>(new String[]{"Android", "iOS"}));
        cmbFiltroEstado.setModel(new DefaultComboBoxModel<>(new String[]{"TODOS", "RECIBIDO", "EN_DIAGNOSTICO", "LISTO_ENTREGA"}));

        rbNormal.setSelected(true);

        spnHoras.setModel(new SpinnerNumberModel(1, 1, 40, 1));
        spnControles.setModel(new SpinnerNumberModel(0, 0, 4, 1));
        ((javax.swing.JSpinner.DefaultEditor) spnHoras.getEditor()).getTextField().setEditable(false);
        ((javax.swing.JSpinner.DefaultEditor) spnControles.getEditor()).getTextField().setEditable(false);

        this.modeloTabla = new DefaultTableModel(new Object[]{"Orden", "Cliente", "Tipo", "Especificación", "Urgencia", "Estado", "Presupuesto"}, 0){
            @Override
            public boolean isCellEditable(int fila, int columna){
                return false;
            }
        };
        tblOrdenes.setModel(this.modeloTabla);
        tblOrdenes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblOrdenes.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        fijarAnchoColumna(0, 70);
        fijarAnchoColumna(1, 140);
        fijarAnchoColumna(2, 150);
        fijarAnchoColumna(3, 340);
        fijarAnchoColumna(4, 90);
        fijarAnchoColumna(5, 120);
        fijarAnchoColumna(6, 110);
        tblOrdenes.getTableHeader().setReorderingAllowed(false);
        tblOrdenes.getTableHeader().setResizingAllowed(false);

        actualizarControlesPorTipo();
        refrescarTabla();
    }

    private void fijarAnchoColumna(int indice, int ancho){
        javax.swing.table.TableColumn columna = tblOrdenes.getColumnModel().getColumn(indice);
        columna.setPreferredWidth(ancho);
        columna.setWidth(ancho);
    }

    private void actualizarControlesPorTipo(){
        String tipo = (String) cmbTipoEquipo.getSelectedItem();
        boolean esSmartphone = "Smartphone".equals(tipo);
        boolean esLaptop = "Laptop".equals(tipo);
        boolean esConsola = "Consola de Videojuegos".equals(tipo);

        cmbSistemaOperativo.setEnabled(esSmartphone);
        chkCambioPantalla.setEnabled(esSmartphone);
        chkLaptopGamer.setEnabled(esLaptop);
        chkRepuestoImportado.setEnabled(esLaptop);
        spnControles.setEnabled(esConsola);

        if(!esSmartphone){
            cmbSistemaOperativo.setSelectedIndex(0);
            chkCambioPantalla.setSelected(false);
        }
        if(!esLaptop){
            chkLaptopGamer.setSelected(false);
            chkRepuestoImportado.setSelected(false);
        }
        if(!esConsola){
            spnControles.setValue(0);
        }
    }

    private String obtenerUrgencia(){
        if(rbPrioritario.isSelected()){
            return "PRIORITARIO";
        }
        if(rbGarantia.isSelected()){
            return "GARANTIA";
        }
        return "NORMAL";
    }

    private void registrarOrden(){
        try{
            String tipo = (String) cmbTipoEquipo.getSelectedItem();
            String cliente = txtCliente.getText();
            if(cliente.matches(".*\\d.*")){
                throw new IllegalArgumentException("El nombre del cliente no puede contener números.");
            }
            String falla = txtFalla.getText();
            String urgencia = obtenerUrgencia();
            int horas = (Integer) spnHoras.getValue();
            boolean respaldo = chkRespaldo.isSelected();
            boolean limpieza = chkLimpieza.isSelected();

            EquipoReparacion equipo;
            if("Smartphone".equals(tipo)){
                equipo = new Smartphone(cliente, falla, urgencia, horas, respaldo, limpieza,
                        (String) cmbSistemaOperativo.getSelectedItem(), chkCambioPantalla.isSelected());
            }
            else if("Laptop".equals(tipo)){
                equipo = new Laptop(cliente, falla, urgencia, horas, respaldo, limpieza,
                        chkLaptopGamer.isSelected(), chkRepuestoImportado.isSelected());
            }
            else{
                equipo = new ConsolaVideojuegos(cliente, falla, urgencia, horas, respaldo, limpieza,
                        (Integer) spnControles.getValue());
            }

            this.gestor.registrarOrden(equipo);
            limpiarFormulario();
            refrescarTabla();
        }
        catch(IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Datos inválidos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void avanzarEstado(){
        int fila = tblOrdenes.getSelectedRow();
        if(fila < 0){
            return;
        }
        EquipoReparacion equipo = this.ordenesVisibles.get(fila);
        String estado = equipo.getEstado();

        if("RECIBIDO".equals(estado)){
            equipo.setEstado("EN_DIAGNOSTICO");
        }
        else if("EN_DIAGNOSTICO".equals(estado)){
            equipo.setEstado("LISTO_ENTREGA");
        }
        else{
            return;
        }
        refrescarTabla();
    }

    private void refrescarTabla(){
        String filtro = (String) cmbFiltroEstado.getSelectedItem();
        this.ordenesVisibles = this.gestor.filtrarPorEstado(filtro);
        this.modeloTabla.setRowCount(0);
        for(EquipoReparacion equipo : this.ordenesVisibles){
            this.modeloTabla.addRow(new Object[]{
                equipo.getCodigoOrden(),
                equipo.getNombreCliente(),
                obtenerNombreTipo(equipo),
                equipo.getEspecificacionTecnica(),
                obtenerTextoUrgencia(equipo.getUrgencia()),
                equipo.getEstado(),
                String.format(Locale.US, "L %,.2f", equipo.calcularPresupuesto())
            });
        }
        actualizarRecaudacion();
    }

    private void actualizarRecaudacion(){
        lblRecaudacion.setText(String.format(Locale.US, "%,.2f", this.gestor.calcularRecaudacionTotal()));
    }

    private String obtenerNombreTipo(EquipoReparacion equipo){
        if(equipo instanceof Smartphone){
            return "Smartphone";
        }
        if(equipo instanceof Laptop){
            return "Laptop";
        }
        return "Consola de Videojuegos";
    }

    private String obtenerTextoUrgencia(String urgencia){
        if("PRIORITARIO".equals(urgencia)){
            return "Prioritario";
        }
        if("GARANTIA".equals(urgencia)){
            return "Garantía";
        }
        return "Normal";
    }

    private void limpiarFormulario(){
        txtCliente.setText("");
        txtFalla.setText("");
        rbNormal.setSelected(true);
        spnHoras.setValue(1);
        chkRespaldo.setSelected(false);
        chkLimpieza.setSelected(false);
        cmbTipoEquipo.setSelectedIndex(0);
        actualizarControlesPorTipo();
        txtCliente.requestFocus();
    }

    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bgUrgencia = new javax.swing.ButtonGroup();
        txtCliente = new java.awt.TextField();
        cmbTipoEquipo = new javax.swing.JComboBox<>();
        txtFalla = new java.awt.TextField();
        rbNormal = new javax.swing.JRadioButton();
        rbPrioritario = new javax.swing.JRadioButton();
        rbGarantia = new javax.swing.JRadioButton();
        chkRespaldo = new javax.swing.JCheckBox();
        chkLimpieza = new javax.swing.JCheckBox();
        chkCambioPantalla = new javax.swing.JCheckBox();
        chkLaptopGamer = new javax.swing.JCheckBox();
        chkRepuestoImportado = new javax.swing.JCheckBox();
        spnHoras = new javax.swing.JSpinner();
        spnControles = new javax.swing.JSpinner();
        cmbSistemaOperativo = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblOrdenes = new javax.swing.JTable();
        btnRegistrar = new javax.swing.JButton();
        btnAvanzar = new javax.swing.JButton();
        cmbFiltroEstado = new javax.swing.JComboBox<>();
        lblRecaudacion = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        txtCliente.addActionListener(this::txtClienteActionPerformed);
        txtCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtClienteKeyTyped(evt);
            }
        });

        cmbTipoEquipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbTipoEquipo.setMinimumSize(new java.awt.Dimension(76, 27));
        cmbTipoEquipo.setPreferredSize(new java.awt.Dimension(76, 27));
        cmbTipoEquipo.addActionListener(this::cmbTipoEquipoActionPerformed);

        txtFalla.addActionListener(this::txtFallaActionPerformed);

        bgUrgencia.add(rbNormal);
        rbNormal.setSelected(true);
        rbNormal.setText("Normal");
        rbNormal.addActionListener(this::rbNormalActionPerformed);

        bgUrgencia.add(rbPrioritario);
        rbPrioritario.setText("Prioritario");
        rbPrioritario.setPreferredSize(new java.awt.Dimension(84, 27));
        rbPrioritario.addActionListener(this::rbPrioritarioActionPerformed);

        bgUrgencia.add(rbGarantia);
        rbGarantia.setText("Garantia");
        rbGarantia.setPreferredSize(new java.awt.Dimension(78, 27));
        rbGarantia.addActionListener(this::rbGarantiaActionPerformed);

        chkRespaldo.setText("Respaldo de Datos");

        chkLimpieza.setText("Limpieza Interna");
        chkLimpieza.addActionListener(this::chkLimpiezaActionPerformed);

        chkCambioPantalla.setText("Cambio de pantalla");
        chkCambioPantalla.addActionListener(this::chkCambioPantallaActionPerformed);

        chkLaptopGamer.setText("Es Laptop Gamer");
        chkLaptopGamer.addActionListener(this::chkLaptopGamerActionPerformed);

        chkRepuestoImportado.setText("Repuesto importado");

        spnControles.setPreferredSize(new java.awt.Dimension(64, 27));

        cmbSistemaOperativo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbSistemaOperativo.setPreferredSize(new java.awt.Dimension(76, 27));
        cmbSistemaOperativo.addActionListener(this::cmbSistemaOperativoActionPerformed);

        tblOrdenes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblOrdenes);

        btnRegistrar.setText("Registrar Orden");
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);

        btnAvanzar.setText("Avanzar Estado");
        btnAvanzar.addActionListener(this::btnAvanzarActionPerformed);

        cmbFiltroEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbFiltroEstado.addActionListener(this::cmbFiltroEstadoActionPerformed);

        lblRecaudacion.setText("jLabel1");

        jLabel1.setText("Horas de Trabajo");

        jLabel2.setText("Controles:");
        jLabel2.setPreferredSize(new java.awt.Dimension(61, 27));

        jLabel3.setText("Nombre del Cliente:");

        jLabel4.setText("Falla reportada:");

        jLabel5.setText("Tipo de equipo:");
        jLabel5.setPreferredSize(new java.awt.Dimension(97, 27));

        jLabel6.setText("Sistema operativo:");

        jLabel7.setText("Urgencia y Servicios");
        jLabel7.setPreferredSize(new java.awt.Dimension(57, 27));

        jLabel8.setText("Recaudacion Proyectada Total:");
        jLabel8.setPreferredSize(new java.awt.Dimension(45, 27));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(spnControles, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCliente, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE)
                    .addComponent(txtFalla, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbSistemaOperativo, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTipoEquipo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(rbPrioritario, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(rbNormal, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(rbGarantia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(49, 49, 49)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(chkRepuestoImportado)
                            .addComponent(chkLaptopGamer)
                            .addComponent(chkCambioPantalla)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(chkRespaldo)
                                    .addComponent(chkLimpieza))
                                .addGap(58, 58, 58)
                                .addComponent(jLabel1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(spnHoras, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addGap(95, 95, 95))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(76, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(btnRegistrar)
                        .addGap(428, 428, 428))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnAvanzar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(cmbFiltroEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 851, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblRecaudacion, javax.swing.GroupLayout.PREFERRED_SIZE, 241, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(69, 69, 69))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(rbNormal, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbPrioritario, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbGarantia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(chkRespaldo)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(chkLimpieza))
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel1)
                                        .addComponent(spnHoras, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 10, Short.MAX_VALUE)
                                .addComponent(chkCambioPantalla)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(chkLaptopGamer)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(chkRepuestoImportado)
                                .addGap(18, 18, 18))))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtCliente, javax.swing.GroupLayout.DEFAULT_SIZE, 27, Short.MAX_VALUE)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtFalla, javax.swing.GroupLayout.DEFAULT_SIZE, 27, Short.MAX_VALUE)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(72, 72, 72))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(70, 70, 70)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(cmbTipoEquipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(cmbSistemaOperativo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(spnControles, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(18, 18, 18)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(43, 43, 43)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbFiltroEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAvanzar))
                .addGap(7, 7, 7)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 374, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRecaudacion, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtClienteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtClienteActionPerformed

    private void rbNormalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbNormalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbNormalActionPerformed

    private void rbGarantiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbGarantiaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbGarantiaActionPerformed

    private void rbPrioritarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbPrioritarioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbPrioritarioActionPerformed

    private void txtFallaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFallaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFallaActionPerformed

    private void cmbTipoEquipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoEquipoActionPerformed
        // TODO add your handling code here:
        actualizarControlesPorTipo();
    }//GEN-LAST:event_cmbTipoEquipoActionPerformed

    private void cmbSistemaOperativoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSistemaOperativoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbSistemaOperativoActionPerformed

    private void chkLimpiezaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkLimpiezaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkLimpiezaActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        // TODO add your handling code here:
        registrarOrden();
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnAvanzarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvanzarActionPerformed
        // TODO add your handling code here:
        avanzarEstado();
    }//GEN-LAST:event_btnAvanzarActionPerformed

    private void cmbFiltroEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltroEstadoActionPerformed
        // TODO add your handling code here:
        refrescarTabla();
    }//GEN-LAST:event_cmbFiltroEstadoActionPerformed

    private void chkCambioPantallaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkCambioPantallaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkCambioPantallaActionPerformed

    private void chkLaptopGamerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkLaptopGamerActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkLaptopGamerActionPerformed

    private void txtClienteKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtClienteKeyTyped
        // TODO add your handling code here:
        if(Character.isDigit(evt.getKeyChar())){
            evt.consume();
        }
    }//GEN-LAST:event_txtClienteKeyTyped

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
        java.awt.EventQueue.invokeLater(() -> new FrmTechRepair().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup bgUrgencia;
    private javax.swing.JButton btnAvanzar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JCheckBox chkCambioPantalla;
    private javax.swing.JCheckBox chkLaptopGamer;
    private javax.swing.JCheckBox chkLimpieza;
    private javax.swing.JCheckBox chkRepuestoImportado;
    private javax.swing.JCheckBox chkRespaldo;
    private javax.swing.JComboBox<String> cmbFiltroEstado;
    private javax.swing.JComboBox<String> cmbSistemaOperativo;
    private javax.swing.JComboBox<String> cmbTipoEquipo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblRecaudacion;
    private javax.swing.JRadioButton rbGarantia;
    private javax.swing.JRadioButton rbNormal;
    private javax.swing.JRadioButton rbPrioritario;
    private javax.swing.JSpinner spnControles;
    private javax.swing.JSpinner spnHoras;
    private javax.swing.JTable tblOrdenes;
    private java.awt.TextField txtCliente;
    private java.awt.TextField txtFalla;
    // End of variables declaration//GEN-END:variables
}
