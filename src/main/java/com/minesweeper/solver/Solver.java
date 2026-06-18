package com.minesweeper.solver;

import com.minesweeper.core.Cell;

import java.util.*;

/**
 * 扫雷 AI 求解器 —— 五级策略 + 多轮迭代推理。
 * <p>
 * 算法流程:
 * <ol>
 *   <li>收集边界格(frontier): 未揭开且邻接已揭数字格的格子</li>
 *   <li>构建约束: 每个数字格产生 {cells, sum} 约束</li>
 *   <li>逻辑推理(循环直到不动点):
 *     <ul>
 *       <li>单约束极值: sum=0 → 全安全; sum=格数 → 全雷</li>
 *       <li>子集推理: A⊆B → B\A 有 sum(B)-sum(A) 雷</li>
 *     </ul>
 *   </li>
 *   <li>CSP 穷举(≤20格): 穷举 2^n 种分配，计算精确概率</li>
 *   <li>启发式概率(>20格): 按约束比例估算概率</li>
 *   <li>多轮循环: CSP 发现确定结果后触发新一轮逻辑推理</li>
 * </ol>
 * <p>
 * internalMines/internalSafe: 求解器内部已确定的雷/安全格，
 * 在后续迭代中参与约束构建，实现连锁推导。
 */
public class Solver {
    private final Cell[][] board;
    private final int rows;
    private final int cols;

    private final Set<String> internalMines = new HashSet<>();
    private final Set<String> internalSafe = new HashSet<>();

    private static final int[][] DIRS = {
        {-1,-1}, {-1,0}, {-1,1},
        { 0,-1},         { 0,1},
        { 1,-1}, { 1,0}, { 1,1}
    };

    public Solver(Cell[][] board, int rows, int cols) {
        this.board = board;
        this.rows = rows;
        this.cols = cols;
    }

    public SolveResult solve() {
        internalMines.clear();
        internalSafe.clear();

        List<SolveResult.Move> safeCells = new ArrayList<>();
        List<SolveResult.Move> mineCells = new ArrayList<>();
        Map<String, SolveResult.ProbabilityInfo> probabilities = new LinkedHashMap<>();

        for (int round = 0; round < 50; round++) {
            List<int[]> frontier = collectFrontier();
            if (frontier.isEmpty()) break;

            List<Constraint> constraints = buildConstraints(frontier);
            if (constraints.isEmpty()) break;

            List<SolveResult.Move> newSafe = new ArrayList<>();
            List<SolveResult.Move> newMines = new ArrayList<>();

            iterateReasoning(constraints, newSafe, newMines);

            if (newSafe.isEmpty() && newMines.isEmpty()) {
                runCSP(frontier, constraints, newSafe, newMines, probabilities);

                if (newSafe.isEmpty() && newMines.isEmpty()) break;

                for (SolveResult.Move m : newMines) internalMines.add(m.getR() + "," + m.getC());
                for (SolveResult.Move m : newSafe) internalSafe.add(m.getR() + "," + m.getC());
                safeCells.addAll(newSafe);
                mineCells.addAll(newMines);
            } else {
                for (SolveResult.Move m : newMines) internalMines.add(m.getR() + "," + m.getC());
                for (SolveResult.Move m : newSafe) internalSafe.add(m.getR() + "," + m.getC());
                safeCells.addAll(newSafe);
                mineCells.addAll(newMines);
            }
        }

        boolean stuck = safeCells.isEmpty() && mineCells.isEmpty();
        String msg;
        if (stuck) {
            msg = "逻辑推理无法确定下一步";
        } else {
            List<String> parts = new ArrayList<>();
            if (!safeCells.isEmpty()) parts.add("发现 " + safeCells.size() + " 个安全格");
            if (!mineCells.isEmpty()) parts.add("标记 " + mineCells.size() + " 个地雷");
            msg = String.join("，", parts);
        }
        return new SolveResult(safeCells, mineCells, probabilities, stuck, msg);
    }

