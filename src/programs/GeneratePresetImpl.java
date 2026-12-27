package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> sortedTemplates = new ArrayList<>(unitList);
        sortedTemplates.sort(
                Comparator.comparingDouble((Unit u) -> (double) u.getBaseAttack() / u.getCost())
                        .thenComparingDouble(u -> (double) u.getHealth() / u.getCost())
                        .reversed()
        );

        List<Unit> generatedUnits = new ArrayList<>();
        int remainingPoints = maxPoints;

        for (Unit template : sortedTemplates) {
            int count = 0;
            while (count < MAX_UNITS_PER_TYPE && remainingPoints >= template.getCost()) {
                count++;
                String unitName = template.getUnitType() + " " + count;
                Unit newUnit = new Unit(
                        unitName,
                        template.getUnitType(),
                        template.getHealth(),
                        template.getBaseAttack(),
                        template.getCost(),
                        template.getAttackType(),
                        template.getAttackBonuses(),
                        template.getDefenceBonuses(),
                        template.getxCoordinate(),
                        template.getyCoordinate()
                );
                generatedUnits.add(newUnit);
                remainingPoints -= template.getCost();
            }
        }

        Army army = new Army(generatedUnits);
        army.setPoints(maxPoints - remainingPoints);
        return army;
    }
}
