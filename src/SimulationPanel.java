import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class SimulationPanel extends JPanel {
    // Lista de partículas e motor de física acessíveis para o Main.java
    public CopyOnWriteArrayList<Particle> particles = new CopyOnWriteArrayList<>();
    public SimulationEngine engine = new SimulationEngine();

    // Referência ao painel de gráficos para enviar dados
    private GraphPanel graphPanel;

    public SimulationPanel(GraphPanel gp) {
        this.graphPanel = gp;
        setBackground(Color.BLACK);

        // --- INTERATIVIDADE: MOUSE ---
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                adicionarParticula(e.getX(), e.getY());
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                adicionarParticula(e.getX(), e.getY());
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);

        // --- LOOP PRINCIPAL (60 FPS) ---
        Timer timer = new Timer(16, e -> {
            // Executa múltiplos passos de física para maior precisão numérica
            for(int i = 0; i < 15; i++) {
                engine.step(particles);
            }

            // --- CÁLCULO DE MÉTRICAS CIENTÍFICAS ---
            double totalEnergia = 0;
            double somaVelocidades = 0;

            for(Particle p : particles) {
                double vSq = p.vx * p.vx + p.vy * p.vy;
                totalEnergia += 0.5 * p.mass * vSq;
                somaVelocidades += Math.sqrt(vSq);
            }

            double velMedia = particles.isEmpty() ? 0 : somaVelocidades / particles.size();

            // Envia os dados para o gráfico
            if (graphPanel != null) {
                graphPanel.updateData(totalEnergia, velMedia);
            }

            repaint(); // Redesenha a tela
        });
        timer.start();
    }

    private void adicionarParticula(int x, int y) {
        // Limite de segurança para não travar o computador
        if (particles.size() < 800) {
            // Areia real tem grãos de tamanhos variados
            double raio = 4.0 + Math.random() * 5.0;
            particles.add(new Particle(x, y, raio, 1.0));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Ativa o Anti-aliasing para círculos mais suaves
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (Particle p : particles) {
            // --- LÓGICA DE COR TÉRMICA ---
            double velocidade = Math.sqrt(p.vx * p.vx + p.vy * p.vy);

            // Mapeia velocidade para cores (Vermelho = Quente, Azul = Frio)
            int red = (int)Math.min(255, velocidade * 3.0);
            int blue = Math.max(0, 255 - red);

            g2.setColor(new Color(red, 50, blue));

            int d = (int)(p.radius * 2);
            g2.fillOval((int)(p.x - p.radius), (int)(p.y - p.radius), d, d);

            // Desenha um contorno sutil
            g2.setColor(new Color(red, 50, blue, 150).brighter());
            g2.drawOval((int)(p.x - p.radius), (int)(p.y - p.radius), d, d);
        }

        // --- HUD: INFORMAÇÕES NA TELA ---
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        g2.drawString("Grãos na simulação: " + particles.size(), 15, 25);
        g2.drawString("μ (Atrito): " + String.format("%.2f", engine.mu), 15, 45);
        g2.drawString("g (Gravidade): " + String.format("%.1f", engine.gravity), 15, 65);
    }
}