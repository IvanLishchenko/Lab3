package lab3_pack;

import java.util.List;


class MedicDroid extends Droid {
    public MedicDroid(String name) { super(name, 100, 10, "Medic"); }
    public int attack() { return damage; }

    @Override
    public void onTurnStart(List<Droid> team, List<Droid> enemyTeam) {
        // 40% шанс лікування
        if (rng.nextDouble() < 0.4) {
            Droid weakest = null;
            for (Droid d : team) {
                if (!d.isAlive()) continue;
                if (weakest == null || d.health < weakest.health) weakest = d;
            }

            // якщо знайдено когось (у тому числі себе)
            if (weakest != null) {
                int heal = rng.nextInt(11) + 15;
                weakest.health = Math.min(weakest.maxHealth, weakest.health + heal);
                if (weakest == this)
                    System.out.println(name + " вилікував себе на " + heal +
                            " HP (" + health + "/" + maxHealth + ")");
                else
                    System.out.println(name + " вилікував " + weakest.name + " на " + heal +
                            " HP (" + weakest.health + "/" + weakest.maxHealth + ")");
            }
        }
    }
}