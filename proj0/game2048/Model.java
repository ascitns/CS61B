package game2048;

import java.util.Formatter;
import java.util.Observable;


/** 2048 游戏的状态。
 *  @author TODO: 在此填写你的姓名
 */
public class Model extends Observable {
    /** 棋盘的当前内容。 */
    private Board board;
    /** 当前分数。 */
    private int score;
    /** 到目前为止的最高分数。游戏结束时更新。 */
    private int maxScore;
    /** 当且仅当游戏结束时为 true。 */
    private boolean gameOver;

    /* 坐标系统：棋盘的列 C、行 R（其中第 0 行、第 0 列
     * 对应棋盘的左下角）对应 board.tile(c, r)。
     * 注意！其工作方式类似于 (x, y) 坐标。
     */

    /** 最大棋子数值。 */
    public static final int MAX_PIECE = 2048;

    /** 创建一个新的 2048 游戏，棋盘大小为 SIZE，无棋子，
     *  分数为 0。 */
    public Model(int size) {
        board = new Board(size);
        score = maxScore = 0;
        gameOver = false;
    }

    /** 创建一个新的 2048 游戏，其中 RAWVALUES 包含每个格子的数值
     * （若为空则为 0）。VALUES 按 (row, col) 索引，其中 (0, 0)
     * 对应左下角。用于测试目的。 */
    public Model(int[][] rawValues, int score, int maxScore, boolean gameOver) {
        int size = rawValues.length;
        board = new Board(rawValues, score);
        this.score = score;
        this.maxScore = maxScore;
        this.gameOver = gameOver;
    }

    /** 返回 (COL, ROW) 处的当前 Tile，其中 0 <= ROW < size()，
     *  0 <= COL < size()。如果该位置没有棋子则返回 null。
     *  用于测试，应被弃用并移除。
     *  */
    public Tile tile(int col, int row) {
        return board.tile(col, row);
    }

    /** 返回棋盘每条边的格子数。
     *  用于测试，应被弃用并移除。 */
    public int size() {
        return board.size();
    }

    /** 当且仅当游戏结束时返回 true（没有可用移动，或者
     *  棋盘上存在值为 2048 的棋子）。 */
    public boolean gameOver() {
        checkGameOver();
        if (gameOver) {
            maxScore = Math.max(score, maxScore);
        }
        return gameOver;
    }

    /** 返回当前分数。 */
    public int score() {
        return score;
    }

    /** 返回当前的最高游戏分数（在游戏结束时更新）。 */
    public int maxScore() {
        return maxScore;
    }

    /** 清空棋盘并重置分数。 */
    public void clear() {
        score = 0;
        gameOver = false;
        board.clear();
        setChanged();
    }

    /** 将 TILE 添加到棋盘上。该位置当前必须没有 Tile。 */
    public void addTile(Tile tile) {
        board.addTile(tile);
        checkGameOver();
        setChanged();
    }

    /** 将棋盘向 SIDE 方向倾斜。当且仅当棋盘发生变化时返回 true。
     *
     * 1. 如果两个 Tile 对象在运动方向上相邻且具有相同的值，
     *    它们会合并为一个值为原来两倍的 Tile，
     *    并且该新值会被添加到 score 实例变量中。
     * 2. 一次倾斜中，由合并产生的棋子不会再次合并。
     *    因此每次移动中，每个棋子最多只会参与一次合并（也可能为零次）。
     * 3. 当运动方向上三个相邻的棋子具有相同的值时，
     *    运动方向上的前两个棋子会合并，而最后面的棋子不会合并。
     * */
    public boolean tilt(Side side) {
        boolean changed = false;
        board.setViewingPerspective(side);
        int size = board.size();
        for (int c = 0; c < size; c++) {
            int head = size - 1;
            int tail = size - 2;
            while (tail >= 0) {
                Tile headTile = board.tile(c, head);
                Tile tailTile = board.tile(c, tail);

                if (headTile == null && tailTile != null) {
                    board.move(c, head, tailTile);
                    changed = true;
                    tail--;
                } else if (headTile == null && tailTile == null) {
                    tail--;
                } else if (headTile != null && tailTile == null) {
                    tail--;
                } else if (headTile.value() == tailTile.value()) {
                    board.move(c, head, tailTile);
                    score += 2 * headTile.value();
                    changed = true;
                    head--;
                    tail--;
                } else if (head - tail == 1) {
                    head--;
                    tail--;
                } else {
                    head--;
                }
            }
        }

        board.setViewingPerspective(Side.NORTH);
        checkGameOver();
        if (changed) {
            setChanged();
        }
        return changed;
    }

    /** 检查游戏是否结束，并相应地设置 gameOver 变量。
     */
    private void checkGameOver() {
        gameOver = checkGameOver(board);
    }

    /** 判断游戏是否结束。 */
    private static boolean checkGameOver(Board b) {
        return maxTileExists(b) || !atLeastOneMoveExists(b);
    }

    /** 如果棋盘上至少有一个空格则返回 true。
     *  空格以 null 形式存储。
     * */
    public static boolean emptySpaceExists(Board b) {
        int len = b.size();
        for (int i = 0; i < len; i++) {
            for (int j = 0; j < len; j++) {
                if(b.tile(i,j)==null)return true;
            }
        }
        return false;
    }

    /**
     * 如果有任何棋子的值等于最大有效值，则返回 true。
     * 最大有效值由 MAX_PIECE 给出。注意，
     * 给定一个 Tile 对象 t，可以通过 t.value() 获取其值。
     */
    public static boolean maxTileExists(Board b) {
        int len = b.size();
        for (int i = 0; i < len; i++) {
            for (int j = 0; j < len; j++) {
                if(b.tile(i,j)!=null){
                    int x =b.tile(i,j).value();
                    if(x == MAX_PIECE)return true;
                }
            }
        }
        return false;
    }

    /**
     * 如果棋盘上存在任何有效移动，则返回 true。
     * 存在有效移动有两种情况：
     * 1. 棋盘上至少有一个空格。
     * 2. 存在两个相邻且值相同的棋子。
     */
    public static boolean atLeastOneMoveExists(Board b) {
        int len = b.size();
        for (int i = 0; i < len; i++) {
            for (int j = 0; j < len; j++) {
                if (b.tile(i, j) == null) return true;
            }
        }
        for (int i = 0; i < len; i++) {
            for (int j = 0; j < len; j++) {
                int val = b.tile(i, j).value();
                if (i < len - 1 && val == b.tile(i + 1, j).value()) return true;
                if (j < len - 1 && val == b.tile(i, j + 1).value()) return true;
            }
        }
        return false;
    }


    @Override
     /** 将 model 作为字符串返回，用于调试。 */
    public String toString() {
        Formatter out = new Formatter();
        out.format("%n[%n");
        for (int row = size() - 1; row >= 0; row -= 1) {
            for (int col = 0; col < size(); col += 1) {
                if (tile(col, row) == null) {
                    out.format("|    ");
                } else {
                    out.format("|%4d", tile(col, row).value());
                }
            }
            out.format("|%n");
        }
        String over = gameOver() ? "over" : "not over";
        out.format("] %d (max: %d) (game is %s) %n", score(), maxScore(), over);
        return out.toString();
    }

    @Override
    /** 返回两个 model 是否相等。 */
    public boolean equals(Object o) {
        if (o == null) {
            return false;
        } else if (getClass() != o.getClass()) {
            return false;
        } else {
            return toString().equals(o.toString());
        }
    }

    @Override
    /** 返回 Model 字符串的哈希码。 */
    public int hashCode() {
        return toString().hashCode();
    }
}
