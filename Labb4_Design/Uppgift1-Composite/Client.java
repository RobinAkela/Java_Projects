import java.util.Iterator;

public class Client {
    public static void main(String[] args) {
        Composite suitcase = new Composite("Resväska", 3500);
        suitcase.add(new Leaf("T-shirt", 200));
        suitcase.add(new Leaf("Jeans", 700));
        suitcase.add(new Leaf("Byxor", 600));
        Leaf book = new Leaf("Bok", 400);
        suitcase.add(book);

        Composite toiletBag = new Composite("Necessär", 150);
        suitcase.add(toiletBag);
        toiletBag.add(new Leaf("Tvål", 100));
        Leaf shampoo = new Leaf("Schampo", 300);
        toiletBag.add(shampoo);
        toiletBag.add(new Leaf("Hårspännen", 20));

        Composite toothBag = new Composite("Tandpåse", 10);
        toiletBag.add(toothBag);
        toothBag.add(new Leaf("Tandborste", 20));
        toothBag.add(new Leaf("Tandkräm", 100));

        Composite shoeBag = new Composite("Skopåse", 50);
        suitcase.add(shoeBag);
        shoeBag.add(new Leaf("Sandaler", 500));
        System.out.println("Total vikt: " + suitcase.getWeight() + " g");
        System.out.println(suitcase);
        System.out.println();
        System.out.println("Med hasNext() och next():");
        Iterator<Component> it = suitcase.iterator();
        while (it.hasNext()) {
            System.out.println(it.next().getName());
        }
        System.out.println();

        System.out.println("Med for-each:");
        for (Component co : suitcase) {
            System.out.println(co.getName());
        }
        System.out.println();
        suitcase.remove(book);
        suitcase.remove(shoeBag);
        toiletBag.remove(shampoo);
        toiletBag.remove(toothBag);
        System.out.println("Total vikt: " + suitcase.getWeight() + " g");
        System.out.println(suitcase);
        System.out.println();
    }
}
