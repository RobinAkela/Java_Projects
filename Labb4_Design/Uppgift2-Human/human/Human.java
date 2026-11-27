package human;

public abstract class Human {
    String name;
    String kind;

    Human(String name, String kind) {
        this.name = name;
        this.kind = kind;
    }

    public String toString() {
        return "Jag är " + kind + " och heter " + name;
    }

    public static Human create(String name, String pnr) {
        int digit = Integer.parseInt(pnr.substring(9, 10));
        if (digit == 0) {
            return new NonBinary(name);
        } else if (digit % 2 == 1) {
            return new Man(name);
        } else {
            return new Woman(name);
        }
    }
}

class NonBinary extends Human {
    NonBinary(String name) { super(name, "icke-binär"); }
}

class Woman extends Human {
    Woman(String name) { super(name, "kvinna"); }
}

class Man extends Human {
    Man(String name) { super(name, "man"); }
}
