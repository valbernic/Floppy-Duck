package vista;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.JPanel;
import javax.swing.Timer;

import modelo.Duck;
import modelo.GameModel;
import modelo.GameState;
import modelo.Pipe;
import patrones.observer.GameObserver;

/** GamePanel — dibuja el juego (la V de MVC) y es la PRIMERA vista del patrón Observer */
public class GamePanel extends JPanel implements GameObserver {
    private static final Color SKY_TOP    = new Color(150, 190, 205);
    private static final Color SKY_BOTTOM = new Color(218, 234, 228);
    private static final Color HILL_FAR   = new Color(172, 202, 178);
    private static final Color HILL_NEAR  = new Color(142, 178, 144);
    private static final Color PIPE       = new Color(126, 166, 122);
    private static final Color PIPE_LIGHT = new Color(160, 196, 150);
    private static final Color PIPE_DARK  = new Color(88, 128, 92);
    private static final Color GROUND     = new Color(214, 204, 160);
    private static final Color GROUND_DK  = new Color(198, 188, 144);
    private static final Color GRASS      = new Color(143, 178, 122);
    private static final Color DUCK_BODY  = new Color(232, 207, 124);
    private static final Color DUCK_WING  = new Color(214, 184, 98);
    private static final Color DUCK_BEAK  = new Color(217, 162, 122);
    private static final Color RED_BODY   = new Color(214, 128, 122);   // pato del jugador 2
    private static final Color RED_WING   = new Color(186, 100, 96);
    private static final Color DEAD_BODY  = new Color(176, 172, 164);   // pato que ya chocó
    private static final Color DEAD_WING  = new Color(150, 146, 140);
    private static final Color TEXT       = new Color(250, 248, 240);

    private final GameModel model;
    private final Timer animTimer;
    private final Random rnd = new Random();

    private long lastNanos = System.nanoTime();
    private double time;
    private double groundOffset;
    private double hillOffset;
    private double wingPhase;
    private double shakeLeft;
    private double popLeft;                      // segundos que le quedan al "latido" del puntaje
    private double overTime;
    private GameState prevState;
    private int prevScore;
    private final double[] prevVy = new double[2];
    private final List<Puff> puffs = new ArrayList<Puff>();

    private static final int CLOUD_PERIOD = 520;

    private final double[][] clouds = {
        { 40, 90, 1.0, 9 }, { 230, 150, 0.7, 6 }, { 340, 60, 0.85, 12 }, { 130, 215, 0.6, 5 }
    };

    /** Nubecita de polvo que sale al saltar y se desvanece */
    private static class Puff {
        double x, y, vx, vy, life, maxLife, size;
    }

    public GamePanel(GameModel model) {
        this.model = model;
        setPreferredSize(new Dimension(GameModel.WIDTH, GameModel.HEIGHT));
        setFocusable(true);
        model.addObserver(this);

        prevState = model.getState();
        prevScore = model.getScore();

        animTimer = new Timer(16, e -> stepAnimation());
        animTimer.start();
    }

    @Override
    public void onModelChanged(GameModel m) {
        repaint();
    }

