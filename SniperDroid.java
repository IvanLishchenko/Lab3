package lab3_pack;

class SniperDroid extends Droid {
    public SniperDroid(String name) { super(name, 80, 20, "Sniper"); }

    @Override
    public int attack() {
        double r = rng.nextDouble();
        if (r < 0.15) {
            System.out.println(name + " промахнувся!");
            return 0;
        }
        if (r < 0.30) {
            System.out.println(name + " зробив потужний постріл!");
            return damage + (rng.nextInt(11) + 15);
        }
        return damage;
    }
}