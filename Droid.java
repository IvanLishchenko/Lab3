package lab3_pack;

import java.util.List;
import java.util.Random;

abstract class Droid {
    protected String name;
    protected int maxHealth;
    protected int health;
    protected int damage;
    protected String type;
    protected static final Random rng = new Random();

    public Droid(String name, int maxHealth, int damage, String type) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.damage = damage;
        this.type = type;
    }

    public abstract int attack();
    public void onTurnStart(List<Droid> team, List<Droid> enemyTeam) {}

    public void receiveDamage(int dmg) {
        health -= dmg;
        if (health < 0) health = 0;
    }

    public boolean isAlive() { return health > 0; }

    public String description() {
        return String.format("%s \"%s\" HP: %d/%d DMG: %d",
                type, name, health, maxHealth, damage);
    }

    public String serialize() {
        return String.join("|", type, name,
                Integer.toString(maxHealth),
                Integer.toString(health),
                Integer.toString(damage));
    }

    public static Droid createDroidByType(String type, String name) {
        return switch (type.toLowerCase()) {
            case "assault" -> new AssaultDroid(name);
            case "sniper" -> new SniperDroid(name);
            case "medic" -> new MedicDroid(name);
            case "tank" -> new TankDroid(name);
            default -> new BasicDroid(name);
        };
    }
}