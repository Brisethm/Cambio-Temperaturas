import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.time.ZoneId;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

import datechooser.beans.DateChooserCombo;
import entidades.CambioTemperaturas;
import servicios.CambioTemperaturasServicio;

public class FrmCambiosTemperaturas extends JFrame {

    private JComboBox cmbCiudad;
    private DateChooserCombo dccDesde, dccHasta;
    private JPanel pnlGrafica;
    private JPanel pnlEstadisticas;
    private JTabbedPane tpPestanas;

    private List<CambioTemperaturas> datosTemperaturas;
    private List<String> ciudades;

    public FrmCambiosTemperaturas() {
        setTitle("Temperaturas por Ciudad");
        setSize(750, 450);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JToolBar tb = new JToolBar();

        JButton btnGraficar = new JButton();
        btnGraficar.setIcon(new ImageIcon(getClass().getResource("/iconos/Grafica.png")));
        btnGraficar.setToolTipText("Mostrar Gráfica");
        btnGraficar.addActionListener(evt -> btnGraficarClick());
        tb.add(btnGraficar);

        JButton btnEstadisticas = new JButton();
        btnEstadisticas.setIcon(new ImageIcon(getClass().getResource("/iconos/Datos.png")));
        btnEstadisticas.setToolTipText("Ciudad más caliente/fría");
        btnEstadisticas.addActionListener(evt -> btnEstadisticasClick());
        tb.add(btnEstadisticas);

        JPanel pnlPrincipal = new JPanel();
        pnlPrincipal.setLayout(new BoxLayout(pnlPrincipal, BoxLayout.Y_AXIS));

        JPanel pnlSeleccion = new JPanel();
        pnlSeleccion.setPreferredSize(new Dimension(pnlSeleccion.getWidth(), 50));
        pnlSeleccion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        pnlSeleccion.setLayout(null);

        JLabel lblCiudad = new JLabel("Ciudad:");
        lblCiudad.setBounds(10, 10, 100, 25);
        pnlSeleccion.add(lblCiudad);

        cmbCiudad = new JComboBox();
        cmbCiudad.setBounds(110, 10, 140, 25);
        pnlSeleccion.add(cmbCiudad);

        dccDesde = new DateChooserCombo();
        dccDesde.setBounds(270, 10, 120, 25);
        pnlSeleccion.add(dccDesde);

        dccHasta = new DateChooserCombo();
        dccHasta.setBounds(400, 10, 120, 25);
        pnlSeleccion.add(dccHasta);

        pnlGrafica = new JPanel();
        JScrollPane spGrafica = new JScrollPane(pnlGrafica);

        pnlEstadisticas = new JPanel();

        tpPestanas = new JTabbedPane();
        tpPestanas.addTab("Gráfica", spGrafica);
        tpPestanas.addTab("Estadísticas", pnlEstadisticas);

        pnlPrincipal.add(pnlSeleccion);
        pnlPrincipal.add(tpPestanas);

        getContentPane().add(tb, BorderLayout.NORTH);
        getContentPane().add(pnlPrincipal, BorderLayout.CENTER);

        cargarDatos();
    }

    private void cargarDatos() {
        String ruta = System.getProperty("user.dir") + "/src/datos/Temperaturas.csv";
        datosTemperaturas = CambioTemperaturasServicio.getDatos(ruta);
        ciudades = CambioTemperaturasServicio.getCiudades(datosTemperaturas);

        cmbCiudad.setModel(new DefaultComboBoxModel(ciudades.toArray()));
    }

    private void btnGraficarClick() {
        if (cmbCiudad.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(null, "Seleccione una ciudad.");
            return;
        }

        String ciudad = (String) cmbCiudad.getSelectedItem();
        var desde = dccDesde.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        var hasta = dccHasta.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        if (desde.isAfter(hasta)) {
            JOptionPane.showMessageDialog(null, "Rango de fechas no válido.");
            return;
        }

        var datos = CambioTemperaturasServicio.filtrar(datosTemperaturas, ciudad, desde, hasta);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        datos.forEach(item -> dataset.addValue(item.getTemperatura(), ciudad, item.getFecha()));

        JFreeChart chart = ChartFactory.createBarChart(
                "Temperatura de " + ciudad,
                "Fecha",
                "°C",
                dataset
        );

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(600, 400));

        pnlGrafica.removeAll();
        pnlGrafica.setLayout(new BorderLayout());
        pnlGrafica.add(chartPanel, BorderLayout.CENTER);
        pnlGrafica.revalidate();

        tpPestanas.setSelectedIndex(0);
    }

    private void btnEstadisticasClick() {

        if (cmbCiudad.getSelectedIndex() < 0) {
            return;
        }

        String ciudad = (String) cmbCiudad.getSelectedItem();
        var desde = dccDesde.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        var hasta = dccHasta.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        var stats = CambioTemperaturasServicio.getEstadisticas(datosTemperaturas, ciudad, desde, hasta);

        pnlEstadisticas.removeAll();
        pnlEstadisticas.setLayout(new GridBagLayout());

        int fila = 0;

        for (var e : stats.entrySet()) {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new java.awt.Insets(5, 10, 5, 10);
            gbc.anchor = GridBagConstraints.WEST;

            gbc.gridx = 0;
            gbc.gridy = fila;
            pnlEstadisticas.add(new JLabel(e.getKey()), gbc);

            gbc.gridx = 1;
            pnlEstadisticas.add(new JLabel(String.format("%.2f", e.getValue())), gbc);

            fila++;
        }

        var temperaturasUltimoDia = CambioTemperaturasServicio.temperaturasPorFecha(datosTemperaturas, hasta);

        if (!temperaturasUltimoDia.isEmpty()) {

            String masCaliente = CambioTemperaturasServicio.ciudadMasCaliente(temperaturasUltimoDia);
            String masFria = CambioTemperaturasServicio.ciudadMasFria(temperaturasUltimoDia);

            fila++;

            GridBagConstraints gbc2 = new GridBagConstraints();
            gbc2.insets = new java.awt.Insets(10, 10, 5, 10);
            gbc2.anchor = GridBagConstraints.WEST;

            gbc2.gridx = 0;
            gbc2.gridy = fila;
            pnlEstadisticas.add(new JLabel("Más caliente (última fecha):"), gbc2);

            gbc2.gridx = 1;
            pnlEstadisticas.add(new JLabel(masCaliente), gbc2);

            fila++;

            gbc2.gridx = 0;
            gbc2.gridy = fila;
            pnlEstadisticas.add(new JLabel("Más fría (última fecha):"), gbc2);

            gbc2.gridx = 1;
            pnlEstadisticas.add(new JLabel(masFria), gbc2);
        }

        pnlEstadisticas.revalidate();
        pnlEstadisticas.repaint();
        tpPestanas.setSelectedIndex(1);
    }

}
