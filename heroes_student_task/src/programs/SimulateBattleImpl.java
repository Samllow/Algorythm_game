package programs;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

public class SimulateBattleImpl implements SimulateBattle {

    // Логгер боя. В библиотеке может быть готовая реализация — тогда заменить.
    // Порядок аргументов по заданию: printBattleLog(target, attackUnit)
    private final PrintBattleLog printBattleLog = (target, attacker) -> {
        if (attacker != null && target != null) {
            System.out.println(attacker.getName() + " attacks " + target.getName());
        }
    };

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        // --- ГЛАВНЫЙ ЦИКЛ БОЯ: пока в обеих армиях есть живые ---
        while (hasAlive(playerArmy) && hasAlive(computerArmy)) {

            // --- ОЧЕРЕДЬ ИГРОКА: живые юниты игрока, сортировка по убыванию атаки ---
            List<Unit> playerOrder = new ArrayList<>();
            for (Unit u : playerArmy.getUnits()) {
                if (u.isAlive()) playerOrder.add(u);
            }
            playerOrder.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());

            // Ходы игрока
            for (Unit u : playerOrder) {
                if (!u.isAlive()) continue;                 // погиб в этом раунде — пропускаем
                if (!hasAlive(computerArmy)) break;          // враг кончился — стоп

                Unit target = u.getProgram().attack();      // атака (путь, урон, возврат)
                if (target != null) {
                    printBattleLog.printBattleLog(target, u);    // лог: (цель, атакующий)
                }
            }
            if (!hasAlive(computerArmy)) break;              // компьютер побеждён

            // --- ОЧЕРЕДЬ КОМПЬЮТЕРА: живые юниты компьютера, сортировка по убыванию атаки ---
            List<Unit> computerOrder = new ArrayList<>();
            for (Unit u : computerArmy.getUnits()) {
                if (u.isAlive()) computerOrder.add(u);
            }
            computerOrder.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());

            // Ходы компьютера
            for (Unit u : computerOrder) {
                if (!u.isAlive()) continue;                 // погиб в этом раунде — пропускаем
                if (!hasAlive(playerArmy)) break;            // игрок кончился — стоп

                Unit target = u.getProgram().attack();
                if (target != null) {
                    printBattleLog.printBattleLog(target, u);
                }
            }
        }
    }

    // Проверка: есть ли в армии хотя бы один живой юнит
    private boolean hasAlive(Army army) {
        if (army == null || army.getUnits() == null) return false;
        return army.getUnits().stream().anyMatch(Unit::isAlive);
    }
}