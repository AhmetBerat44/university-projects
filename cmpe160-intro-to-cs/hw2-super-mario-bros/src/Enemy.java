// Ahmet Berat Ozdemir
// 2024400015

import java.awt.*;

public class Enemy {
    //private attributions given to enemy(coordinates,size,speed...)
    private int x;
    private int y;
    private int size;
    private int x1;
    private int x2;
    private int direction; // 0 = left, 1 = right(direction)
    private int speed = 2;

    //Shooting mechanic
    private boolean isShooting; //can enemy shoot?
    private static final int MAX_PROJ      = 20; //num of max bullet of enemies in one frame
    private static final int SHOOT_INTERVAL = 90; // frame interval
    //bullet coordinates
    private double[] projX   = new double[MAX_PROJ];
    private double[] projY   = new double[MAX_PROJ];
    //speed of bullet
    private double[] projVX  = new double[MAX_PROJ];
    //is bullet active?
    private boolean[] projOn = new boolean[MAX_PROJ];
    private int shootCooldown;

    // constructor of enemies (Level 1-3)
    public Enemy(int x, int y, int size, int direction, int x1, int x2) {
        this.x         = x;
        this.y         = y;
        this.size      = size;
        this.direction = direction;
        //left and right borders
        this.x1        = x1;
        this.x2        = x2;
        //shooting option
        this.isShooting = false;
    }

    // Shooting constructor of enemies (Level 4)
    public Enemy(int x, int y, int size, int direction, int x1, int x2, boolean isShooting) {
        //calling first constructor
        this(x, y, size, direction, x1, x2);
        this.isShooting   = isShooting;
        this.shootCooldown = 50; // first shot might get late
    }
    //reaching private attributions
    public int getX()  { return x; }
    public int getY()  { return y; }
    public int getSize() { return size; }
    public int getX1() { return x1; }
    public int getX2() { return x2; }
    public boolean isShooting() { return isShooting; }

    // normal movement of enemies
    public void move() {
        if (direction == 1) {
            x += speed;
            if (x >= x2) direction = 0;//turning point
        } else {
            x -= speed;//changing the way
            if (x <= x1) direction = 1;
        }
    }

    //Shooting mechanic
    public void moveWithShooting(int marioX, int marioY) {
        move(); // normal movement method

        // shooting timing
        shootCooldown--; //decreasing every frame
        if (shootCooldown <= 0) {
            fireAt(marioX, marioY); //shoot to mario
            shootCooldown = SHOOT_INTERVAL;
        }

        // as long as bullets in canvas border,they move
        for (int i = 0; i < MAX_PROJ; i++) {
            if (projOn[i]) {
                projX[i] += projVX[i];
                if (projX[i] < 0 || projX[i] > 800) projOn[i] = false;
            }
        }
    }

    // finding empty slot and creating a new bullet
    private void fireAt(int marioX, int marioY) {
        for (int i = 0; i < MAX_PROJ; i++) {
            if (!projOn[i]) {
                projX[i]  = x;
                projY[i]  = y;
                //shoot depends on mario`s location
                projVX[i] = (marioX >= x) ? 5.0 : -5.0;
                projOn[i] = true;
                return;
            }
        }
    }

    // disappear the bullet if mario get hit by that bullet
    public boolean checkProjectileHit(int marioX, int marioY, int marioHalf) {
        int projHalf = 6; //radius of bullet
        for (int i = 0; i < MAX_PROJ; i++) {
            if (projOn[i]) {
                //rectangle collision test
                if (Math.abs(projX[i] - marioX) < marioHalf + projHalf &&
                        Math.abs(projY[i] - marioY) < marioHalf + projHalf) {
                    projOn[i] = false; //bullet is gone
                    return true;
                }
            }
        }
        return false;
    }

    // Drawing enemies
    public void draw() {
        if (!isShooting) {
            // Normal enemy drawing
            StdDraw.picture(x, y, "assets/mushroom.png", size, size);
        } else {
            // Shooting enemy drawing
            drawShootingEnemy();
        }
    }
    //shooter enemy(mad) drawing
    private void drawShootingEnemy() {
        //some attributions
        double r  = size * 0.46;
        double cx = x;
        double cy = y;

        //Drawing special shooter enemies

        // hat (dark read half circle)
        StdDraw.setPenColor(new Color(180, 20, 20));
        StdDraw.filledCircle(cx, cy + size * 0.08, r);

        // white dot on hat
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.filledCircle(cx - size * 0.14, cy + size * 0.22, size * 0.08);
        StdDraw.filledCircle(cx + size * 0.14, cy + size * 0.22, size * 0.08);
        StdDraw.filledCircle(cx,               cy + size * 0.34, size * 0.06);

        // face
        StdDraw.setPenColor(new Color(255, 210, 140));
        StdDraw.filledEllipse(cx, cy - size * 0.10, size * 0.30, size * 0.22);

        // eyes
        StdDraw.setPenColor(new Color(120, 0, 0));
        StdDraw.filledCircle(cx - size * 0.11, cy - size * 0.05, size * 0.07);
        StdDraw.filledCircle(cx + size * 0.11, cy - size * 0.05, size * 0.07);

        // eyes.2
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.filledCircle(cx - size * 0.08, cy - size * 0.08, size * 0.03);
        StdDraw.filledCircle(cx + size * 0.14, cy - size * 0.08, size * 0.03);

        // mouth
        StdDraw.setPenColor(new Color(80, 0, 0));
        StdDraw.filledRectangle(cx, cy - size * 0.22, size * 0.14, size * 0.04);

        // drawing bullets
        for (int i = 0; i < MAX_PROJ; i++) {
            if (projOn[i]) drawProjectile(projX[i], projY[i]);
        }
    }
    //painting bullets
    private void drawProjectile(double px, double py) {
        // outer layer - orange
        StdDraw.setPenColor(new Color(255, 140, 0));
        StdDraw.filledCircle(px, py, 6);
        // middle part - red
        StdDraw.setPenColor(new Color(220, 50, 0));
        StdDraw.filledCircle(px, py, 3.8);
        // center part - white glaze
        StdDraw.setPenColor(new Color(255, 255, 200));
        StdDraw.filledCircle(px, py, 1.5);
    }
}