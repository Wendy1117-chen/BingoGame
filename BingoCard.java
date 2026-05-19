import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BingoCard {
    private static final int SIZE = 5;
    private static final int TOTAL_COVERED_NUMBERS = 12;

    private final int[][] numbers;
    private final boolean[][] revealed;
    private final boolean[][] covered;

    public BingoCard() {
        numbers = new int[SIZE][SIZE];
        revealed = new boolean[SIZE][SIZE];
        covered = new boolean[SIZE][SIZE];
        generateCard();
        initializeCoveredPositions();
    }

    private void generateCard() {
        for (int col = 0; col < SIZE; col++) {
            List<Integer> columnNumbers = new ArrayList<>();
            int start = col * 16 + 1;
            int end = start + 15;

            for (int value = start; value <= end; value++) {
                columnNumbers.add(value);
            }

            Collections.shuffle(columnNumbers);

            for (int row = 0; row < SIZE; row++) {
                if (row == 2 && col == 2) {
                    numbers[row][col] = 0;
                } else {
                    numbers[row][col] = columnNumbers.remove(0);
                }
            }
        }
    }

    private void initializeCoveredPositions() {
        cover(0, 0);
        cover(0, 4);
        cover(4, 0);
        cover(4, 4);

        for (int row = 1; row <= 3; row++) {
            for (int col = 1; col <= 3; col++) {
                if (row == 2 && col == 2) {
                    continue;
                }
                cover(row, col);
            }
        }
    }

    private void cover(int row, int col) {
        covered[row][col] = true;
        revealed[row][col] = false;
    }

    public boolean revealNumber(int guess) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (covered[row][col] && !revealed[row][col] && numbers[row][col] == guess) {
                    revealed[row][col] = true;
                    return true;
                }
            }
        }
        return false;
    }

    public boolean hasBingo() {
        return getRemainingCoveredCount() == 0;
    }

    public int getTotalCoveredCount() {
        return TOTAL_COVERED_NUMBERS;
    }

    public int getRevealedCoveredCount() {
        int count = 0;
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (covered[row][col] && revealed[row][col]) {
                    count++;
                }
            }
        }
        return count;
    }

    public int getRemainingCoveredCount() {
        return TOTAL_COVERED_NUMBERS - getRevealedCoveredCount();
    }

    public void printMaskedCard() {
        printCard(false);
    }

    public void printFullCard() {
        printCard(true);
    }

    public List<String> renderCardLines(boolean revealAllCoveredNumbers) {
        List<String> lines = new ArrayList<>();
        lines.add("+----+----+----+----+----+");
        lines.add("| B  | I  | N  | G  | O  |");
        lines.add("+----+----+----+----+----+");
        for (int row = 0; row < SIZE; row++) {
            StringBuilder builder = new StringBuilder("|");
            for (int col = 0; col < SIZE; col++) {
                builder.append(formatCell(row, col, revealAllCoveredNumbers));
            }
            lines.add(builder.toString());
            lines.add("+----+----+----+----+----+");
        }
        return lines;
    }

    private void printCard(boolean revealAllCoveredNumbers) {
        for (String line : renderCardLines(revealAllCoveredNumbers)) {
            System.out.println(line);
        }
    }

    private String formatCell(int row, int col, boolean revealAllCoveredNumbers) {
        if (row == 2 && col == 2) {
            return String.format(" %-2s |", "FR");
        }

        if (covered[row][col] && !revealed[row][col] && !revealAllCoveredNumbers) {
            return String.format(" %-2s |", "xx");
        }

        return String.format(" %2d |", numbers[row][col]);
    }

    public String getCornerNumbers() {
        return numbers[0][0] + ", " + numbers[0][4] + ", " + numbers[4][0] + ", " + numbers[4][4];
    }

    public String getCenterAreaNumbers() {
        StringBuilder builder = new StringBuilder();
        for (int row = 1; row <= 3; row++) {
            for (int col = 1; col <= 3; col++) {
                if (builder.length() > 0) {
                    builder.append(", ");
                }
                if (row == 2 && col == 2) {
                    builder.append("FR");
                } else {
                    builder.append(numbers[row][col]);
                }
            }
        }
        return builder.toString();
    }
}
