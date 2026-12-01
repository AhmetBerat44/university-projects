/**
 * AVL tree node holding one house plus aggregates over its whole subtree.
 * The aggregates let searches and range sums skip entire subtrees.
 */
public class Node {
    Node left;
    Node right;
    int height;
    House house;
    int maxSize;     // largest floor area in the subtree
    int minSize;     // smallest floor area in the subtree
    long sumPrice;   // sum of prices in the subtree (long to avoid overflow situations)
    int activeCount; // number of houses in the subtree
    int maxPrice;    // highest price in the subtree

    //Creates a leaf node whose properties come from the single house.
    Node(House house){
        this.house=house;
        this.height=1;
        this.maxSize=house.getS();
        this.minSize=house.getS();
        this.sumPrice=house.getV();
        this.activeCount=1;
        this.maxPrice = house.getV();
    }
}