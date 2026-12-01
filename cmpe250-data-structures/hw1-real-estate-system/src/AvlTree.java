import java.util.ArrayList;

/**
 * AVL tree of active houses. Order: price ascending, then size descending,
 * then arrival time ascending. Each node also stores subtree aggregates
 * (size min/max, price max, price sum) used to prune searches and range sums.
 */
public class AvlTree {

    private Node root;

    /** Returns true if 'New' belongs to the left of 'Old' (i.e. ranks before it). */
    private boolean compare(House Old, House New) {
        if (Old.getV() != New.getV()) {
            return Old.getV() > New.getV();
        }
        if (Old.getS() != New.getS()) {
            return Old.getS() < New.getS();
        }
        return Old.getArrival_time() > New.getArrival_time();
    }

    /** Recomputes a node's height and subtree aggregates from its children. */
    private void refresh(Node root) {
        if (root == null) {
            return;
        }
        int leftHeight = (root.left == null) ? 0 : root.left.height;
        int rightHeight = (root.right == null) ? 0 : root.right.height;
        root.height = Math.max(leftHeight, rightHeight) + 1;

        // Start from this node's own house, then merge in each child's aggregates
        int count = 1;
        long sumP = root.house.getV();
        int maxS = root.house.getS();
        int minS = root.house.getS();
        int maxP = root.house.getV();

        if (root.left != null) {
            count += root.left.activeCount;
            sumP += root.left.sumPrice;
            maxS = Math.max(maxS, root.left.maxSize);
            minS = Math.min(minS, root.left.minSize);
            maxP = Math.max(maxP, root.left.maxPrice);
        }
        if (root.right != null) {
            count += root.right.activeCount;
            sumP += root.right.sumPrice;
            maxS = Math.max(maxS, root.right.maxSize);
            minS = Math.min(minS, root.right.minSize);
            maxP = Math.max(maxP, root.right.maxPrice);
        }
        root.maxPrice = maxP;
        root.activeCount = count;
        root.sumPrice = sumP;
        root.maxSize = maxS;
        root.minSize = minS;
    }

    /** Height of a node; an empty subtree has height 0. */
    private int height(Node n) {
        return (n == null) ? 0 : n.height;
    }

    /** Refreshes the node and applies single or double rotations if it is unbalanced. */
    private Node balance(Node root) {
        if (root == null) return null;

        refresh(root);

        int leftH = height(root.left);
        int rightH = height(root.right);

        // Left-heavy: left-right case needs a left rotation on the child first
        if (leftH - rightH > 1) {
            int subLeftH = height(root.left.left);
            int subRightH = height(root.left.right);

            if (subLeftH < subRightH) {
                root.left = rotateLeft(root.left);
            }
            return rotateRight(root);
        }
        // Right-heavy: right-left case needs a right rotation on the child first
        if (rightH - leftH > 1) {
            int subLeftH = height(root.right.left);
            int subRightH = height(root.right.right);

            if (subLeftH > subRightH) {
                root.right = rotateRight(root.right);
            }
            return rotateLeft(root);
        }
        return root;
    }

    /** Left rotation around x; returns the new subtree root. */
    private Node rotateLeft(Node x) {
        if (x == null || x.right == null) {
            return x;
        }
        Node y = x.right;
        Node T2 = y.left;

        y.left = x;
        x.right = T2;

        // Child first, then the new root, since the root's aggregates depend on the child
        refresh(x);
        refresh(y);

        return y;
    }

    /** Right rotation around y; returns the new subtree root. */
    private Node rotateRight(Node y) {
        if (y == null || y.left == null) {
            return y;
        }
        Node x = y.left;
        Node T2 = x.right;

        x.right = y;
        y.left = T2;

        refresh(y);
        refresh(x);

        return x;
    }

    /** Inserts a house into the tree. */
    public void insert(House house) {
        this.root = insert(house, this.root);
    }

