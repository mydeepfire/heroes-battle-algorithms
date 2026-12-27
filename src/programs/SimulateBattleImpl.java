package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog; // Позволяет логировать. Использовать после каждой атаки юнита

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        while (hasAliveUnits(playerArmy) && hasAliveUnits(computerArmy)) {
            List<Unit> turnQueue = new ArrayList<>();
            addAliveUnits(playerArmy, turnQueue);
            addAliveUnits(computerArmy, turnQueue);

            turnQueue.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());

            for (Unit attacker : turnQueue) {
                if (!attacker.isAlive()) {
                    continue;
                }
                if (!hasAliveUnits(playerArmy) || !hasAliveUnits(computerArmy)) {
                    break;
                }

                Unit target = attacker.getProgram().attack();
                if (target != null && printBattleLog != null) {
                    printBattleLog.printBattleLog(attacker, target);
                }
            }
        }
    }

    private boolean hasAliveUnits(Army army) {
        if (army == null || army.getUnits() == null) {
            return false;
        }
        for (Unit unit : army.getUnits()) {
            if (unit != null && unit.isAlive()) {
                return true;
            }
        }
        return false;
    }

    private void addAliveUnits(Army army, List<Unit> destination) {
        if (army == null || army.getUnits() == null) {
            return;
        }
        for (Unit unit : army.getUnits()) {
            if (unit != null && unit.isAlive()) {
                destination.add(unit);
            }
        }
    }
}
