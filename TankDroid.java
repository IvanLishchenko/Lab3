package lab3_pack;

import java.util.List;

class TankDroid extends Droid {
    private int armor;
    private final int maxArmor = 50;

    public TankDroid(String name) {
        super(name, 90, 12, "Tank");
        this.armor = 20;
    }

    @Override
    public int attack() {
        return damage;
    }

    @Override
    public void onTurnStart(List<Droid> team, List<Droid> enemyTeam) {
        if (rng.nextDouble() < 0.5) {
            int add = rng.nextInt(11) + 5;
            armor = Math.min(maxArmor, armor + add);
            System.out.println(name + " посилив броню на " + add + " (" + armor + "/" + maxArmor + ")");
        }
    }

    @Override
    public void receiveDamage(int dmg) {
        int reduced = Math.max(0, dmg - armor);
        super.receiveDamage(reduced);
        int lost = Math.min(armor, dmg / 2);
        armor -= lost;
        if (armor < 0) armor = 0;
    }

    @Override
    public String description() {
        return String.format("%s \"%s\" HP: %d/%d DMG: %d ARMOR: %d",
                type, name, health, maxHealth, damage, armor);
    }

    @Override
    public String serialize() {
        return super.serialize() + "|" + armor;
    }

    public void setArmor(int a) { this.armor = a; }
}
