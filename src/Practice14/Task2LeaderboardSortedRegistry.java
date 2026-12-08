package Practice14;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

public class Task2LeaderboardSortedRegistry {

    private final Map<String, Integer> playerScores = new HashMap<>();

    private final NavigableMap<Integer, String> rankedPlayers =
            new TreeMap<>(Collections.reverseOrder());

    public void registerOrUpdatePlayer(String nickname, int newScore) {

        if (nickname == null || nickname.isEmpty()) {
            throw new IllegalArgumentException("Некоректний нікнейм");
        }

        if (playerScores.containsKey(nickname)) {
            int oldScore = playerScores.get(nickname);
            rankedPlayers.remove(oldScore);
        }

        playerScores.put(nickname, newScore);
        rankedPlayers.put(newScore, nickname);
    }

    public int getScore(String nickname) {
        return playerScores.getOrDefault(nickname, -1);
    }

    public void printTopPlayers(int limit) {

        int place = 1;

        for (Map.Entry<Integer, String> entry : rankedPlayers.entrySet()) {

            if (place > limit) {
                break;
            }

            System.out.println(
                    "#" + place + " | "
                            + entry.getValue()
                            + " - "
                            + entry.getKey()
                            + " балів"
            );

            place++;
        }
    }

    public Map<Integer, String> getPlayersInScoreRange(int maxScore, int minScore) {

        return new TreeMap<>(
                rankedPlayers.subMap(maxScore, true, minScore, true)
        );
    }

    public Map<String, Integer> getScoresSnapshot() {
        return new HashMap<>(playerScores);
    }

    public NavigableMap<Integer, String> getRankedPlayers() {
        return rankedPlayers;
    }

    public static void main(String[] args) {

        Task2LeaderboardSortedRegistry registry =
                new Task2LeaderboardSortedRegistry();

        System.out.println("=============== РЕЙТИНГОВА ТАБЛИЦЯ ГРАВЦІВ (HASHMAP + TREEMAP) ===============");

        System.out.println();
        System.out.println("[1. РЕЄСТРАЦІЯ 6 ГРАВЦІВ ТА ОНОВЛЕННЯ РАХУНКУ]:");

        registry.registerOrUpdatePlayer("CyberWolf", 1450);
        registry.registerOrUpdatePlayer("NovaStar", 2100);
        registry.registerOrUpdatePlayer("ByteNinja", 1820);
        registry.registerOrUpdatePlayer("PixelQueen", 2480);
        registry.registerOrUpdatePlayer("ShadowFox", 1290);
        registry.registerOrUpdatePlayer("IronByte", 1960);

        System.out.println("Додано 6 гравців у HashMap та TreeMap");

        registry.registerOrUpdatePlayer("ByteNinja", 2220);

        System.out.println("Оновлено рахунок гравця 'ByteNinja': 1820 -> 2220 (старий ключ видалено з TreeMap)");

        System.out.println();
        System.out.println("[2. МИТТЄВИЙ ПОШУК БАЛІВ ЗА НІКНЕЙМОМ (HASHMAP, O(1))]:");

        System.out.println("Бали гравця 'NovaStar': "
                + registry.getScore("NovaStar"));

        System.out.println("Бали гравця 'GhostPlayer': "
                + registry.getScore("GhostPlayer")
                + " (гравця не знайдено)");

        System.out.println();
        System.out.println("[3. ВІДСОРТОВАНИЙ РЕЙТИНГ ТА НАВІГАЦІЯ (TREEMAP, O(log n))]:");

        System.out.println("Повний рейтинг за спаданням (6 гравців):");

        int place = 1;

        for (Map.Entry<Integer, String> entry :
                registry.getRankedPlayers().entrySet()) {

            System.out.println(
                    "#" + place + " | "
                            + entry.getValue()
                            + " - "
                            + entry.getKey()
                            + " балів"
            );

            place++;
        }

        System.out.println();

        System.out.println("Лідер турніру (firstEntry): "
                + registry.getRankedPlayers().firstEntry().getValue()
                + " ("
                + registry.getRankedPlayers().firstEntry().getKey()
                + ")");

        System.out.println("Останнє місце (lastEntry): "
                + registry.getRankedPlayers().lastEntry().getValue()
                + " ("
                + registry.getRankedPlayers().lastEntry().getKey()
                + ")");

        System.out.println();

        Map<Integer, String> range =
                registry.getPlayersInScoreRange(2300, 1800);

        System.out.println("ТОП-3 гравців:");

        int count = 0;

        System.out.print("[");

        for (Map.Entry<Integer, String> entry :
                registry.getRankedPlayers().entrySet()) {

            if (count == 3) {
                break;
            }

            System.out.print(
                    entry.getValue()
                            + "="
                            + entry.getKey()
            );

            count++;

            if (count < 3) {
                System.out.print(", ");
            }
        }

        System.out.println("]");

        System.out.println(
                "Діапазон балів [2300 .. 1800] (subMap): "
                        + range
                        + " (" + range.size() + " гравці)"
        );

        System.out.println();
        System.out.println("[4. ПЕРЕВІРКА NULL-КЛЮЧА В TREEMAP ТА ЗАХИСНОЇ КОПІЇ]:");

        try {

            registry.getRankedPlayers().put(null, "Test");

        } catch (NullPointerException e) {

            System.out.println(
                    "Спроба treeMap.put(null, Test) перехоплена -> NullPointerException!"
            );
        }

        Map<String, Integer> snapshot =
                registry.getScoresSnapshot();

        System.out.println(
                "Спроба злому через getScoresSnapshot().put(HACKER, 99999)..."
        );

        snapshot.put("HACKER", 99999);

        System.out.println(
                "Чи з'явився 'HACKER' у реєстрі? getScore(HACKER) = "
                        + registry.getScore("HACKER")
        );

        System.out.println(
                "Реальний розмір реєстру: "
                        + registry.getScoresSnapshot().size()
        );

        System.out.println("(Захисна копія працює!)");

        System.out.println();
        System.out.println("===========================================================================");
    }
}


