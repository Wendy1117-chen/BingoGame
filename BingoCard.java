
public class BingoCard {
    private int[][] numbers;
    private boolean[][] marked;
    private boolean[][] covered;
    private int bingoRound;
    
    public BingoCard() {
        numbers = new int[5][5];
        marked = new boolean[5][5];
        covered = new boolean[5][5];
        bingoRound = -1;
        generateCard();
        markCoveredPositions();
    }
    
    private void generateCard() {
        for (int col = 0; col &lt; 5; col++) {
            int[] range = getColumnRange(col);
            int countNeeded = (col == 2) ? 4 : 5;
            boolean[] used = new boolean[17];
            
            for (int row = 0; row &lt; 5; row++) {
                if (col == 2 &amp;&amp; row == 2) {
                    numbers[row][col] = 0;
                    marked[row][col] = true;
                    covered[row][col] = true;
                    continue;
                }
                
                int num;
                do {
                    num = range[0] + (int)(Math.random() * (range[1] - range[0] + 1));
                } while (used[num - range[0]]);
                
                used[num - range[0]] = true;
                numbers[row][col] = num;
            }
        }
    }
    
    private int[] getColumnRange(int col) {
        switch (col) {
            case 0: return new int[]{1, 16};
            case 1: return new int[]{17, 32};
            case 2: return new int[]{33, 48};
            case 3: return new int[]{49, 64};
            case 4: return new int[]{65, 80};
            default: return new int[]{1, 16};
        }
    }
    
    private void markCoveredPositions() {
        covered[0][0] = true;
        covered[0][4] = true;
        covered[4][0] = true;
        covered[4][4] = true;
        
        for (int row = 1; row &lt;= 3; row++) {
            for (int col = 1; col &lt;= 3; col++) {
                covered[row][col] = true;
            }
        }
    }
    
    public boolean markNumber(int num) {
        for (int row = 0; row &lt; 5; row++) {
            for (int col = 0; col &lt; 5; col++) {
                if (numbers[row][col] == num &amp;&amp; covered[row][col]) {
                    marked[row][col] = true;
                    return true;
                }
            }
        }
        return false;
    }
    
    public boolean checkBingo() {
        for (int row = 0; row &lt; 5; row++) {
            for (int col = 0; col &lt; 5; col++) {
                if (covered[row][col] &amp;&amp; !marked[row][col]) {
                    return false;
                }
            }
        }
        return true;
    }
    
    public void setBingoRound(int round) {
        this.bingoRound = round;
    }
    
    public int getBingoRound() {
        return bingoRound;
    }
    
    public int[][] getNumbers() {
        return numbers;
    }
    
    public boolean[][] getCovered() {
        return covered;
    }
    
    public void printCard() {
        System.out.println("┌────┬────┬────┬────┬────┐");
        for (int row = 0; row &lt; 5; row++) {
            System.out.print("│");
            for (int col = 0; col &lt; 5; col++) {
                if (numbers[row][col] == 0) {
                    System.out.print(" ✓  │");
                } else if (covered[row][col] &amp;&amp; marked[row][col]) {
                    System.out.printf("[✓%2d]│", numbers[row][col]);
                } else if (covered[row][col]) {
                    System.out.printf("[%3d]│", numbers[row][col]);
                } else {
                    System.out.printf(" %3d │", numbers[row][col]);
                }
            }
            System.out.println();
            if (row &lt; 4) {
                System.out.println("├────┼────┼────┼────┼────┤");
            }
        }
        System.out.println("└────┴────┴────┴────┴────┘");
    }
}
