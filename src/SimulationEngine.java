import java.util.concurrent.CopyOnWriteArrayList;

public class SimulationEngine {
    // Ajustes para comportamento de areia
    double dt = 0.0005; // Passo de tempo menor para suportar alto GAMMA e atrito
    double gravity = 9.81;
    double mu = 0.6;    // Coeficiente de atrito (areia/rocha)

    // Constantes de contato (podem estar aqui ou na classe Particle)
    static final double KN = 5000.0;   // Rigidez (mola)
    static final double GAMMA = 150.0; // Amortecimento alto (dissipa energia)

    public void step(CopyOnWriteArrayList<Particle> particles) {
        // 1. Resetar aceleração e aplicar gravidade
        for (Particle p : particles) {
            p.ax = 0;
            p.ay = gravity * 100;
        }

        // 2. Resolver Colisões (Partículas e Paredes)
        for (int i = 0; i < particles.size(); i++) {
            Particle a = particles.get(i);
            for (int j = i + 1; j < particles.size(); j++) {
                resolveCollision(a, particles.get(j));
            }
            resolveWallCollision(a);
        }

        // 3. Atualizar física e APLICAR O ARRASTO (Onde você deve mudar)
        for (Particle p : particles) {
            p.updateVelocity(dt);
            p.updatePosition(dt);

            // --- ADICIONE AS LINHAS ABAIXO AQUI ---
            p.vx *= 1.0; // Arrastar/Resistência do ar (ajuste entre 0.95 e 0.99)
            p.vy *= 1.0;

            // Opcional: Trava de segurança para parar de vez (Atrito Estático)
            if (Math.sqrt(p.vx * p.vx + p.vy * p.vy) < 0.2) {
                p.vx = 0;
                p.vy = 0;
            }
            // --------------------------------------
        }
    }

    private void resolveCollision(Particle a, Particle b) {
        double dx = b.x - a.x;
        double dy = b.y - a.y;
        double dist = Math.sqrt(dx * dx + dy * dy);
        double overlap = (a.radius + b.radius) - dist;

        if (overlap > 0 && dist > 0) {
            // --- FORÇA NORMAL (Repulsão e Amortecimento) ---
            double nx = dx / dist;
            double ny = dy / dist;
            double v_rel_n = (b.vx - a.vx) * nx + (b.vy - a.vy) * ny;

            double forceN = (KN * overlap) - (GAMMA * v_rel_n);
            if (forceN < 0) forceN = 0; // Grãos não se puxam

            // --- FORÇA TANGENCIAL (Atrito de Coulomb) ---
            // Vetor tangencial é perpendicular à normal (-ny, nx)
            double tx = -ny;
            double ty = nx;
            double v_rel_t = (b.vx - a.vx) * tx + (b.vy - a.vy) * ty;

            // Modelo de atrito viscoso limitado pelo regime de Coulomb
            double kt = 20.0; // Rigidez tangencial
            double forceT = v_rel_t * kt;

            // Limite de Coulomb: |Ft| <= mu * Fn
            double maxFriction = mu * forceN;
            if (Math.abs(forceT) > maxFriction) {
                forceT = Math.signum(forceT) * maxFriction;
            }

            // --- APLICAÇÃO DAS FORÇAS (F = F_normal + F_tangencial) ---
            double totalFx = (forceN * nx) + (forceT * tx);
            double totalFy = (forceN * ny) + (forceT * ty);

            a.ax -= totalFx / a.mass;
            a.ay -= totalFy / a.mass;
            b.ax += totalFx / b.mass;
            b.ay += totalFy / b.mass;
        }
    }

    private void resolveWallCollision(Particle p) {
        double elasticidade = 0.1; // Areia quase não pula no chão
        double atritoChao = 0.4;

        // Chão (Y = 500)
        if (p.y + p.radius > 500) {
            p.y = 500 - p.radius;
            p.vy = -p.vy * elasticidade;
            p.vx *= atritoChao; // Atrito lateral com o fundo
        }

        // Parede Esquerda (X = 0)
        if (p.x - p.radius < 0) {
            p.x = p.radius;
            p.vx = -p.vx * elasticidade;
        }

        // Parede Direita (X = 800)
        if (p.x + p.radius > 800) {
            p.x = 800 - p.radius;
            p.vx = -p.vx * elasticidade;
        }
    }
}