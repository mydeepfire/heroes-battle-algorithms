package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.EdgeDistance;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int[][] DIRECTIONS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null) {
            return Collections.emptyList();
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        if (!isValid(startX, startY) || !isValid(targetX, targetY)) {
            return Collections.emptyList();
        }

        if (startX == targetX && startY == targetY) {
            return Collections.singletonList(new Edge(startX, startY));
        }

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        if (existingUnitList != null) {
            for (Unit unit : existingUnitList) {
                if (unit != null && unit.isAlive() && unit != attackUnit && unit != targetUnit) {
                    int ux = unit.getxCoordinate();
                    int uy = unit.getyCoordinate();
                    if (isValid(ux, uy)) {
                        blocked[ux][uy] = true;
                    }
                }
            }
        }

        int[][] gScore = new int[WIDTH][HEIGHT];
        for (int[] row : gScore) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        gScore[startX][startY] = 0;

        Edge[][] parent = new Edge[WIDTH][HEIGHT];
        boolean[][] closed = new boolean[WIDTH][HEIGHT];

        PriorityQueue<EdgeDistance> openSet = new PriorityQueue<>(
                Comparator.comparingInt(EdgeDistance::getDistance)
        );
        openSet.add(new EdgeDistance(startX, startY, heuristic(startX, startY, targetX, targetY)));

        while (!openSet.isEmpty()) {
            EdgeDistance current = openSet.poll();
            int cx = current.getX();
            int cy = current.getY();

            if (cx == targetX && cy == targetY) {
                return reconstructPath(parent, startX, startY, targetX, targetY);
            }

            if (closed[cx][cy]) {
                continue;
            }
            closed[cx][cy] = true;

            for (int[] dir : DIRECTIONS) {
                int nx = cx + dir[0];
                int ny = cy + dir[1];

                if (!isValid(nx, ny) || blocked[nx][ny] || closed[nx][ny]) {
                    continue;
                }

                int tentativeG = gScore[cx][cy] + 1;
                if (tentativeG < gScore[nx][ny]) {
                    gScore[nx][ny] = tentativeG;
                    parent[nx][ny] = new Edge(cx, cy);
                    int fScore = tentativeG + heuristic(nx, ny, targetX, targetY);
                    openSet.add(new EdgeDistance(nx, ny, fScore));
                }
            }
        }

        return Collections.emptyList();
    }

    private boolean isValid(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private int heuristic(int x1, int y1, int x2, int y2) {
        return Math.max(Math.abs(x1 - x2), Math.abs(y1 - y2));
    }

    private List<Edge> reconstructPath(Edge[][] parent, int startX, int startY, int targetX, int targetY) {
        LinkedList<Edge> path = new LinkedList<>();
        int currX = targetX;
        int currY = targetY;

        while (currX != startX || currY != startY) {
            path.addFirst(new Edge(currX, currY));
            Edge prev = parent[currX][currY];
            if (prev == null) {
                return Collections.emptyList();
            }
            currX = prev.getX();
            currY = prev.getY();
        }
        path.addFirst(new Edge(startX, startY));
        return path;
    }
}
