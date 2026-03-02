import java.awt.*;
import java.awt.geom.Point2D;

public class Particle {
    // Propriedades físicas básicas
    public double x, y, vx, vy, ax, ay;
    public double radius, mass;

    // Parâmetros globais de interação (acessíveis pelos Sliders)
    public static double KN = 5000.0;   // Rigidez da mola de contato
    public static double GAMMA = 150.0; // Coeficiente de dissipação (amortecimento)

    public Particle(double x, double y, double radius, double mass) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.mass = mass;
        this.vx = 0;
        this.vy = 0;
    }

    /**
     * Atualiza a posição baseada na velocidade atual e passo de tempo dt.
     */
    public void updatePosition(double dt) {
        x += vx * dt;
        y += vy * dt;
    }

    /**
     * Atualiza a velocidade baseada na aceleração acumulada e passo de tempo dt.
     */
    public void updateVelocity(double dt) {
        vx += ax * dt;
        vy += ay * dt;
    }

    /**
     * Renderiza a partícula com um visual sofisticado (Gradiente Radial).
     * A cor muda de Azul (frio/lento) para Vermelho (quente/rápido).
     */
    public void draw(Graphics2D g2) {
        // Cálculo da magnitude da velocidade para definir a cor
        double speed = Math.sqrt(vx * vx + vy * vy);

        // Mapeamento de cor: fator 3.0 ajusta a sensibilidade do brilho
        int red = (int) Math.min(255, speed * 3.0);
        int blue = Math.max(0, 255 - red);
        int green = 50; // Tom constante para manter a saturação

        Color baseColor = new Color(red, green, blue);

        // Criando um efeito de iluminação (ponto de luz no canto superior esquerdo)
        float[] fractions = {0.0f, 1.0f};
        Color[] colors = {baseColor.brighter().brighter(), baseColor.darker()};

        // O centro do gradiente é levemente deslocado para dar efeito de volume 3D
        RadialGradientPaint gradient = new RadialGradientPaint(
                new Point2D.Double(x - radius * 0.3, y - radius * 0.3),
                (float) (radius * 2.5),
                fractions,
                colors
        );

        g2.setPaint(gradient);
        g2.fillOval((int)(x - radius), (int)(y - radius), (int)radius * 2, (int)radius * 2);

        // Adiciona um contorno sutil para destacar os grãos em pilhas densas
        g2.setColor(new Color(255, 255, 255, 60)); // Branco translúcido
        g2.setStroke(new BasicStroke(0.5f));
        g2.drawOval((int)(x - radius), (int)(y - radius), (int)radius * 2, (int)radius * 2);
    }
}