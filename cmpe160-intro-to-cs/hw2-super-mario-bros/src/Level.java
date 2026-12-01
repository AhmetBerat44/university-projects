// Ahmet Berat Ozdemir
// 2024400015

import java.util.ArrayList; //for dynamic listing

public class Level {

    private int id; //level no
    private ArrayList<Enemy> enemies;  //enemies in that level
    private String clue;  //clue of the level
    private int[][] coins;  //coin coordinates

    //Attributions of level class
    public Level(int id, ArrayList<Enemy> enemies, String clue, int[][] coins) {
        this.id = id;
        this.enemies = enemies;
        this.clue = clue;
        this.coins = coins;
    }
    //methods to reach attributions protected by private
    public int getId() {
        return id; } //reaching id
    public ArrayList<Enemy> getEnemies() {
        return enemies; } //reaching enemies
    public String getClue() {
        return clue; } //reaching clues
    public int[][] getCoins() {
        return coins; } //reaching coin coodinates
}