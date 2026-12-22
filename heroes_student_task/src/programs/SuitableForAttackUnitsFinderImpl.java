package programs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();

        // unitsByRow — три столбца по x (для левой: 0,1,2; для правой: 24,25,26)
        // Строим карту: x -> (y -> живой юнит)
        Map<Integer, Map<Integer, Unit>> byXAndY = new HashMap<>();
        for (List<Unit> column : unitsByRow) {
            if (column == null) continue;
            for (Unit u : column) {
                if (u != null && u.isAlive()) {
                    byXAndY.computeIfAbsent(u.getxCoordinate(), k -> new HashMap<>())
                            .put(u.getyCoordinate(), u);
                }
            }
        }

        // Для каждого живого юнита проверяем, закрыт ли он соседом с нужной стороны
        for (Map<Integer, Unit> row : byXAndY.values()) {
            for (Unit u : row.values()) {
                int x = u.getxCoordinate();
                int y = u.getyCoordinate();

                if (isLeftArmyTarget) {
                    // Атакуем левую армию: юнит не закрыт, если СЛЕВА (x-1) нет юнита на той же y
                    Map<Integer, Unit> leftCol = byXAndY.get(x - 1);
                    if (leftCol == null || !leftCol.containsKey(y)) {
                        result.add(u);
                    }
                } else {
                    // Атакуем правую армию: юнит не закрыт, если СПРАВА (x+1) нет юнита на той же y
                    Map<Integer, Unit> rightCol = byXAndY.get(x + 1);
                    if (rightCol == null || !rightCol.containsKey(y)) {
                        result.add(u);
                    }
                }
            }
        }
        return result;
    }
}