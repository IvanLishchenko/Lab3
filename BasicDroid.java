package lab3_pack;

class BasicDroid extends Droid {
    public BasicDroid(String name) { super(name, 100, 10, "Droid"); }
    public int attack() { return damage; }
}
