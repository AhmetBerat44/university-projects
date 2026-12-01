// Ahmet Berat Ozdemir
// 2024400015

public class Mario {
    //Attributions for Mario


    //coodinates
    public int x;
    public int y;

    //speedx and smooth movement
    public double preciseX;
    public double speedX = 0;

    //sppedy and gravity effect
    public double speedY;
    public double gravity;

    //mario`s size,is he  dead? and death count mechanism
    private int size;
    private int deathCount;
    private boolean isDead;

    //spawning point cordinates
    private int spawnX;
    private int spawnY;

    // Movement states
    private boolean facingRight = true;
    private boolean onGround = false;
    private boolean isJumping = false;
    private boolean isCrouching = false;

    // Animation parameters
    private int walkFrame = 0;
    private int frameCounter = 0;

    // Death animation states
    private boolean deathAnimating = false;
    private double deathBounceY = 0;
    private double deathBounceSpeed = 0;
    private boolean fellOffScreen = false;

    // Portal condition
    private boolean insidePortal = false;

    // Jump condition
    private boolean wWasPressed = false;
    private boolean sWasPressed = false;

    //constructor for mario
    public Mario(int x, int y) {
        this.spawnX=x;
        this.spawnY=y;
        this.x = x;
        this.preciseX = x;
        this.y = y;
        this.size = 40;
        this.gravity = 0.5;
        this.speedY = 0;
        this.speedX = 0;
        this.deathCount = 0;
        this.isDead = false;
    }

    //reaching the attributions through getter methods
    public int getSize() { return size; }
    public int getDeathCount() { return deathCount; }
    public boolean isDead() { return isDead; }
    public boolean isDeathAnimating() { return deathAnimating; }
    public boolean hasFellOffScreen() { return fellOffScreen; }
    public boolean isCrouching() { return isCrouching; }
    public boolean isInsidePortal() { return insidePortal; }

    //setting portal state
    public void setInsidePortal(boolean v) { insidePortal = v; }

    //position sencronization
    public void syncX(int newX) {
        this.x = newX;
        this.preciseX = (double)newX; // just integer num
        this.speedX = 0;
    }

    //is mario on the ground?
    public int handleInput(int frame, boolean grounded) {
        this.onGround = grounded;

        //inputs from keyboard
        boolean wNow = StdDraw.isKeyPressed(java.awt.event.KeyEvent.VK_W);
        boolean sNow = StdDraw.isKeyPressed(java.awt.event.KeyEvent.VK_S);
        boolean aPressed = StdDraw.isKeyPressed(java.awt.event.KeyEvent.VK_A);
        boolean dPressed = StdDraw.isKeyPressed(java.awt.event.KeyEvent.VK_D);

        //crouch only on the ground
        isCrouching = sNow && onGround;

        //jump just for the first press to the key
        if (wNow && !wWasPressed && onGround && !isDead) {
            jump();
        }
        wWasPressed = wNow;

        //accelerate to left,right as long as keys pressed
        if (!isDead && !isCrouching) {
            if (aPressed) {
                speedX -= 1.2;
                facingRight = false;
            } else if (dPressed) {
                speedX += 1.2;
                facingRight = true;
            } else {     //if not pressed slow down and stop
                speedX *= 0.75;
                if (Math.abs(speedX) < 0.2) speedX = 0;
            }
            //max speed
            if (speedX > 5.5) speedX = 5.5;
            if (speedX < -5.5) speedX = -5.5;
            //if there is move
            if (speedX != 0) {
                preciseX += speedX; //smooth move
                x = (int) preciseX; //transform into integer cordinate
                if (onGround) {
                    frameCounter++; //frame counter
                    int animSpeed = Math.abs(speedX) > 3 ? 5 : 8; //faster
                    if (frameCounter >= animSpeed) {
                        walkFrame = 1 - walkFrame; //changing frame
                        frameCounter = 0;
                    }
                }
            } else {
                walkFrame = 0;
                frameCounter = 0;
            }
        } else {  //slowing down if crouch or death
            speedX *= 0.75;
            if (Math.abs(speedX) < 0.2) speedX = 0;
            preciseX += speedX;
            x = (int) preciseX;
        }

        if (deathAnimating) {
            deathBounceY += deathBounceSpeed; //death animation move
            deathBounceSpeed -= gravity; //gravity effect
            y = (int) deathBounceY;
            if (y < -60) { //in case of becoming off screen
                deathAnimating = false;
                fellOffScreen = true;
            }
        }

        boolean sEdge = sNow && !sWasPressed;
        sWasPressed = sNow;
        return sEdge ? 1 : 0; //signal for portal
    }
    //jumping
    public void jump() {
        if (onGround && !isDead) {
            speedY = 11.0;
            isJumping = true;
        }
    }
    //checking collision between mario and enemies according to their size and cordinates
    public boolean checkEnemyCollision(Enemy enemy) {
        int ex = enemy.getX();
        int ey = enemy.getY();
        int es = enemy.getSize();
        int halfS = size / 2;
        int halfE = es / 2;
        return Math.abs(x - ex) < (halfS + halfE - 4) && Math.abs(y - ey) < (halfS + halfE - 4);
    }
    //death happens
    public void die() {
        if (!isDead) {
            isDead = true;
            deathCount++;
            deathAnimating = true;
            fellOffScreen = false;
            deathBounceY = y;
            deathBounceSpeed = 12;
            speedY = 0;
        }
    }
    //mario get respawned in specified cordinates and states get false
    public void respawn() {
        x = spawnX;
        preciseX = spawnX;
        y = spawnY;
        speedY = 0;
        speedX = 0;
        isDead = false;
        deathAnimating = false;
        fellOffScreen = false;
        isJumping = false;
        isCrouching = false;
        insidePortal = false;
        walkFrame = 0;
        frameCounter = 0;
    }
    //sprite=picture of object
    public void draw() {
        String sprite = getSprite();
        StdDraw.picture((int)x, (int)y, "assets/" + sprite + ".png", size, size);
    }
    //according to states,sprite changes as well as animated png.
    private String getSprite() {
        if (isDead || deathAnimating) return "dead";
        if (isCrouching) return "crouch";

        if (!onGround) {
            return facingRight ? "jumpRight" : "jumpLeft";
        }

        if (Math.abs(speedX) > 0.5) {
            if (facingRight) {
                return walkFrame == 0 ? "walkRight1" : "walkRight2";
            } else {
                return walkFrame == 0 ? "walkLeft1" : "walkLeft2";
            }
        }
        return facingRight ? "standRight" : "standLeft";
    }
}