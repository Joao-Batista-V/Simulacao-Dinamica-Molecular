import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;

public class Main {
    public static void main(String[] args) {
        // Aplica o visual nativo do Sistema Operacional para maior sofisticação
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception e) { e.printStackTrace(); }

        JFrame frame = new JFrame("Laboratório de Física Granular v2.0 - Análise Científica");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // 1. Instanciar os Componentes de Visualização
        GraphPanel graphPanel = new GraphPanel();
        SimulationPanel simulationPanel = new SimulationPanel(graphPanel);

        // 2. Divisor Vertical (Simulação no topo, Gráficos na base)
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, simulationPanel, graphPanel);
        splitPane.setDividerLocation(520);
        splitPane.setDividerSize(5);
        frame.add(splitPane, BorderLayout.CENTER);

        // 3. Painel Lateral de Parâmetros
        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setPreferredSize(new Dimension(250, 800));
        sidePanel.setBackground(new Color(240, 240, 245));
        sidePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- SEÇÃO: COMANDOS ---
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Comandos"));
        buttonPanel.setOpaque(false);

        JButton btnClear = new JButton("Limpar Recipiente");
        JButton btnFreeze = new JButton("Congelar Sistema");
        JButton btnGravityInv = new JButton("Inverter Gravidade");
        JButton btnExport = new JButton("Exportar para CSV");

        // Estilização do botão de exportação
        btnExport.setBackground(new Color(40, 167, 69));
        btnExport.setForeground(Color.WHITE);
        btnExport.setFocusPainted(false);

        // Listeners
        btnClear.addActionListener(e -> simulationPanel.particles.clear());
        btnFreeze.addActionListener(e -> {
            for (Particle p : simulationPanel.particles) {
                p.vx = 0; p.vy = 0; p.ax = 0; p.ay = 0;
            }
        });
        btnGravityInv.addActionListener(e -> simulationPanel.engine.gravity *= -1);
        btnExport.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
                String path = fc.getSelectedFile().getAbsolutePath();
                if (!path.endsWith(".csv")) path += ".csv";
                graphPanel.exportToCSV(path);
            }
        });

        buttonPanel.add(btnClear);
        buttonPanel.add(btnFreeze);
        buttonPanel.add(btnGravityInv);
        buttonPanel.add(btnExport);
        sidePanel.add(buttonPanel);
        sidePanel.add(Box.createVerticalStrut(15));

        // --- SEÇÃO: PARÂMETROS COM SLIDERS ---

        // Gravidade
        sidePanel.add(createSliderPanel("Gravidade", 0, 20, 10, "m/s²", val -> {
            simulationPanel.engine.gravity = val;
        }));

        // Atrito (μ) - Note o divisor 10.0 para converter de int para double
        sidePanel.add(createSliderPanel("Atrito (μ)", 0, 10, 6, "", val -> {
            simulationPanel.engine.mu = val / 10.0;
        }));

        // Dissipação (Γ)
        sidePanel.add(createSliderPanel("Dissipação (Γ)", 0, 400, 150, "kg/s", val -> {
            Particle.GAMMA = val;
        }));

        frame.add(sidePanel, BorderLayout.EAST);

        // 4. Exibição Final
        frame.setSize(1200, 850);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /**
     * Método auxiliar para criar painéis de controle sofisticados com feedback numérico.
     */
    private static JPanel createSliderPanel(String title, int min, int max, int val, String unit, java.util.function.Consumer<Double> onUpdate) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(245, 245, 250));

        // Criação de borda com título dinâmico
        String initialValue = (title.contains("Atrito")) ? String.valueOf(val/10.0) : String.valueOf(val);
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 210)),
                title + ": " + initialValue + " " + unit
        );
        p.setBorder(border);

        JSlider slider = new JSlider(min, max, val);
        slider.setOpaque(false);
        slider.addChangeListener(e -> {
            double current = slider.getValue();
            double displayVal = (title.contains("Atrito")) ? current / 10.0 : current;

            border.setTitle(title + ": " + displayVal + " " + unit);
            p.repaint();
            onUpdate.accept(current);
        });

        p.add(slider, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(250, 75));
        return p;
    }
}