    private void stepAnimation() {
        long now = System.nanoTime();
        double dt = Math.min((now - lastNanos) / 1_000_000_000.0, 0.05);
        lastNanos = now;
        time += dt;

        GameState st = model.getState();
        List<Duck> ducks = model.getDucks();

        double worldSpeed = st == GameState.PLAYING
                ? model.getStrategy().speed(model.getScore())
                : (st == GameState.READY ? 40 : 0);
        groundOffset = (groundOffset + worldSpeed * dt) % 24;
        hillOffset += worldSpeed * 0.12 * dt;

        if (st != GameState.GAME_OVER) {
            for (double[] c : clouds) {
                c[0] -= c[3] * dt;
                if (c[0] < -120) {
                    c[0] += CLOUD_PERIOD;
                }
            }
        }

        wingPhase += dt * (st == GameState.PLAYING ? 16 : (st == GameState.READY ? 7 : 0));

        if (st == GameState.GAME_OVER && prevState != GameState.GAME_OVER) {
            shakeLeft = 0.35;
            overTime = 0;
        }
        if (st == GameState.GAME_OVER) {
            overTime += dt;
        }
        if (model.getScore() > prevScore) {
            popLeft = 0.25;        // el puntaje "late"
        }
        for (int i = 0; i < ducks.size() && i < prevVy.length; i++) {
            Duck d = ducks.get(i);
            double vy = d.getVelocityY();
            if (st == GameState.PLAYING && d.isAlive() && vy < prevVy[i] - 300) {
                spawnPuffs(d);
            }
            prevVy[i] = vy;
        }
        prevState = st;
        prevScore = model.getScore();

        shakeLeft = Math.max(0, shakeLeft - dt);
        popLeft = Math.max(0, popLeft - dt);

        for (int i = puffs.size() - 1; i >= 0; i--) {
            Puff p = puffs.get(i);
            p.life -= dt;
            if (p.life <= 0) {
                puffs.remove(i);
            } else {
                p.x += p.vx * dt;
                p.y += p.vy * dt;
            }
        }

        repaint();
    }

    private void spawnPuffs(Duck d) {
        for (int i = 0; i < 5; i++) {
            Puff p = new Puff();
            p.x = d.getX() + 6 + rnd.nextDouble() * 8;
            p.y = d.getY() + d.getHeight() - 2;
            p.vx = -50 - rnd.nextDouble() * 40;
            p.vy = 20 + rnd.nextDouble() * 40;
            p.maxLife = p.life = 0.35 + rnd.nextDouble() * 0.2;
            p.size = 5 + rnd.nextDouble() * 5;
            puffs.add(p);
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double scale = Math.min(getWidth() / (double) GameModel.WIDTH, getHeight() / (double) GameModel.HEIGHT);
        if (scale <= 0) {
            g.dispose();
            return;
        }
        model.setWorldWidth(getWidth() / scale);
        g.setColor(SKY_TOP);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.translate(0, getHeight() - GameModel.HEIGHT * scale);
        g.scale(scale, scale);

        if (shakeLeft > 0) {
            double amp = 6 * (shakeLeft / 0.35);
            g.translate((rnd.nextDouble() - 0.5) * amp * 2, (rnd.nextDouble() - 0.5) * amp * 2);
        }

        drawBackground(g);
        for (Pipe p : model.getPipes()) {
            drawPipe(g, p);
        }
        drawGround(g);
        drawPuffs(g);
        List<Duck> ducks = model.getDucks();
        for (int i = 0; i < ducks.size(); i++) {
            drawDuck(g, ducks.get(i), i);
        }
        drawHud(g);
        g.dispose();
    }

    /** Ancho visible del mundo, en píxeles enteros */
    private int worldW() {
        return (int) Math.ceil(model.getWorldWidth());
    }

    private void drawBackground(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, SKY_TOP, 0, GameModel.GROUND_Y, SKY_BOTTOM));
        g.fillRect(-10, -2000, worldW() + 20, GameModel.GROUND_Y + 2010);

        g.setColor(new Color(255, 255, 255, 170));
        for (int off = 0; off < worldW() + 120; off += CLOUD_PERIOD) {
            for (double[] c : clouds) {
                double x = c[0] + off, y = c[1], s = c[2];
                g.fill(new Ellipse2D.Double(x, y, 70 * s, 26 * s));
                g.fill(new Ellipse2D.Double(x + 14 * s, y - 12 * s, 40 * s, 28 * s));
                g.fill(new Ellipse2D.Double(x + 34 * s, y - 4 * s, 44 * s, 24 * s));
            }
        }

