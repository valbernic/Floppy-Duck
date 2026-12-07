package modelo;

/** Pipe — un par de tuberías (una arriba y otra abajo) con un HUECO en medio */
public class Pipe extends GameObject {
    /** Ancho de la tubería en píxeles */
    public static final double WIDTH = 60;

    private final double gapY;
    private final double gapSize;
    private double speed;
    private boolean passed;

    public Pipe(double x, double gapY, double gapSize) {
        super(x, 0, WIDTH, GameModel.GROUND_Y);
        this.gapY = gapY;
        this.gapSize = gapSize;
    }

    /** Las tuberías avanzan de derecha a izquierda; el pato nunca se mueve en horizontal */
    @Override
    public void update(double dt) {
        x -= speed * dt;
    }

    /** POLIMORFISMO (sobrescritura) */
    @Override
    public boolean intersects(GameObject o) {
        boolean solapaEnX = x < o.getX() + o.getWidth() && x + width > o.getX();
        if (!solapaEnX) {
            return false;
        }
        boolean dentroDelHueco = o.getY() >= gapY && o.getY() + o.getHeight() <= gapY + gapSize;
        return !dentroDelHueco;
    }

    /** ¿Ya salió completamente por la izquierda? */
    public boolean isOffScreen() {
        return x + width < 0;
    }

    public void setSpeed(double speed) { this.speed = speed; }
    public double getGapY()            { return gapY; }
    public double getGapSize()         { return gapSize; }
    public boolean isPassed()          { return passed; }
    public void markPassed()           { passed = true; }
}
