import human.*;

public class HumanTestFail {
    public static void main(String[] args) {
        Human billie = new NonBinary("Billie");
        Human anna = new Woman("Anna");
        Human magnus = new Man("Magnus");
        Human h = new Human(){};
    }
}
