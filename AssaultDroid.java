package lab3_pack;

class AssaultDroid extends Droid {
    public AssaultDroid(String name) { super(name, 110, 4, "Assault"); }

    @Override
    public int attack() {
    	double attackChance = 1.0;
    	int count = 0;
    	while(rng.nextDouble() < attackChance) {
    		attackChance -= 0.10;
    		count++;
    	}
        System.out.println(name + " вистрілив " + count + " разів!");
        return damage * count;
    }
}