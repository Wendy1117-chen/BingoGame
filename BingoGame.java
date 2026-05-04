
import java.util.Scanner;

public class BingoGame {
    private Player[] players;
    private NumberGenerator generator;
    private int round;
    
    public BingoGame(int playerCount) {
        players = new Player[playerCount];
        for (int i = 0; i &lt; playerCount; i++) {
            players[i] = new Player("玩家" + (i + 1));
        }
        generator = new NumberGenerator();
        round = 0;
    }
    
    public void play() {
        System.out.println("═══════════════════════════════════════════════════");
        System.out.println("           Bingo游戏开始！");
        System.out.println("═══════════════════════════════════════════════════\n");
        
        boolean allBingo = false;
        while (!allBingo) {
            round++;
            int drawnNum = generator.drawNumber();
            System.out.println("【第" + round + "轮】系统抽取数字：" + drawnNum);
            
            for (Player player : players) {
                if (!player.hasBingo()) {
                    player.addDrawnNumber(drawnNum);
                    player.getCard().markNumber(drawnNum);
                    
                    if (player.hasBingo()) {
                        player.getCard().setBingoRound(round);
                        System.out.println("🎉 " + player.getName() + " 获得Bingo！");
                    }
                }
            }
            
            allBingo = true;
            for (Player player : players) {
                if (!player.hasBingo()) {
                    allBingo = false;
                    break;
                }
            }
            
            System.out.println();
        }
        
        printResults();
    }
    
    public void printResults() {
        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("                 游戏结果");
        System.out.println("═══════════════════════════════════════════════════\n");
        
        for (Player player : players) {
            System.out.println("【" + player.getName() + "】");
            System.out.println("状态：BINGO！");
            System.out.println("获得Bingo轮数：第" + player.getCard().getBingoRound() + "轮");
            
            System.out.print("抽取的数字序列：");
            int[] nums = player.getDrawnNumbers();
            for (int i = 0; i &lt; nums.length; i++) {
                System.out.print(nums[i]);
                if (i &lt; nums.length - 1) {
                    System.out.print(", ");
                }
            }
            System.out.println("\n");
            
            System.out.println("被覆盖的数字：");
            BingoCard card = player.getCard();
            int[][] numbers = card.getNumbers();
            boolean[][] covered = card.getCovered();
            
            System.out.print("  四角：");
            System.out.print(numbers[0][0] + ", " + numbers[0][4] + ", " + 
                           numbers[4][0] + ", " + numbers[4][4]);
            System.out.println();
            
            System.out.print("  中心：");
            for (int row = 1; row &lt;= 3; row++) {
                for (int col = 1; col &lt;= 3; col++) {
                    if (numbers[row][col] == 0) {
                        System.out.print("(Free)");
                    } else {
                        System.out.print(numbers[row][col]);
                    }
                    if (!(row == 3 &amp;&amp; col == 3)) {
                        System.out.print(", ");
                    }
                }
            }
            System.out.println("\n");
            
            System.out.println(player.getName() + "的卡片：");
            card.printCard();
            System.out.println();
        }
        
        System.out.println("═══════════════════════════════════════════════════");
        System.out.println("                 游戏结束");
        System.out.println("═══════════════════════════════════════════════════");
    }
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("请输入玩家数量：");
        int playerCount = scanner.nextInt();
        scanner.close();
        
        BingoGame game = new BingoGame(playerCount);
        game.play();
    }
}
