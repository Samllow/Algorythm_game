package programs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_PER_TYPE = 11;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> armyUnits = new ArrayList<>();
        if (unitList == null || unitList.isEmpty() || maxPoints <= 0) {
            return new Army(armyUnits);
        }

        // Сортировка типов: attack/cost (убыв.), затем health/cost (убыв.)
        List<Unit> sorted = new ArrayList<>(unitList);
        sorted.sort((a, b) -> {
            double aAtk = a.getBaseAttack() / (double) a.getCost();
            double bAtk = b.getBaseAttack() / (double) b.getCost();
            int cmp = Double.compare(bAtk, aAtk);
            if (cmp != 0) return cmp;

            double aHp = a.getHealth() / (double) a.getCost();
            double bHp = b.getHealth() / (double) b.getCost();
            return Double.compare(bHp, aHp);
        });

        Map<String, Integer> countByType = new HashMap<>();
        int remaining = maxPoints;

        for (Unit template : sorted) {
            String type = template.getUnitType();
            int already = countByType.getOrDefault(type, 0);

            // до 11 юнитов этого типа, пока хватает очков
            while (already < MAX_PER_TYPE && template.getCost() <= remaining) {
                armyUnits.add(template);          // без копирования и без координат
                remaining -= template.getCost();
                already++;
            }
            countByType.put(type, already);
        }

        Army army = new Army(armyUnits);
        army.setPoints(maxPoints - remaining);
        return army;
    }
}