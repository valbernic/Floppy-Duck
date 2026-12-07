package modelo;

/** Duck — el pato que controla el jugador */
public class Duck extends GameObject {
    /** Aceleración de la gravedad en píxeles/segundo² */
    public static final double GRAVITY = 1500;

    /** Velocidad que se asigna al saltar */
    public static final double FLAP_SPEED = -440;

    /** Límite de velocidad de caída, para que el pato no caiga "demasiado" rápido */
    public static final double MAX_FALL_SPEED = 720;

    private double velocityY;

    private boolean alive = true;

    public Duck(double x, double y) {
        this(x, y, 34, 26);   // tamaño normal: 34 x 26 píxeles
    }

    public Duck(double x, double y, double width, double height) {
        super(x, y, width, height);
    }

    /** El salto */
    public void flap() {
        velocityY = FLAP_SPEED;
    }

    /** Física del pato */
    @Override
    public void update(double dt) {
        velocityY = Math.min(velocityY + GRAVITY * dt, MAX_FALL_SPEED);
        y += velocityY * dt;
    }

    /** Devuelve el pato a su posición inicial y lo detiene (se usa al reiniciar) */
    public void reset(double x, double y) {
        this.x = x;
        this.y = y;
        this.velocityY = 0;
    }

    /** El pato chocó */
    public void kill() {
        alive = false;
        velocityY = Math.max(velocityY, 0);
        if (y < 0) {
            y = 0;
        }
    }

    /** Apoya al pato muerto sobre el suelo y lo detiene */
    public void landOn(double groundY) {
        y = groundY - height;
        velocityY = 0;
    }

    public boolean isAlive() {
        return alive;
    }

    /** La vista lo usa para inclinar el pato */
    public double getVelocityY() {
        return velocityY;
    }
}
