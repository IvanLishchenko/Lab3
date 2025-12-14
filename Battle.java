package lab3_pack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class Battle {
    private static final Scanner sc = new Scanner(System.in);
    private static final List<Droid> pool = new ArrayList<>();
    private static List<String> lastLog = new ArrayList<>();
    private static final Random rng = new Random();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Гра: Битва дроїдів ===");
            System.out.println("1. Створити дроїда");
            System.out.println("2. Показати список");
            System.out.println("3. Бій 1 на 1");
            System.out.println("4. Бій команда на команду");
            System.out.println("5. Автоматично створити дроїдів усіх типів");
            System.out.println("6. Записати проведений бій у файл");
            System.out.println("7. Відтворити проведений бій зі збереженого файлу");
            System.out.println("8. Вийти");
            System.out.print("Оберіть дію: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1" -> createDroidMenu();
                case "2" -> showDroids();
                case "3" -> battleOneOnOneMenu();
                case "4" -> battleTeamVsTeamMenu();
                case "5" -> autoCreateAllTypes();
                case "6" -> saveBattleToFile();
                case "7" -> loadBattleFromFile();
                case "8" -> { System.out.println("Вихід."); return; }
                default -> System.out.println("Невірний вибір.");
            }
        }
    }

    // ==================== Меню створення ====================
    private static void createDroidMenu() {
        System.out.println("Оберіть тип дроїда:");
        System.out.println("1 - Assault");
        System.out.println("2 - Sniper");
        System.out.println("3 - Medic");
        System.out.println("4 - Tank");
        System.out.print("Ваш вибір: ");

        String choice = sc.nextLine().trim();
        String type = switch (choice) {
            case "1" -> "Assault";
            case "2" -> "Sniper";
            case "3" -> "Medic";
            case "4" -> "Tank";
            default -> "Droid";
        };

        System.out.print("Введіть ім'я дроїда: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) name = type + (pool.size() + 1);

        Droid d = Droid.createDroidByType(type, name);
        pool.add(d);
        System.out.println("Створено: " + d.description());
    }

    private static void autoCreateAllTypes() {
        String[] types = {"Assault", "Sniper", "Medic", "Tank"};
        for (String type : types) {
            String name = type + (pool.size() + 1);
            Droid d = Droid.createDroidByType(type, name);
            pool.add(d);
            System.out.println("Автоматично створено: " + d.description());
        }
    }

    private static void showDroids() {
        if (pool.isEmpty()) {
            System.out.println("Немає дроїдів.");
            return;
        }
        for (int i = 0; i < pool.size(); i++)
            System.out.println(i + ": " + pool.get(i).description());
    }

    // ==================== Бої ====================
    private static void battleOneOnOneMenu() {
        if (pool.size() < 2) {
            System.out.println("Потрібно щонайменше 2 дроїди.");
            return;
        }
        showDroids();
        System.out.print("Індекс першого: ");
        int a = Integer.parseInt(sc.nextLine());
        System.out.print("Індекс другого: ");
        int b = Integer.parseInt(sc.nextLine());
        if (a < 0 || a >= pool.size() || b < 0 || b >= pool.size() || a == b) {
            System.out.println("❌ Невірні індекси.");
            return;
        }
        lastLog.clear();
        battleOneOnOne(pool.get(a), pool.get(b), lastLog);
    }

    private static void battleOneOnOne(Droid A, Droid B, List<String> log) {
        Droid a = Droid.createDroidByType(A.type, A.name);
        Droid b = Droid.createDroidByType(B.type, B.name);
        a.maxHealth = A.maxHealth; a.health = A.health; a.damage = A.damage;
        b.maxHealth = B.maxHealth; b.health = B.health; b.damage = B.damage;

        System.out.println("\nПочаток бою: " + a.description() + " vs " + b.description());
        log.add("Початок бою: " + a.description() + " vs " + b.description());
        int turn = 1;
        while (a.isAlive() && b.isAlive()) {
            log.add("--- Хід " + turn + " ---");
            System.out.println("\n--- Хід " + turn + " ---");
            if (turn % 2 == 1) {
                a.onTurnStart(List.of(a), List.of(b));
                int dmg = a.attack();
                b.receiveDamage(dmg);
                log.add(a.name + " атакує " + b.name + " на " + dmg + " HP (" +
                        b.health + "/" + b.maxHealth + ")");
                System.out.println(a.name + " атакує " + b.name + " на " + dmg + " HP (" +
                        b.health + "/" + b.maxHealth + ")");
            } else {
                b.onTurnStart(List.of(b), List.of(a));
                int dmg = b.attack();
                a.receiveDamage(dmg);
                log.add(b.name + " атакує " + a.name + " на " + dmg + " HP (" +
                        a.health + "/" + a.maxHealth + ")");
                System.out.println(b.name + " атакує " + a.name + " на " + dmg + " HP (" +
                        a.health + "/" + a.maxHealth + ")");
            }
            turn++;
        }

        String result = "\nКінець бою! ";
        if (a.isAlive() && !b.isAlive()) result += "Переможець: " + a.name;
        else if (b.isAlive() && !a.isAlive()) result += "Переможець: " + b.name;
        else result += "Нічия!";
        System.out.println(result);
        log.add(result);
    }

    // ==================== Збереження / відтворення ====================
    private static void saveBattleToFile() {
        if (lastLog.isEmpty()) {
            System.out.println("Немає проведеного бою для збереження.");
            return;
        }
        try {
            Files.write(Paths.get("battle_log.txt"), lastLog);
            System.out.println("Бій збережено у файл battle_log.txt");
        } catch (IOException e) {
            System.out.println("Помилка запису у файл: " + e.getMessage());
        }
    }

    private static void loadBattleFromFile() {
        try {
            List<String> lines = Files.readAllLines(Paths.get("battle_log.txt"));
            if (lines.isEmpty()) {
                System.out.println("Файл battle_log.txt порожній.");
                return;
            }
            System.out.println("\nВідтворення бою з файлу:");
            for (String line : lines) {
                System.out.println(line);
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
            }
        } catch (IOException e) {
            System.out.println("Не вдалося прочитати файл: " + e.getMessage());
        }
    }

    // ==================== Командні бої ====================
    private static void battleTeamVsTeamMenu() {
        if (pool.size() < 2) {
            System.out.println("Потрібно створити принаймні 2 дроїди!");
            return;
        }

        showDroids();
        System.out.println("Введіть індекси Команди A через пробіл (закінчіть -1): ");
        List<Droid> teamA = new ArrayList<>();
        while (true) {
            String token = sc.next();
            if (token.equals("-1")) break;
            try {
                int idx = Integer.parseInt(token);
                if (idx >= 0 && idx < pool.size()) teamA.add(pool.get(idx));
            } catch (NumberFormatException ignored) {}
        }

        System.out.println("Введіть індекси Команди B через пробіл (закінчіть -1): ");
        List<Droid> teamB = new ArrayList<>();
        while (true) {
            String token = sc.next();
            if (token.equals("-1")) break;
            try {
                int idx = Integer.parseInt(token);
                if (idx >= 0 && idx < pool.size()) teamB.add(pool.get(idx));
            } catch (NumberFormatException ignored) {}
        }
        sc.nextLine();

        if (teamA.isEmpty() || teamB.isEmpty()) {
            System.out.println("Кожна команда повинна мати хоча б одного дроїда!");
            return;
        }

        lastLog.clear();
        battleTeamVsTeam(teamA, teamB, lastLog);
    }

    private static void battleTeamVsTeam(List<Droid> teamAorig, List<Droid> teamBorig, List<String> log) {
        List<Droid> A = new ArrayList<>(), B = new ArrayList<>();
        for (Droid d : teamAorig) A.add(Droid.createDroidByType(d.type, d.name));
        for (Droid d : teamBorig) B.add(Droid.createDroidByType(d.type, d.name));

        int round = 1;
        while (true) {
            log.add("=== Раунд " + round + " ===");
            System.out.println("\n=== Раунд " + round + " ===");
            boolean aliveA = A.stream().anyMatch(Droid::isAlive);
            boolean aliveB = B.stream().anyMatch(Droid::isAlive);
            if (!aliveA || !aliveB) break;

            for (Droid d : A) {
                if (!d.isAlive()) continue;
                d.onTurnStart(A, B);
                Droid target = getRandomAlive(B);
                if (target == null) break;
                int dmg = d.attack();
                target.receiveDamage(dmg);
                String msg = d.name + " атакує " + target.name + " на " + dmg +
                        " HP (" + target.health + "/" + target.maxHealth + ")";
                System.out.println(msg);
                log.add(msg);
            }

            aliveA = A.stream().anyMatch(Droid::isAlive);
            aliveB = B.stream().anyMatch(Droid::isAlive);
            if (!aliveA || !aliveB) break;

            for (Droid d : B) {
                if (!d.isAlive()) continue;
                d.onTurnStart(B, A);
                Droid target = getRandomAlive(A);
                if (target == null) break;
                int dmg = d.attack();
                target.receiveDamage(dmg);
                String msg = d.name + " атакує " + target.name + " на " + dmg +
                        " HP (" + target.health + "/" + target.maxHealth + ")";
                System.out.println(msg);
                log.add(msg);
            }

            round++;
            if (round > 200) break;
        }

        long aliveA = A.stream().filter(Droid::isAlive).count();
        long aliveB = B.stream().filter(Droid::isAlive).count();

        String result = "\nКінець командного бою! ";
        if (aliveA > aliveB) result += "Перемогла Команда A!";
        else if (aliveB > aliveA) result += "Перемогла Команда B!";
        else result += "Нічия!";
        System.out.println(result);
        log.add(result);
    }

    private static Droid getRandomAlive(List<Droid> team) {
        List<Droid> alive = new ArrayList<>();
        for (Droid d : team) if (d.isAlive()) alive.add(d);
        if (alive.isEmpty()) return null;
        return alive.get(rng.nextInt(alive.size()));
    }
}