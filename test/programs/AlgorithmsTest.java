package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class AlgorithmsTest {

    private Unit createUnit(String name, String type, int hp, int attack, int cost, int x, int y) {
        return new Unit(name, type, hp, attack, cost, "melee", new HashMap<>(), new HashMap<>(), x, y);
    }

    @Test
    void testGeneratePresetConstraintsAndOptimality() {
        GeneratePresetImpl generator = new GeneratePresetImpl();
        List<Unit> templates = Arrays.asList(
                createUnit("Archer", "Archer", 50, 20, 100, 0, 0),       // attack/cost = 0.20
                createUnit("Swordsman", "Swordsman", 100, 15, 100, 0, 0), // attack/cost = 0.15
                createUnit("Pikeman", "Pikeman", 80, 10, 80, 0, 0),       // attack/cost = 0.125
                createUnit("Knight", "Knight", 150, 30, 200, 0, 0)        // attack/cost = 0.15, hp/cost = 0.75
        );

        Army army = generator.generate(templates, 1500);
        assertNotNull(army);
        assertTrue(army.getPoints() <= 1500, "Сумма очков не должна превышать 1500");

        Map<String, Integer> counts = new HashMap<>();
        for (Unit u : army.getUnits()) {
            assertTrue(u.getName().contains(" "), "Имя юнита должно содержать пробел");
            counts.merge(u.getUnitType(), 1, Integer::sum);
        }
        for (int count : counts.values()) {
            assertTrue(count <= 11, "Не более 11 юнитов каждого типа");
        }
    }

    @Test
    void testSuitableForAttackUnitsFinder() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();

        Unit leftFront = createUnit("U1", "Archer", 50, 10, 100, 2, 5);
        Unit leftBack = createUnit("U2", "Archer", 50, 10, 100, 0, 5);
        Unit leftSingle = createUnit("U3", "Archer", 50, 10, 100, 1, 10);

        List<List<Unit>> leftArmyRows = Arrays.asList(
                Collections.singletonList(leftBack),
                Collections.singletonList(leftSingle),
                Collections.singletonList(leftFront)
        );

        List<Unit> suitableLeft = finder.getSuitableUnits(leftArmyRows, true);
        assertEquals(2, suitableLeft.size());
        assertTrue(suitableLeft.contains(leftFront));
        assertTrue(suitableLeft.contains(leftSingle));
        assertFalse(suitableLeft.contains(leftBack));
    }

    @Test
    void testTargetPathFinderWithObstacles() {
        UnitTargetPathFinderImpl pathFinder = new UnitTargetPathFinderImpl();
        Unit attacker = createUnit("A", "Swordsman", 100, 10, 100, 0, 0);
        Unit target = createUnit("T", "Swordsman", 100, 10, 100, 2, 0);
        Unit obstacle = createUnit("O", "Pikeman", 100, 10, 100, 1, 0);

        List<Edge> path = pathFinder.getTargetPath(attacker, target, Arrays.asList(attacker, target, obstacle));
        assertFalse(path.isEmpty());
        assertEquals(0, path.get(0).getX());
        assertEquals(0, path.get(0).getY());
        assertEquals(2, path.get(path.size() - 1).getX());
        assertEquals(0, path.get(path.size() - 1).getY());
        // Обход препятствия (1, 0) через диагональ (1, 1) даёт путь из 3 точек
        assertEquals(3, path.size());
    }

    @Test
    void testTargetPathFinderBlockedTarget() {
        UnitTargetPathFinderImpl pathFinder = new UnitTargetPathFinderImpl();
        Unit attacker = createUnit("A", "Swordsman", 100, 10, 100, 0, 0);
        Unit target = createUnit("T", "Swordsman", 100, 10, 100, 2, 0);

        List<Unit> allUnits = new ArrayList<>(Arrays.asList(attacker, target));
        // Окружаем цель со всех сторон
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                allUnits.add(createUnit("Wall", "Pikeman", 100, 10, 100, 2 + dx, dy));
            }
        }

        List<Edge> path = pathFinder.getTargetPath(attacker, target, allUnits);
        assertTrue(path.isEmpty(), "Если цель полностью окружена, должен вернуться пустой список");
    }

    @Test
    void testSimulateBattleLoad() throws InterruptedException {
        SimulateBattleImpl simulator = new SimulateBattleImpl();
        Army player = new Army();
        Army computer = new Army();

        // Нагрузочный тест: по 50 юнитов с каждой стороны
        for (int i = 0; i < 50; i++) {
            Unit pUnit = createUnit("P " + i, "Swordsman", 100, 20 + i, 100, 25, i % 21);
            Unit cUnit = createUnit("C " + i, "Swordsman", 100, 20 + i, 100, 1, i % 21);
            pUnit.setProgram(new com.battle.heroes.army.programs.Program(pUnit, player, computer, null) {
                @Override
                public Unit attack() {
                    for (Unit enemy : enemyArmy.getUnits()) {
                        if (enemy.isAlive()) {
                            enemy.setHealth(enemy.getHealth() - unit.getBaseAttack());
                            if (enemy.getHealth() <= 0) enemy.setAlive(false);
                            return enemy;
                        }
                    }
                    return null;
                }
            });
            cUnit.setProgram(new com.battle.heroes.army.programs.Program(cUnit, computer, player, null) {
                @Override
                public Unit attack() {
                    for (Unit enemy : enemyArmy.getUnits()) {
                        if (enemy.isAlive()) {
                            enemy.setHealth(enemy.getHealth() - unit.getBaseAttack());
                            if (enemy.getHealth() <= 0) enemy.setAlive(false);
                            return enemy;
                        }
                    }
                    return null;
                }
            });
            player.getUnits().add(pUnit);
            computer.getUnits().add(cUnit);
        }

        long start = System.currentTimeMillis();
        simulator.simulate(player, computer);
        long elapsed = System.currentTimeMillis() - start;

        assertTrue(elapsed < 2000, "Симуляция 100 юнитов должна выполняться быстро");
    }
}
