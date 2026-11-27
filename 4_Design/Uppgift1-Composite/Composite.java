import java.util.ArrayList;
import java.util.Iterator;

public class Composite extends Component implements Iterable<Component> {
    ArrayList<Component> children = new ArrayList<>();

    public Composite(String name, int weight) { super(name, weight); }

    public void add(Component child) { children.add(child); }
    public void remove(Component child) { children.remove(child); }
    public Component getChild(int index) { return children.get(index); }

    public int getWeight() {
        int total = weight;
        for (Component child : children) {
            total += child.getWeight();
        }
        return total;
    }

    public String toString() {
        String text = name + " (" + weight + " g)";
        for (Component child : children) {
            text += "\n    " + child.toString().replace("\n", "\n    ");
        }
        return text;
    }

    public Iterator<Component> iterator() {
        return new BreadthFirstIterator(this);
        // return new DepthFirstIterator(this);
    }

    static class BreadthFirstIterator implements Iterator<Component> {
        ArrayList<Component> toVisit = new ArrayList<>();

        public boolean hasNext() { return toVisit.size() > 0; }
        public void remove() { }

        BreadthFirstIterator(Component root) { toVisit.add(root); }

        public Component next() {
            Component node = toVisit.remove(0);
            if (node instanceof Composite container) {
                toVisit.addAll(container.children);
            }
            return node;
        }
    }

    static class DepthFirstIterator implements Iterator<Component> {
        ArrayList<Component> toVisit = new ArrayList<>();

        public boolean hasNext() { return toVisit.size() > 0; }
        public void remove() { }

        DepthFirstIterator(Component root) { toVisit.add(root); }

        public Component next() {
            Component node = toVisit.remove(0);
            if (node instanceof Composite container) {
                toVisit.addAll(0, container.children);
            }
            return node;
        }
    }
}