        drawHills(g, HILL_FAR, GameModel.GROUND_Y - 70, 26, 0.012, hillOffset * 0.5);
        drawHills(g, HILL_NEAR, GameModel.GROUND_Y - 30, 18, 0.02, hillOffset);
    }

    /** Dibuja una colina ondulada con una onda seno que se desplaza */
    private void drawHills(Graphics2D g, Color color, int baseY, int amp, double freq, double offset) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(-10, GameModel.GROUND_Y);
        for (int x = -10; x <= worldW() + 10; x += 6) {
            path.lineTo(x, baseY - amp * Math.sin((x + offset) * freq) - amp * 0.5 * Math.sin((x + offset) * freq * 2.3));
        }
        path.lineTo(worldW() + 10, GameModel.GROUND_Y);
        path.closePath();
        g.setColor(color);
        g.fill(path);
    }

    private void drawPipe(Graphics2D g, Pipe p) {
        int x = (int) p.getX();
        int w = (int) p.getWidth();
        int topH = (int) p.getGapY();
        int bottomY = (int) (p.getGapY() + p.getGapSize());
        int bottomH = GameModel.GROUND_Y - bottomY;

        g.setColor(PIPE);
        g.fillRect(x, -2000, w, topH + 2000);
        g.fillRect(x, bottomY, w, bottomH);
        g.setColor(PIPE_LIGHT);
        g.fillRect(x + 6, 0, 8, topH - 22);
        g.fillRect(x + 6, bottomY + 22, 8, bottomH - 22);
        g.setColor(PIPE_DARK);
        g.fillRect(x + w - 10, 0, 10, topH - 22);
        g.fillRect(x + w - 10, bottomY + 22, 10, bottomH - 22);

        // "Bocas" más anchas con borde
        g.setColor(PIPE);
        g.fillRect(x - 4, topH - 22, w + 8, 22);
        g.fillRect(x - 4, bottomY, w + 8, 22);
        g.setColor(PIPE_DARK);
        g.setStroke(new BasicStroke(2));
        g.drawRect(x - 4, topH - 22, w + 8, 22);
        g.drawRect(x - 4, bottomY, w + 8, 22);
    }

    private void drawGround(Graphics2D g) {
        int gy = GameModel.GROUND_Y;
        g.setColor(GROUND);
        g.fillRect(-10, gy, worldW() + 20, GameModel.GROUND_HEIGHT);

        g.setColor(GROUND_DK);
        for (int x = -24; x < worldW() + 24; x += 24) {
            int sx = (int) (x - groundOffset);
            Path2D.Double stripe = new Path2D.Double();
            stripe.moveTo(sx, gy + 10);
            stripe.lineTo(sx + 10, gy + 10);
            stripe.lineTo(sx + 2, gy + GameModel.GROUND_HEIGHT);
            stripe.lineTo(sx - 8, gy + GameModel.GROUND_HEIGHT);
            stripe.closePath();
            g.fill(stripe);
        }
        g.setColor(GRASS);
        g.fillRect(-10, gy, worldW() + 20, 10);
    }

    private void drawPuffs(Graphics2D g) {
        for (Puff p : puffs) {
            float alpha = (float) Math.max(0, Math.min(1, p.life / p.maxLife)) * 0.7f;
            g.setColor(new Color(1f, 1f, 1f, alpha));
            double s = p.size * (1.4 - p.life / p.maxLife * 0.6);   // crece un poco al desvanecerse
            g.fill(new Ellipse2D.Double(p.x - s / 2, p.y - s / 2, s, s));
        }
    }

    private void drawDuck(Graphics2D g, Duck d, int index) {
        int x = (int) d.getX();
        int w = (int) d.getWidth();
        int h = (int) d.getHeight();
        double bob = model.getState() == GameState.READY ? Math.sin(time * 4) * 5 : 0;
        int y = (int) (d.getY() + bob);

        double angle = Math.max(-0.5, Math.min(1.2, d.getVelocityY() / 600.0));
        AffineTransform old = g.getTransform();
        g.rotate(angle, x + w / 2.0, y + h / 2.0);

        Color body = index == 0 ? DUCK_BODY : RED_BODY;
        Color wing = index == 0 ? DUCK_WING : RED_WING;
        if (!d.isAlive()) {
            body = DEAD_BODY;
            wing = DEAD_WING;
        }

        g.setColor(body);
        g.fillOval(x, y, w, h);
        g.setColor(DUCK_BEAK);
        g.fillOval(x + w - 8, y + h / 2 - 1, 14, 9);
        g.setColor(Color.WHITE);
        g.fillOval(x + w - 16, y + 3, 10, 10);
        g.setColor(new Color(40, 40, 50));
        g.fillOval(x + w - 12, y + 6, 4, 4);

        AffineTransform beforeWing = g.getTransform();
        g.rotate(Math.sin(wingPhase) * 0.7, x + 10, y + h / 2.0);
        g.setColor(wing);
        g.fillOval(x + 4, y + h / 2 - 1, 16, 9);
        g.setTransform(beforeWing);

        g.setTransform(old);

        if (model.isCoop()) {
            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            g.setColor(new Color(255, 255, 255, d.isAlive() ? 220 : 110));
            g.drawString("J" + (index + 1), x + w / 2 - 6, y - 4);
        }
    }

    private void drawHud(Graphics2D g) {
        GameState state = model.getState();

        double scale = 1 + 0.35 * (popLeft / 0.25);
        AffineTransform old = g.getTransform();
        g.translate(worldW() / 2.0, 70);
        g.scale(scale, scale);
        g.setFont(new Font("SansSerif", Font.BOLD, 44));
        drawCenteredAt(g, String.valueOf(model.getScore()), 0, 0, TEXT, 1f);
        g.setTransform(old);

        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.setColor(TEXT);
        g.drawString("Dificultad: " + model.getStrategy().name(), 10, 18);

        if (state == GameState.READY) {
            float a = (float) (0.65 + 0.35 * Math.sin(time * 3));
            g.setFont(new Font("SansSerif", Font.BOLD, 22));
            if (model.isCoop()) {
                g.setFont(new Font("SansSerif", Font.BOLD, 20));
                drawCenteredAt(g, "J1 (amarillo): ESPACIO", worldW() / 2, 380, TEXT, a);
                drawCenteredAt(g, "J2 (rojo): flecha ARRIBA", worldW() / 2, 408, TEXT, a);
                drawCenteredAt(g, "cualquiera empieza", worldW() / 2, 436, TEXT, a);
            } else {
                drawCenteredAt(g, "Pulsa ESPACIO o haz clic", worldW() / 2, 300, TEXT, a);
                drawCenteredAt(g, "para empezar", worldW() / 2, 328, TEXT, a);
            }
        } else if (state == GameState.GAME_OVER) {
            float veil = (float) Math.min(1, overTime / 0.5) * 0.35f;
            g.setComposite(AlphaComposite.SrcOver);
            g.setColor(new Color(40, 35, 55, (int) (veil * 255)));
            g.fillRect(-10, -2000, worldW() + 20, GameModel.HEIGHT + 2020);

            double k = Math.min(1, overTime / 0.5);
            double ease = 1 - (1 - k) * (1 - k);
            int y = (int) (180 + 90 * ease);
            g.setFont(new Font("SansSerif", Font.BOLD, 40));
            drawCenteredAt(g, "GAME OVER", worldW() / 2, y, new Color(226, 120, 110), (float) k);

            float a2 = (float) Math.max(0, Math.min(1, (overTime - 0.4) / 0.4));
            g.setFont(new Font("SansSerif", Font.BOLD, 18));
            drawCenteredAt(g, "ESPACIO para reintentar", worldW() / 2, 310, TEXT, a2);
        }
    }

    private void drawCenteredAt(Graphics2D g, String text, int cx, int y, Color color, float alpha) {
        FontMetrics fm = g.getFontMetrics();
        int x = cx - fm.stringWidth(text) / 2;
        int a = Math.max(0, Math.min(255, (int) (alpha * 255)));
        g.setColor(new Color(30, 30, 40, (int) (a * 0.55)));
        g.drawString(text, x + 2, y + 2);
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), a));
        g.drawString(text, x, y);
    }
}
