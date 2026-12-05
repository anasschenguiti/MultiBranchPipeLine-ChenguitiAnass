public class App {
    public int add(int a, int b) {
        return a + b;
    }

    public static void main(String[] args) {
        App app = new App();
        System.out.println("Hello depuis la branche dev ! 2 + 3 = " + app.add(2, 3));
    }
}