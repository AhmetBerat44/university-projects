// Name:Ahmet Berat Ozdemir
// ID: 2024400015
import java.awt.*;
import java.awt.event.KeyEvent;

public class Main {
    static final int CANVAS_WIDTH = 400;
    static final int CANVAS_HEIGHT = 600;
    public static void main(String[] args) {
        StdDraw.setCanvasSize(CANVAS_WIDTH, CANVAS_HEIGHT);
        StdDraw.setXscale(0, CANVAS_WIDTH);
        StdDraw.setYscale(0, CANVAS_HEIGHT);
        StdDraw.setTitle("2042: Interceptor");
        StdDraw.enableDoubleBuffering();
//MAIN MENU
        StdDraw.setPenColor(Color.LIGHT_GRAY);
        boolean spaceWasPressed=false;
        int default_FPS = 20;
        double default_Speed = 20.0;
        double interceptor_positionY = (double) CANVAS_HEIGHT / 4;
        double interceptor_positionX = (double) CANVAS_WIDTH / 2;
        double[] bulletX = new double[100];
        double[] bulletY = new double[100];
        boolean[] bulletActive = new boolean[100];
        int bulletCount = 0;
        int bullet_speed = 10;
        String defaults1 = "FPS: " + " " + default_FPS + " | " + " Speed:" + " " + default_Speed;
        Font font1 = new Font("Arial", Font.BOLD, 10);
        StdDraw.setFont(font1);
        StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 4, "Move: [←][↑][→][↓]");
        StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 4.5, "Shoot: [Space]");
        StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 5, "Press [ENTER] to start");
        StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 5.5, "FPS: A/D  Speed: Q/E");
        Font font2 = new Font("Arial", Font.BOLD, 12);
        StdDraw.setFont(font2);
        StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 2.4, defaults1);
        Font font3 = new Font("Arial", Font.BOLD, 15);
        StdDraw.setFont(font3);
        StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 2.2, ">START GAME<");


        while (!StdDraw.isKeyPressed(KeyEvent.VK_ENTER)) {
            StdDraw.clear();
            if (StdDraw.isKeyPressed(65)) {
                default_FPS++;
            }
            if (StdDraw.isKeyPressed(68) && default_FPS != 0.0) {
                default_FPS--;
            }
            if (StdDraw.isKeyPressed(81)) {
                default_Speed++;
            }
            if (StdDraw.isKeyPressed(69) && default_Speed != 0.0) {
                default_Speed--;
            }
            if (StdDraw.isKeyPressed(37)) {
                interceptor_positionX = Math.max(0, interceptor_positionX - default_Speed);
            }
            if (StdDraw.isKeyPressed(39)) {
                interceptor_positionX = Math.min(CANVAS_WIDTH, interceptor_positionX + default_Speed);
            }
            if (StdDraw.isKeyPressed(38)) {
                interceptor_positionY = Math.min(CANVAS_HEIGHT, interceptor_positionY + default_Speed);
            }
            if (StdDraw.isKeyPressed(40)) {
                interceptor_positionY = Math.max(0, interceptor_positionY - default_Speed);
            }
            boolean spaceNow = StdDraw.isKeyPressed(32);
            if (spaceNow && !spaceWasPressed) {
                bulletX[bulletCount] = interceptor_positionX;
                bulletY[bulletCount] = interceptor_positionY;
                bulletActive[bulletCount] = true;
                bulletCount++;
                if (bulletCount >= 100) bulletCount = 0;
            }
            spaceWasPressed = spaceNow;
            StdDraw.setPenColor(Color.LIGHT_GRAY);
            StdDraw.picture((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 2, "assets/background.png", CANVAS_WIDTH, CANVAS_HEIGHT);
            StdDraw.picture((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 1.6, "assets/title.png", (double) CANVAS_WIDTH / 1.2, (double) CANVAS_HEIGHT / 4);
            StdDraw.picture(interceptor_positionX, interceptor_positionY, "assets/interceptor.png", (double) CANVAS_WIDTH / 8, (double) CANVAS_HEIGHT / 8);
            for (int i = 0; i < bulletCount; i++) {
                bulletY[i] += bullet_speed;
                if (bulletY[i] > CANVAS_HEIGHT) {
                    bulletActive[i] = false;
                } else {
                    StdDraw.picture(bulletX[i], bulletY[i], "assets/bullet.png", (double) CANVAS_WIDTH / 30, (double) CANVAS_HEIGHT / 30);
                }
            }
            String defaults = "FPS: " + " " + default_FPS + " | " + " Speed:" + " " + default_Speed;
            Font font4 = new Font("Arial", Font.BOLD, 8);
            StdDraw.setFont(font4);
            StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 5.5, "Move: [←][↑][→][↓]");
            StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 6, "Shoot: [Space]");
            StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 6.5, "Press [ENTER] to start");
            StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 7, "FPS: A/D  Speed: Q/E");
            Font font5 = new Font("Arial", Font.BOLD, 12);
            StdDraw.setFont(font5);
            StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 2.4, defaults);
            Font font6 = new Font("Arial", Font.BOLD, 18);
            StdDraw.setFont(font6);
            StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 2.2, ">START GAME<");
            StdDraw.show();
            StdDraw.pause(1000 / default_FPS);
        }

        boolean restart = true;
        while (restart) {

            bulletCount = 0;
            for (int i = 0; i < 100; i++) {
                bulletActive[i] = false;
                bulletY[i] = 0;
            }

            interceptor_positionX = (double) CANVAS_WIDTH / 2;
            interceptor_positionY = (double) CANVAS_HEIGHT / 4;

            boolean SpaceWasPressed=false;
            boolean isPause = false;
            boolean gamerunning = true;
            double enemySpeed = 4.0;
            double enemybullet_speed = 4.0;
            int enemyDirection = 1;
            double[] bulletenemyX = new double[100];
            double[] bulletenemyY = new double[100];
            boolean[] enemybulletActive = new boolean[100];
            double[] enemyX = new double[6];
            double[] enemyY = new double[6];
            boolean[] enemyActive = new boolean[6];
            enemyX[0] = CANVAS_WIDTH / 4.2;
            enemyY[0] = CANVAS_HEIGHT / 1.1;
            enemyX[1] = CANVAS_WIDTH / 1.9;
            enemyY[1] = CANVAS_HEIGHT / 1.1;
            enemyX[2] = CANVAS_WIDTH / 1.2;
            enemyY[2] = CANVAS_HEIGHT / 1.1;
            enemyX[3] = CANVAS_WIDTH / 4.2;
            enemyY[3] = CANVAS_HEIGHT / 1.3;
            enemyX[4] = CANVAS_WIDTH / 1.9;
            enemyY[4] = CANVAS_HEIGHT / 1.3;
            enemyX[5] = CANVAS_WIDTH / 1.2;
            enemyY[5] = CANVAS_HEIGHT / 1.3;
            for (int i = 0; i < 6; i++) {
                enemyActive[i] = true;
            }
            boolean[] explosionActive = new boolean[6];
            int[] explosionTimer = new int[6];
            double[] explosionX = new double[6];
            double[] explosionY = new double[6];
            Font font7 = new Font("Arial", Font.BOLD, 13);
            StdDraw.setPenColor(Color.white);
            int current_point = 0;
            int lives = 3;
            double X_change = 0.07;
            double[] heartX = new double[6];
            double[] heartY = new double[6];
            boolean[] heartActive = new boolean[6];
            int enemy_counter = 6;
            while (gamerunning) {
                StdDraw.clear();
                if (StdDraw.isKeyPressed(80)) {
                    isPause = !isPause;
                }
                if (isPause) {
                    StdDraw.picture((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 2, "assets/background.png", CANVAS_WIDTH, CANVAS_HEIGHT);
                    for (int i = 0; i < 6; i++) {
                        if (enemyActive[i]) {
                            StdDraw.picture(enemyX[i], enemyY[i], "assets/enemyFighter.png", CANVAS_WIDTH / 6, CANVAS_HEIGHT / 10);
                        }
                    }
                    StdDraw.picture(interceptor_positionX, interceptor_positionY, "assets/interceptor.png", (double) CANVAS_WIDTH / 8, (double) CANVAS_HEIGHT / 8);
                    StdDraw.picture((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 2, "assets/paused.png", (double) CANVAS_WIDTH / 3, (double) CANVAS_HEIGHT / 8);
                    for (int i = 0; i < 100; i++) {
                        if (bulletActive[i]) {
                            StdDraw.picture(bulletX[i], bulletY[i], "assets/bullet.png", (double) CANVAS_WIDTH / 30, (double) CANVAS_HEIGHT / 20);
                        }
                    }
                    for (int i = 0; i < 100; i++) {
                        if (enemybulletActive[i]) {
                            StdDraw.picture(bulletenemyX[i], bulletenemyY[i], "assets/enemyBullet.png", (double) CANVAS_WIDTH / 30, (double) CANVAS_HEIGHT / 20);
                        }
                    }

                    StdDraw.text((double) CANVAS_WIDTH / 10.5, (double) CANVAS_HEIGHT / 1.02, "Score:" + current_point);
                    for (int a = 0; a < lives; a++) {
                        StdDraw.picture((double) CANVAS_WIDTH / (1.1 + a * X_change), (double) CANVAS_HEIGHT / 1.05, "assets/heart.png", (double) CANVAS_WIDTH / 20, (double) CANVAS_HEIGHT / 20);
                    }
                    StdDraw.show();
                    StdDraw.pause(1000 / default_FPS);
                } else if (!isPause) {
                    double mostRight = 0;
                    double mostLeft = CANVAS_WIDTH;
                    for (int i = 0; i < 6; i++) {
                        if (enemyActive[i]) {
                            if (enemyX[i] > mostRight) mostRight = enemyX[i];
                            if (enemyX[i] < mostLeft) mostLeft = enemyX[i];
                        }
                    }

                    if (mostRight + enemySpeed >= CANVAS_WIDTH || mostLeft < enemySpeed) {
                        enemyDirection *= -1;
                    }
                    for (int i = 0; i < 6; i++) {
                        if (enemyActive[i]) {
                            enemyX[i] += enemySpeed * enemyDirection;
                        }
                    }
                    for (int i = 0; i < 6; i++) {
                        if (enemyActive[i]) {
                            if (Math.random() < 0.01) {
                                for (int j = 0; j < 100; j++) {
                                    if (!enemybulletActive[j]) {
                                        bulletenemyX[j] = enemyX[i];
                                        bulletenemyY[j] = enemyY[i] - 20;
                                        enemybulletActive[j] = true;
                                        break;
                                    }
                                }
                            }
                        }
                    }


                    if (StdDraw.isKeyPressed(37)) {
                        interceptor_positionX = Math.max(0, interceptor_positionX - default_Speed);
                    }
                    if (StdDraw.isKeyPressed(39)) {
                        interceptor_positionX = Math.min(CANVAS_WIDTH, interceptor_positionX + default_Speed);
                    }
                    if (StdDraw.isKeyPressed(38)) {
                        interceptor_positionY = Math.min(CANVAS_HEIGHT, interceptor_positionY + default_Speed);
                    }
                    if (StdDraw.isKeyPressed(40)) {
                        interceptor_positionY = Math.max(0, interceptor_positionY - default_Speed);
                    }
                    boolean spaceNow = StdDraw.isKeyPressed(32);
                    if (spaceNow && !SpaceWasPressed) {
                        bulletX[bulletCount] = interceptor_positionX;
                        bulletY[bulletCount] = interceptor_positionY;
                        bulletActive[bulletCount] = true;
                        bulletCount++;
                        if (bulletCount >= 100) bulletCount = 0;
                    }
                    SpaceWasPressed = spaceNow;
                    for (int i = 0; i < 100; i++) {
                        if (bulletActive[i]) {
                            for (int j = 0; j < 6; j++) {
                                if (enemyActive[j]) {
                                    double ew = CANVAS_WIDTH / 6.0, eh = CANVAS_HEIGHT / 10.0;
                                    double bw = CANVAS_WIDTH / 30.0, bh = CANVAS_HEIGHT / 30.0;
                                    boolean hit = bulletX[i] - bw / 2 < enemyX[j] + ew / 2 &&
                                            bulletX[i] + bw / 2 > enemyX[j] - ew / 2 &&
                                            bulletY[i] - bh / 2 < enemyY[j] + eh / 2 &&
                                            bulletY[i] + bh / 2 > enemyY[j] - eh / 2;
                                    if (hit) {
                                        bulletActive[i] = false;
                                        enemyActive[j] = false;
                                        explosionActive[j] = true;
                                        current_point += 30;
                                        enemy_counter -= 1;
                                        if (enemy_counter == 0) {
                                            gamerunning = false;
                                        }
                                        explosionTimer[j] = 0;
                                        explosionX[j] = enemyX[j];
                                        explosionY[j] = enemyY[j];
                                        if (Math.random() < 0.5) {
                                            heartActive[j] = true;
                                            heartX[j] = enemyX[j];
                                            heartY[j] = enemyY[j];
                                            StdDraw.picture(enemyX[j], enemyY[j], "assets/heart.png", (double) CANVAS_WIDTH / 20, (double) CANVAS_HEIGHT / 20);
                                        }
                                    }
                                }
                            }
                        }
                    }
                    for (int i = 0; i < 100; i++) {
                        if (enemybulletActive[i]) {
                            double iw = CANVAS_WIDTH / 8.0, ih = CANVAS_HEIGHT / 8.0;
                            double bw = CANVAS_WIDTH / 30.0, bh = CANVAS_HEIGHT / 20.0;
                            boolean hit = bulletenemyX[i] - bw / 2 < interceptor_positionX + iw / 2 &&
                                    bulletenemyX[i] + bw / 2 > interceptor_positionX - iw / 2 &&
                                    bulletenemyY[i] - bh / 2 < interceptor_positionY + ih / 2 &&
                                    bulletenemyY[i] + bh / 2 > interceptor_positionY - ih / 2;
                            if (hit) {
                                enemybulletActive[i] = false;
                                lives--;
                                if (lives <= 0) gamerunning = false;

                            }
                        }
                    }
                    for (int j = 0; j < 6; j++) {
                        if (enemyActive[j]) {
                            double aw = CANVAS_WIDTH / 8.0, ag = CANVAS_HEIGHT / 8.0;
                            double ew = CANVAS_WIDTH / 6.0, eh = CANVAS_HEIGHT / 10.0;
                            boolean hit1 = enemyX[j] - ew / 2 < interceptor_positionX + aw / 2 &&
                                    enemyX[j] + ew / 2 > interceptor_positionX - aw / 2 &&
                                    enemyY[j] - eh / 2 < interceptor_positionY + ag / 2 &&
                                    enemyY[j] + eh / 2 > interceptor_positionY - ag / 2;
                            if (hit1) {
                                enemyActive[j] = false;
                                explosionActive[j] = true;
                                explosionTimer[j] = 0;
                                explosionX[j] = enemyX[j];
                                explosionY[j] = enemyY[j];
                                lives--;
                                if (lives <= 0) gamerunning = false;

                            }
                        }
                    }

                    StdDraw.picture((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 2, "assets/background.png", CANVAS_WIDTH, CANVAS_HEIGHT);
                    for (int i = 0; i < 6; i++) {
                        if (heartActive[i]) {
                            heartY[i] -= 10;
                            if (heartY[i] < 0) heartActive[i] = false;
                            else {
                                StdDraw.picture(heartX[i], heartY[i], "assets/heart.png", (double) CANVAS_WIDTH / 20, (double) CANVAS_HEIGHT / 20);
                            }
                        }
                    }
                    for (int i = 0; i < 6; i++) {
                        if (heartActive[i]) {
                            double iw = CANVAS_WIDTH / 8.0, ih = CANVAS_HEIGHT / 8.0;
                            boolean hit = heartX[i] - 10 < interceptor_positionX + iw / 2 &&
                                    heartX[i] + 10 > interceptor_positionX - iw / 2 &&
                                    heartY[i] - 10 < interceptor_positionY + ih / 2 &&
                                    heartY[i] + 10 > interceptor_positionY - ih / 2;
                            if (hit) {
                                heartActive[i] = false;
                                lives++;
                                StdDraw.picture(heartX[i], heartY[i], "assets/heart.png", (double) CANVAS_WIDTH / 20, (double) CANVAS_HEIGHT / 20);

                            }

                        }
                    }
                    StdDraw.text((double) CANVAS_WIDTH / 10.5, (double) CANVAS_HEIGHT / 1.02, "Score:" + current_point);
                    for (int a = 0; a < lives; a++) {
                        StdDraw.picture((double) CANVAS_WIDTH / (1.1 + a * X_change), (double) CANVAS_HEIGHT / 1.05, "assets/heart.png", (double) CANVAS_WIDTH / 20, (double) CANVAS_HEIGHT / 20);
                    }
                    for (int i = 0; i < 6; i++) {
                        if (enemyActive[i]) {
                            StdDraw.picture(enemyX[i], enemyY[i], "assets/enemyFighter.png", CANVAS_WIDTH / 6, CANVAS_HEIGHT / 10);
                        }
                    }

                    for (int i = 0; i < bulletCount; i++) {
                        if(bulletActive[i]){
                            bulletY[i] += bullet_speed;
                            if (bulletY[i] > CANVAS_HEIGHT) {
                                bulletActive[i] = false;
                            } else {
                                StdDraw.picture(bulletX[i], bulletY[i], "assets/bullet.png", (double) CANVAS_WIDTH / 30, (double) CANVAS_HEIGHT / 20);
                            }
                        }
                    }
                    for (int i = 0; i < 100; i++) {
                        if (enemybulletActive[i]) {
                            bulletenemyY[i] -= enemybullet_speed;
                            if (bulletenemyY[i] < 0) {
                                enemybulletActive[i] = false;
                            } else {
                                StdDraw.picture(bulletenemyX[i], bulletenemyY[i], "assets/enemyBullet.png", (double) CANVAS_WIDTH / 30, (double) CANVAS_HEIGHT / 20);
                            }
                        }
                    }
                    StdDraw.picture(interceptor_positionX, interceptor_positionY, "assets/interceptor.png", (double) CANVAS_WIDTH / 8, (double) CANVAS_HEIGHT / 8);
                    for (int i = 0; i < 6; i++) {
                        if (explosionActive[i]) {
                            explosionTimer[i]++;
                            if (explosionTimer[i] < 10) {
                                StdDraw.picture(explosionX[i], explosionY[i], "assets/explosionSmall.png", CANVAS_WIDTH / 10.0, CANVAS_HEIGHT / 10.0);
                            } else if (explosionTimer[i] < 20) {
                                StdDraw.picture(explosionX[i], explosionY[i], "assets/explosionBig.png", CANVAS_WIDTH / 10.0, CANVAS_HEIGHT / 10.0);
                            } else {
                                explosionActive[i] = false;
                            }
                        }
                    }
                    StdDraw.show();
                    StdDraw.pause(1000 / default_FPS);
                }

            }
//Last SCREEN

            boolean end = true;
            int select = 0;
            boolean up_press = false;
            boolean down_press = false;
            boolean enter_press = false;
            while (end) {
                StdDraw.clear();
                StdDraw.picture((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 2, "assets/background.png", CANVAS_WIDTH, CANVAS_HEIGHT);

                if (enemy_counter == 0 && lives >= 1) {
                    StdDraw.picture((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 1.6, "assets/victory.png", (double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 6);
                } else {
                    StdDraw.picture((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 1.6, "assets/gameOver.png", (double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 6);
                }
                StdDraw.setFont(new Font("Arial", Font.BOLD, 22));
                StdDraw.setPenColor(Color.white);
                StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 2, "Score: " + current_point);
                if (select == 0) {
                    StdDraw.setFont(new Font("Arial", Font.BOLD, 16));
                    StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 2.6, "> Restart <");
                } else {
                    StdDraw.setFont(new Font("Arial", Font.BOLD, 12));
                    StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 2.6, "Restart");
                }
                if (select == 1) {
                    StdDraw.setFont(new Font("Arial", Font.BOLD, 16));
                    StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 3, "> End Game <");
                } else {
                    StdDraw.setFont(new Font("Arial", Font.BOLD, 12));
                    StdDraw.text((double) CANVAS_WIDTH / 2, (double) CANVAS_HEIGHT / 3, "End Game");
                }

                boolean upNow = StdDraw.isKeyPressed(38);
                boolean downNow = StdDraw.isKeyPressed(40);
                boolean enterNow = StdDraw.isKeyPressed(KeyEvent.VK_ENTER);

                if (upNow && !up_press) select = 0;
                if (downNow && !down_press) select = 1;

                if (enterNow && !enter_press) {
                    if (select == 1) {
                        System.exit(0);
                    } else {
                        end = false;
                    }
                }
                up_press = upNow;
                down_press = downNow;
                enter_press = enterNow;

                StdDraw.show();
                StdDraw.pause(1000 / default_FPS);


            }


        }
    }
}