    private List<int[]> collectFrontier() {
        Set<String> set = new HashSet<>();
        List<int[]> list = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = board[r][c];
                if (!cell.isRevealed() || cell.getAdjacentMines() == 0) continue;
                for (int[] n : neighbors(r, c)) {
                    Cell nb = board[n[0]][n[1]];
                    String key = n[0] + "," + n[1];
                    if (!nb.isRevealed() && !nb.isFlagged() && !nb.isQuestion()
                        && !internalMines.contains(key) && !internalSafe.contains(key)) {
                        if (set.add(key)) list.add(n);
                    }
                }
            }
        }
        return list;
    }

    private List<Constraint> buildConstraints(List<int[]> frontier) {
        Set<String> frontierSet = new HashSet<>();
        for (int[] f : frontier) frontierSet.add(f[0] + "," + f[1]);

        List<Constraint> constraints = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = board[r][c];
                if (!cell.isRevealed() || cell.getAdjacentMines() == 0) continue;

                List<String> hidden = new ArrayList<>();
                int flags = 0;
                for (int[] n : neighbors(r, c)) {
                    Cell nb = board[n[0]][n[1]];
                    String key = n[0] + "," + n[1];
                    if (nb.isFlagged() || internalMines.contains(key)) {
                        flags++;
                    } else if (!nb.isRevealed() && !nb.isQuestion()
                               && !internalSafe.contains(key)
                               && frontierSet.contains(key)) {
                        hidden.add(key);
                    }
                }
                if (hidden.isEmpty()) continue;

                int sum = cell.getAdjacentMines() - flags;
                if (sum < 0 || sum > hidden.size()) continue;
                constraints.add(new Constraint(new HashSet<>(hidden), sum));
            }
        }
        return constraints;
    }

    private void iterateReasoning(List<Constraint> constraints,
                                   List<SolveResult.Move> safeCells,
                                   List<SolveResult.Move> mineCells) {
        for (int iter = 0; iter < 50; iter++) {
            int oldLen = safeCells.size() + mineCells.size();

            applySingles(constraints, safeCells, mineCells);
            applySubsets(constraints, safeCells, mineCells);

            if (safeCells.size() + mineCells.size() == oldLen) break;

            for (SolveResult.Move m : mineCells) internalMines.add(m.getR() + "," + m.getC());
            for (SolveResult.Move m : safeCells) internalSafe.add(m.getR() + "," + m.getC());

            List<int[]> remaining = collectFrontier();
            constraints = buildConstraints(remaining);
            if (constraints.isEmpty()) break;
        }
    }

    private void applySingles(List<Constraint> constraints,
                               List<SolveResult.Move> safeCells,
                               List<SolveResult.Move> mineCells) {
        for (Constraint c : constraints) {
            String[] cells = c.getCells().toArray(new String[0]);
            if (c.getSum() == 0) {
                for (String key : cells) {
                    String[] parts = key.split(",");
                    int r = Integer.parseInt(parts[0]), col = Integer.parseInt(parts[1]);
                    if (!isSafe(r, col, safeCells) && !internalSafe.contains(key)) {
                        safeCells.add(new SolveResult.Move(r, col, "数字=0: 剩余安全"));
                    }
                }
            } else if (c.getSum() == cells.length) {
                for (String key : cells) {
                    String[] parts = key.split(",");
                    int r = Integer.parseInt(parts[0]), col = Integer.parseInt(parts[1]);
                    if (!isMine(r, col, mineCells) && !internalMines.contains(key)) {
                        mineCells.add(new SolveResult.Move(r, col, "未揭格数=雷数: 全标记"));
                    }
                }
            }
        }
    }

    private void applySubsets(List<Constraint> constraints,
                               List<SolveResult.Move> safeCells,
                               List<SolveResult.Move> mineCells) {
        List<Constraint> derived = new ArrayList<>();

        for (int i = 0; i < constraints.size(); i++) {
            for (int j = 0; j < constraints.size(); j++) {
                if (i == j) continue;
                Constraint A = constraints.get(i);
                Constraint B = constraints.get(j);

                if (!A.isSubsetOf(B)) continue;

                Set<String> diff = A.difference(B);
                if (diff.isEmpty()) continue;

                int diffSum = B.getSum() - A.getSum();
                if (diffSum < 0 || diffSum > diff.size()) continue;

                if (diffSum == 0) {
                    for (String key : diff) {
                        String[] parts = key.split(",");
                        int r = Integer.parseInt(parts[0]), col = Integer.parseInt(parts[1]);
                        if (!isSafe(r, col, safeCells) && !internalSafe.contains(key)) {
                            safeCells.add(new SolveResult.Move(r, col, "子集推理: A⊆B, B\\A 雷数=0"));
                        }
                    }
                } else if (diffSum == diff.size()) {
                    for (String key : diff) {
                        String[] parts = key.split(",");
                        int r = Integer.parseInt(parts[0]), col = Integer.parseInt(parts[1]);
                        if (!isMine(r, col, mineCells) && !internalMines.contains(key)) {
                            mineCells.add(new SolveResult.Move(r, col, "子集推理: A⊆B, B\\A 全是雷"));
                        }
                    }
                } else {
                    derived.add(new Constraint(diff, diffSum));
                }
            }
        }

        for (Constraint d : derived) {
            boolean dup = false;
            for (Constraint c : constraints) {
                if (c.getSum() != d.getSum() || c.getCells().size() != d.getCells().size()) continue;
                if (c.getCells().containsAll(d.getCells())) { dup = true; break; }
            }
            if (!dup) constraints.add(d);
        }
    }

    private void runCSP(List<int[]> frontier, List<Constraint> constraints,
                         List<SolveResult.Move> safeCells,
                         List<SolveResult.Move> mineCells,
                         Map<String, SolveResult.ProbabilityInfo> probabilities) {
        Set<String> resolved = new HashSet<>();
        for (SolveResult.Move m : safeCells) resolved.add(m.getR() + "," + m.getC());
        for (SolveResult.Move m : mineCells) resolved.add(m.getR() + "," + m.getC());

        List<int[]> remaining = new ArrayList<>();
        for (int[] f : frontier) {
            if (!resolved.contains(f[0] + "," + f[1])) remaining.add(f);
        }
        if (remaining.isEmpty()) return;

        List<Component> components = splitComponents(remaining, constraints);

        for (Component comp : components) {
            if (comp.cells.isEmpty()) continue;

            List<Constraint> compCons = new ArrayList<>();
            for (Constraint c : constraints) {
                for (String cell : c.getCells()) {
                    if (comp.cellSet.contains(cell)) { compCons.add(c); break; }
                }
            }

            if (comp.cells.size() <= 20) {
                enumerateComponent(comp.cells, compCons, safeCells, mineCells, probabilities);
            } else {
                heuristicProbability(comp, compCons, probabilities);
            }
        }
    }

    private void enumerateComponent(List<String> cellKeys, List<Constraint> constraints,
                                     List<SolveResult.Move> safeCells,
                                     List<SolveResult.Move> mineCells,
                                     Map<String, SolveResult.ProbabilityInfo> probabilities) {
        int n = cellKeys.size();
        if (n == 0 || n > 20) return;
        int total = 1 << n;

        Map<String, Integer> idxMap = new HashMap<>();
        for (int i = 0; i < n; i++) idxMap.put(cellKeys.get(i), i);

        List<CompiledConstraint> compiled = new ArrayList<>();
        for (Constraint c : constraints) {
            List<Integer> indices = new ArrayList<>();
            for (String cell : c.getCells()) {
                Integer idx = idxMap.get(cell);
                if (idx != null) indices.add(idx);
            }
            if (!indices.isEmpty()) compiled.add(new CompiledConstraint(indices, c.getSum()));
        }
        if (compiled.isEmpty()) return;

        int[] mineCount = new int[n];
        int validTotal = 0;

        for (int mask = 0; mask < total; mask++) {
            boolean ok = true;
            for (CompiledConstraint cc : compiled) {
                int cnt = 0;
                for (int idx : cc.indices) {
                    if ((mask & (1 << idx)) != 0) cnt++;
                }
                if (cnt != cc.sum) { ok = false; break; }
            }
            if (!ok) continue;
            validTotal++;
            for (int i = 0; i < n; i++) {
                if ((mask & (1 << i)) != 0) mineCount[i]++;
            }
        }

        if (validTotal == 0) return;

        for (int i = 0; i < n; i++) {
            String key = cellKeys.get(i);
            double prob = (double) mineCount[i] / validTotal;
            probabilities.put(key, new SolveResult.ProbabilityInfo(prob, validTotal, mineCount[i]));

            String[] parts = key.split(",");
            int r = Integer.parseInt(parts[0]), c = Integer.parseInt(parts[1]);
            if (prob == 0 && !isSafe(r, c, safeCells) && !internalSafe.contains(key)) {
                safeCells.add(new SolveResult.Move(r, c, "CSP: 0% 概率 (" + validTotal + " 方案全安全)"));
            } else if (prob == 1 && !isMine(r, c, mineCells) && !internalMines.contains(key)) {
                mineCells.add(new SolveResult.Move(r, c, "CSP: 100% 概率 (" + validTotal + " 方案全是雷)"));
            }
        }
    }

    private void heuristicProbability(Component comp, List<Constraint> constraints,
                                       Map<String, SolveResult.ProbabilityInfo> probabilities) {
        Map<String, double[]> scores = new HashMap<>();
        for (String key : comp.cells) scores.put(key, new double[]{0, 0});

        for (Constraint c : constraints) {
            List<String> relevant = new ArrayList<>();
            for (String k : c.getCells()) {
                if (comp.cellSet.contains(k)) relevant.add(k);
            }
            if (relevant.isEmpty()) continue;
            double perCell = (double) c.getSum() / relevant.size();
            for (String k : relevant) {
                double[] s = scores.get(k);
                if (s != null) { s[0] += perCell; s[1]++; }
            }
        }
        for (String key : comp.cells) {
            double[] s = scores.get(key);
            if (s != null && s[1] > 0) {
                double prob = Math.min(1, Math.max(0, s[0] / s[1]));
                probabilities.put(key, new SolveResult.ProbabilityInfo(prob, 0, 0));
            }
        }
    }

    private List<Component> splitComponents(List<int[]> frontierCells, List<Constraint> constraints) {
        Map<String, Set<String>> adj = new HashMap<>();
        for (int[] f : frontierCells) {
            adj.put(f[0] + "," + f[1], new HashSet<>());
        }
        for (Constraint c : constraints) {
            List<String> cells = new ArrayList<>(c.getCells());
            for (int i = 0; i < cells.size(); i++) {
                for (int j = i + 1; j < cells.size(); j++) {
                    Set<String> a1 = adj.get(cells.get(i));
                    Set<String> a2 = adj.get(cells.get(j));
                    if (a1 != null && a2 != null) {
                        a1.add(cells.get(j));
                        a2.add(cells.get(i));
                    }
                }
            }
        }

        Set<String> visited = new HashSet<>();
        List<Component> comps = new ArrayList<>();
        for (int[] f : frontierCells) {
            String key = f[0] + "," + f[1];
            if (visited.contains(key)) continue;
            List<String> group = new ArrayList<>();
            Queue<String> queue = new LinkedList<>();
            queue.add(key);
            visited.add(key);
            while (!queue.isEmpty()) {
                String cur = queue.poll();
                group.add(cur);
                Set<String> nbs = adj.get(cur);
                if (nbs != null) {
                    for (String nb : nbs) {
                        if (visited.add(nb)) queue.add(nb);
                    }
                }
            }
            comps.add(new Component(group, new HashSet<>(group)));
        }
        return comps;
    }

    private int[][] neighbors(int r, int c) {
        List<int[]> result = new ArrayList<>();
        for (int[] d : DIRS) {
            int nr = r + d[0], nc = c + d[1];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) result.add(new int[]{nr, nc});
        }
        return result.toArray(new int[0][]);
    }

    private boolean isSafe(int r, int c, List<SolveResult.Move> safeCells) {
        for (SolveResult.Move m : safeCells) {
            if (m.getR() == r && m.getC() == c) return true;
        }
        return false;
    }

    private boolean isMine(int r, int c, List<SolveResult.Move> mineCells) {
        for (SolveResult.Move m : mineCells) {
            if (m.getR() == r && m.getC() == c) return true;
        }
        return false;
    }

    private static class CompiledConstraint {
        final List<Integer> indices;
        final int sum;
        CompiledConstraint(List<Integer> indices, int sum) {
            this.indices = indices;
            this.sum = sum;
        }
    }

    private static class Component {
        final List<String> cells;
        final Set<String> cellSet;
        Component(List<String> cells, Set<String> cellSet) {
            this.cells = cells;
            this.cellSet = cellSet;
        }
    }
}
