import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.io.File;
import java.io.PrintWriter;
import java.util.LinkedList;

public class GraphPanel extends JPanel {
    private LinkedList<Double> energyHistory = new LinkedList<>();
    private LinkedList<Double> velocityHistory = new LinkedList<>();
    private final int MAX_POINTS = 200;

    public GraphPanel() {
        setPreferredSize(new Dimension(800, 180));
        setBackground(new Color(20, 20, 25)); // Fundo azul marinho muito escuro
    }

    public void updateData(double energy, double velocity) {
        energyHistory.addLast(energy);
        velocityHistory.addLast(velocity);
        if (energyHistory.size() > MAX_POINTS) {
            energyHistory.removeFirst();
            velocityHistory.removeFirst();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // 1. Desenhar Fundo com Gradiente Sutil
        GradientPaint bgGradient = new GradientPaint(0, 0, new Color(25, 25, 35), 0, h, new Color(10, 10, 15));
        g2.setPaint(bgGradient);
        g2.fillRect(0, 0, w, h);

        // 2. Desenhar Linhas de Grade (Grid)
        g2.setColor(new Color(255, 255, 255, 20));
        for (int i = 0; i < h; i += h / 4) g2.drawLine(0, i, w, i);
        for (int i = 0; i < w; i += w / 10) g2.drawLine(i, 0, i, h);

        // 3. Renderizar Histórico de Dados
        drawDataLine(g2, energyHistory, new Color(50, 255, 100), "Energia Total (J)", 25);
        drawDataLine(g2, velocityHistory, new Color(50, 200, 255), "Velocidade Média (m/s)", 50);
    }

    private void drawDataLine(Graphics2D g2, LinkedList<Double> history, Color color, String label, int labelY) {
        if (history.size() < 2) return;

        double max = history.stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        if (max <= 0) max = 1.0;
        double lastVal = history.getLast();

        // Configuração da linha do gráfico
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D polyline = new Path2D.Double();

        double xStep = (double) getWidth() / (MAX_POINTS - 1);

        for (int i = 0; i < history.size(); i++) {
            double x = i * xStep;
            double y = getHeight() - (history.get(i) / max * (getHeight() - 60)) - 20;
            if (i == 0) polyline.moveTo(x, y);
            else polyline.lineTo(x, y);
        }

        // Desenhar a linha principal
        g2.setColor(color);
        g2.draw(polyline);

        // Desenhar Sombra/Brilho abaixo da linha (Opcional para sofisticação)
        g2.setPaint(new GradientPaint(0, 0, new Color(color.getRed(), color.getGreen(), color.getBlue(), 40), 0, getHeight(), new Color(0,0,0,0)));
        // (Para simplificar, apenas desenhamos o texto agora)

        // 4. Exibir Valores (Labels)
        g2.setFont(new Font("Monospaced", Font.BOLD, 12));
        g2.setColor(color);
        String info = String.format("%s | Atual: %.2f | Max: %.2f", label, lastVal, max);
        g2.drawString(info, 15, labelY);
    }

    public void exportToCSV(String fileName) {
        try (PrintWriter writer = new PrintWriter(new File(fileName))) {
            writer.println("Passo,EnergiaTotal,VelocidadeMedia");
            for (int i = 0; i < energyHistory.size(); i++) {
                writer.printf("%d,%.4f,%.4f%n", i, energyHistory.get(i), velocityHistory.get(i));
            }
            JOptionPane.showMessageDialog(this, "Dados exportados com sucesso!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro na exportação: " + e.getMessage());
        }
    }
}