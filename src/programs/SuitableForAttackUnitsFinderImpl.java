package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        Map<Integer, Unit> edgeUnitByY = new HashMap<>();

        for (List<Unit> column : unitsByRow) {
            if (column == null) {
                continue;
            }
            for (Unit unit : column) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }
                int y = unit.getyCoordinate();
                Unit currentEdge = edgeUnitByY.get(y);

                if (currentEdge == null) {
                    edgeUnitByY.put(y, unit);
                } else if (isLeftArmyTarget && unit.getxCoordinate() > currentEdge.getxCoordinate()) {
                    // Для левой армии ищем самого правого юнита в строке (максимальный x)
                    edgeUnitByY.put(y, unit);
                } else if (!isLeftArmyTarget && unit.getxCoordinate() < currentEdge.getxCoordinate()) {
                    // Для правой армии ищем самого левого юнита в строке (минимальный x)
                    edgeUnitByY.put(y, unit);
                }
            }
        }

        return new ArrayList<>(edgeUnitByY.values());
    }
}
