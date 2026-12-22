package programs;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    // 8 направлений (включая диагонали)
    private static final int[][] DIRS = {
            {1,0},{-1,0},{0,1},{0,-1},
            {1,1},{1,-1},{-1,1},{-1,-1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null) return Collections.emptyList();

        int sx = attackUnit.getxCoordinate(), sy = attackUnit.getyCoordinate();
        int tx = targetUnit.getxCoordinate(), ty = targetUnit.getyCoordinate();

        // Занятые клетки: живые юниты, кроме атакующего и цели
        Set<Long> blocked = new HashSet<>();
        if (existingUnitList != null) {
            for (Unit u : existingUnitList) {
                if (u == null || !u.isAlive()) continue;
                if (u == attackUnit || u == targetUnit) continue;
                blocked.add(key(u.getxCoordinate(), u.getyCoordinate()));
            }
        }

        // BFS
        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        int[][] prevX = new int[WIDTH][HEIGHT];
        int[][] prevY = new int[WIDTH][HEIGHT];
        for (int[] row : prevX) Arrays.fill(row, -1);
        for (int[] row : prevY) Arrays.fill(row, -1);

        Queue<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{sx, sy});
        visited[sx][sy] = true;

        boolean found = false;
        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int cx = cur[0], cy = cur[1];
            if (cx == tx && cy == ty) { found = true; break; }

            for (int[] d : DIRS) {
                int nx = cx + d[0], ny = cy + d[1];
                if (nx < 0 || nx >= WIDTH || ny < 0 || ny >= HEIGHT) continue;
                if (visited[nx][ny]) continue;
                if (blocked.contains(key(nx, ny)) && !(nx == tx && ny == ty)) continue;

                visited[nx][ny] = true;
                prevX[nx][ny] = cx;
                prevY[nx][ny] = cy;
                queue.add(new int[]{nx, ny});
            }
        }

        if (!found) return Collections.emptyList();

        // Восстанавливаем путь, ВКЛЮЧАЯ стартовую клетку
        LinkedList<Edge> path = new LinkedList<>();
        int cx = tx, cy = ty;
        while (true) {
            path.addFirst(new Edge(cx, cy));
            if (cx == sx && cy == sy) break;
            int px = prevX[cx][cy];
            int py = prevY[cx][cy];
            if (px == -1) return Collections.emptyList();
            cx = px;
            cy = py;
        }
        return path;
    }

    private long key(int x, int y) {
        return ((long) x << 32) | (y & 0xffffffffL);
    }
}