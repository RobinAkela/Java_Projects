public abstract class Component {
    String name;
    int weight;

    public Component(String name, int weight) {
        this.name = name;
        this.weight = weight;
    }

    public abstract int getWeight();
    public abstract String toString();
    public String getName() { return name; }
}
