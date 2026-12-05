public class AppTest {
    public static void main(String[] args) {
        App app = new App();
        if (app.add(2, 3) != 5) {
            throw new AssertionError("Test échoué : add(2, 3) devrait valoir 5");
        }
        System.out.println("Test OK : add(2, 3) = 5");
    }
}