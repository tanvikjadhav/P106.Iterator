public class TestIterator {
    public static void main(String[] args) {

        RBTreeIterable<Integer> tree = new RBTreeIterable<>();

        tree.insert(10);
        tree.insert(5);
        tree.insert(20);
        tree.insert(15);

        for(Integer x : tree){
            System.out.println(x);
        }
    }
}
