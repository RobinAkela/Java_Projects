public class Leaf extends Component {
    public Leaf(String name, int weight) { super(name, weight); }
    public int getWeight() { return weight; }
    public String toString() { return name + " (" + weight + " g)"; }
}
