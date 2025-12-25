public class FPDemo {
    public static void main(String[] args) {
        test(1.2f, 3.4f);
    }

    public static void test(float x, float y) {
        float z = x + y;
        if (z == 4.6f) {
            System.out.println("Path: Sum matches 4.6");
        } else {
            System.out.println("Path: Sum does not match 4.6");
        }
    }
}
