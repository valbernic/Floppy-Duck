package modelo;

/** GameObject — clase ABSTRACTA base de todo lo que existe en el mundo del juego */
public abstract class GameObject {
    protected double x;
    protected double y;
    protected double width;
    protected double height;

    protected GameObject(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /** Avanza el objeto "dt" segundos */
    public abstract void update(double dt);

    /** Colisión entre rectángulos (AABB = "axis-aligned bounding box") */
    public boolean intersects(GameObject o) {
        return x < o.x + o.width && x + width > o.x
            && y < o.y + o.height && y + height > o.y;
    }

    public double getX()      { return x; }
    public double getY()      { return y; }
    public double getWidth()  { return width; }
    public double getHeight() { return height; }
}