    private Node insert(House house, Node node){
        if(node==null){
            return new Node(house);
        }
        if(compare(node.house,house)){
            node.left=insert( house, node.left);
        }
        else{
            node.right=insert( house, node.right);
        }
        return balance(node);

    }

    /** Deletes a house (matched by reference) from the tree. */
    public void delete(House house) {
        this.root = delete(house, this.root);
    }

    private Node delete(House house,Node node){
        if(node==null){
            return null ;
        }
        if(node.house==house){
            // Zero or one child: replace the node with its child
            if (node.left==null){
                return node.right;
            }
            if(node.right==null){
                return node.left;
            }
            else{
                // Two children: copy the in-order successor here, then delete it from the right subtree
                Node wanted=node.right;
                while(wanted.left!=null){
                    wanted=wanted.left;
                }
                node.house=wanted.house;

                node.right=delete(wanted.house,node.right);

            }
        }
        else if (compare(node.house, house)) {
            node.left = delete(house, node.left);
        } else {
            node.right = delete(house, node.right);
        }

        return balance(node);
    }

    /**
     * Fills 'output' with up to 'number' houses, pool by pool (P1 to P4).
     * 'lists' receives the pool number (1-4) of each added house.
     */
    public void search(int price,int size,int number,ArrayList<House> output,ArrayList<Integer> lists){
        // Pool i: cheaper = (price <= maxPrice), bigger = (size >= minSize)
        boolean[] cheaper={true,true,false,false};
        boolean[] bigger={true,false,true,false};

        for(int i=0;i<=3;i++){
            int before_search=output.size();
            collect(root,price,size,cheaper[i],bigger[i],number,output);
            for(int j=before_search;j <output.size();j++){
                lists.add(i+1);
            }
        }

    }

    /**
     * In-order traversal that adds houses of one pool until 'number' results exist.
     * Subtrees are skipped using price order and the size aggregates.
     */
    private void collect(Node root,int price,int size,boolean cheaper,boolean bigger,int number,ArrayList<House> output){
        if(root==null || output.size()>=number){
            return;
        }
        // No house in this subtree can belong to the pool by size
        if(bigger && root.maxSize<size){
            return;
        }
        if(!bigger && root.minSize>=size){
            return;
        }
        // Price is too high for the "cheaper" pool: everything to the right is too high as well
        if(cheaper && root.house.getV()>price){
            collect(root.left,price,size,cheaper,bigger,number,output);
            return;
        }
        // Price is too low for the "above budget" pool: everything to the left is too low as well
        if(!cheaper && root.house.getV()<=price){
            collect(root.right,price,size,cheaper,bigger,number,output);
            return;
        }
        collect(root.left, price, size, cheaper, bigger, number, output);
        if (output.size() < number && (root.house.getS() >= size) == bigger) {
            output.add(root.house);
        }
        collect(root.right, price, size, cheaper, bigger, number, output);
    }

    /** Sum of prices of houses with price <= maxPrice and size >= minSize. */
    public long getTotalPriceRange(int maxPrice, int minSize) {
        return totalHelper(root, maxPrice, minSize);
    }

    private long totalHelper(Node node, int maxPrice, int minSize) {
        if (node == null) {
            return 0;
        }
        // No house in this subtree is large enough
        if (node.maxSize < minSize) {
            return 0;
        }
        // Every house in this subtree qualifies: use the stored sum
        if (node.maxPrice <= maxPrice && node.minSize >= minSize) {
            return node.sumPrice;
        }
        long sum = 0;
        int hPrice = node.house.getV();
        int hSize = node.house.getS();
        if (node.house.isActive && hPrice <= maxPrice && hSize >= minSize) {
            sum += hPrice;
        }
        sum += totalHelper(node.left, maxPrice, minSize);
        // Right subtree prices are >= hPrice, so skip it when hPrice is already too high
        if (hPrice <= maxPrice) {
            sum += totalHelper(node.right, maxPrice, minSize);
        }
        return sum;
    }
}