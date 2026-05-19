import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class BingoGame {
    private static final String[] CHINESE_DIGITS = {
            "零", "一", "二", "三", "四", "五", "六", "七", "八", "九"
    };
    private static final String[] CODE_NAMES = {
            "赤焰", "霜刃", "流光", "惊雷", "夜航",
            "苍穹", "破晓", "星轨", "玄策", "孤隼"
    };
    private static final String[] TERMINAL_TAGS = {
            "ALPHA", "BETA", "GAMMA", "DELTA", "SIGMA",
            "OMEGA", "NOVA", "VECTOR", "ORBIT", "PHANTOM"
    };
    private static final String[] STYLE_LABELS = {
            "速攻型", "分析型", "均衡型", "压制型", "潜伏型",
            "侦察型", "追击型", "控制型", "稳健型", "爆发型"
    };
    private static final int SCREEN_WIDTH = 70;
    private static final int CARD_BLOCK_WIDTH = 38;
    private static final int CARD_BLOCK_GAP = 6;
    private static final int CARDS_PER_ROW = 2;
    private static final int WRAP_WIDTH = 72;

    private final Player[] players;
    private final Scanner scanner;
    private int round;

    public BingoGame(int playerCount, Scanner scanner) {
        players = new Player[playerCount];
        this.scanner = scanner;
        for (int i = 0; i < playerCount; i++) {
            players[i] = new Player(
                    toChineseNumber(i + 1) + "号玩家",
                    CODE_NAMES[i % CODE_NAMES.length],
                    TERMINAL_TAGS[i % TERMINAL_TAGS.length] + "-" + String.format("%02d", i + 1),
                    STYLE_LABELS[i % STYLE_LABELS.length]
            );
        }
        round = 0;
    }

    public void play() {
        printBanner("BINGO 游戏终端");
        printSystemLine("游戏开始……");
        printSystemLine("玩家人数：" + players.length);
        printSystemLine("正在为每一名玩家发牌……");
        printSystemLine("发牌完毕，每名玩家请查看自己的牌。");
        System.out.println();

        printLegend();
        printPlayerProfiles();
        printStatusPanel();
        printCardsWall(false);
        pauseForRound("按回车键开始第一回合...");

        int bingoCount = 0;
        while (bingoCount < players.length) {
            round++;
            List<String> roundLogs = new ArrayList<>();
            List<String> hitEvents = new ArrayList<>();
            List<Player> bingoThisRound = new ArrayList<>();

            for (Player player : players) {
                if (player.hasBingo()) {
                    continue;
                }

                int guess = player.guessNumber();
                boolean hit = player.getCard().revealNumber(guess);
                roundLogs.add(buildRoundLog(player, guess, hit));

                if (hit) {
                    hitEvents.add(buildHitEvent(player, guess));
                }

                if (player.getCard().hasBingo()) {
                    player.recordBingo(round);
                    bingoCount++;
                    bingoThisRound.add(player);
                }
            }

            printRoundHeader(round);
            printRoundLogs(roundLogs);
            if (!hitEvents.isEmpty()) {
                printHitEvents(hitEvents);
            }
            if (!bingoThisRound.isEmpty()) {
                printBingoAnnouncements(bingoThisRound);
            }
            printStatusPanel();
            printCardsWall(false);
            if (bingoCount < players.length) {
                pauseForRound("按回车键进入下一回合...");
            } else {
                pauseForRound("按回车键查看最终结算...");
            }
        }

        printFinalResults();
    }

    private String buildRoundLog(Player player, int guess, boolean hit) {
        return "[行动] " + player.getName()
                + " 猜测 " + guess
                + " -> " + (hit ? "命中" : "未命中")
                + " | 进度 " + player.getProgressLabel()
                + " | 剩余 " + player.getRemainingCount();
    }

    private String buildHitEvent(Player player, int guess) {
        return "[翻牌] " + player.getName()
                + " 成功翻开暗格数字 " + guess
                + "，当前命中 " + player.getProgressLabel()
                + "，还剩 " + player.getRemainingCount() + " 格。";
    }

    private void printLegend() {
        printSectionTitle("显示说明");
        System.out.println("[说明] xx = 仍被覆盖的数字 | FR = 中心空格 | 数字 = 已显示");
        System.out.println();
    }

    private void printPlayerProfiles() {
        printSectionTitle("玩家档案");
        for (int i = 0; i < players.length; i++) {
            Player player = players[i];
            System.out.println("[" + player.getTerminalTag() + "] " + player.getName());
            System.out.println("  身份档案：" + player.getProfileSummary());
            System.out.println("  档案编号：P" + String.format("%02d", i + 1));
        }
        System.out.println();
    }

    private void printRoundHeader(int currentRound) {
        printBanner("第" + toChineseNumber(currentRound) + "回合");
    }

    private void printRoundLogs(List<String> roundLogs) {
        printSectionTitle("回合记录");
        for (String log : roundLogs) {
            System.out.println("  " + log);
        }
        System.out.println();
    }

    private void printHitEvents(List<String> hitEvents) {
        printSectionTitle("本回合命中播报");
        for (String event : hitEvents) {
            System.out.println("  " + event);
        }
        System.out.println();
    }

    private void printBingoAnnouncements(List<Player> bingoPlayers) {
        printCelebrationBanner("BINGO 诞生");
        for (Player player : bingoPlayers) {
            System.out.println("[恭喜] " + player.getName() + " 在第" + toChineseNumber(player.getBingoRound()) + "回合完成全部暗格翻开。");
            System.out.println("        总猜测次数：" + player.getGuessCount() + " 次");
            printWrappedList("        Bingo 前猜测序列：", player.getGuessedNumbersAsString(), "          ");
        }
        System.out.println();
    }

    private void printStatusPanel() {
        printSectionTitle("状态面板");
        for (Player player : players) {
            System.out.println(buildStatusLine(player));
        }
        System.out.println();
    }

    private void printCardsWall(boolean revealAllCoveredNumbers) {
        printSectionTitle(revealAllCoveredNumbers ? "完整牌面总览" : "当前牌面总览");

        for (int start = 0; start < players.length; start += CARDS_PER_ROW) {
            int end = Math.min(start + CARDS_PER_ROW, players.length);
            List<List<String>> blocks = new ArrayList<>();

            for (int i = start; i < end; i++) {
                blocks.add(buildCardBlock(players[i], revealAllCoveredNumbers));
            }

            int lineCount = blocks.get(0).size();
            for (int lineIndex = 0; lineIndex < lineCount; lineIndex++) {
                StringBuilder row = new StringBuilder();
                for (int blockIndex = 0; blockIndex < blocks.size(); blockIndex++) {
                    if (blockIndex > 0) {
                        row.append(repeat(' ', CARD_BLOCK_GAP));
                    }
                    row.append(padRight(blocks.get(blockIndex).get(lineIndex), CARD_BLOCK_WIDTH));
                }
                System.out.println(row);
            }
            System.out.println();
        }
    }

    private List<String> buildCardBlock(Player player, boolean revealAllCoveredNumbers) {
        List<String> block = new ArrayList<>();
        block.add("[" + player.getTerminalTag() + "] " + player.getName());
        block.add("代号: " + player.getCodeName() + "  风格: " + player.getStyleLabel());
        block.add("状态: " + player.getStatusLabel()
                + "  命中: " + player.getProgressLabel()
                + "  剩余: " + player.getRemainingCount());
        block.addAll(player.getCard().renderCardLines(revealAllCoveredNumbers));
        return block;
    }

    private String buildStatusLine(Player player) {
        return "[" + player.getName() + "] "
                + "代号: " + player.getCodeName()
                + " | "
                + "状态: " + player.getStatusLabel()
                + " | 已猜中: " + player.getProgressLabel()
                + " | 剩余暗格: " + player.getRemainingCount()
                + " | 猜测次数: " + player.getGuessCount();
    }

    private void printFinalResults() {
        printBanner("游戏结束");
        printRankingBoard();
        printSectionTitle("最终结果");

        for (Player player : players) {
            System.out.println("[" + player.getName() + "]");
            System.out.println("  终端编号：" + player.getTerminalTag());
            System.out.println("  玩家档案：" + player.getProfileSummary());
            System.out.println("  BINGO回合：第" + toChineseNumber(player.getBingoRound()) + "回合");
            System.out.println("  命中进度：" + player.getProgressLabel());
            System.out.println("  命中率：" + String.format("%.2f", player.getHitRate()) + "%");
            System.out.println("  四角位置：" + player.getCard().getCornerNumbers());
            System.out.println("  中心区域：" + player.getCard().getCenterAreaNumbers());
            printWrappedList("  猜测序列：", player.getGuessedNumbersAsString(), "    ");
            System.out.println();
        }

        printStatusPanel();
        printCardsWall(true);
    }

    private void printRankingBoard() {
        printSectionTitle("最终排名");
        Player[] ranking = players.clone();
        Arrays.sort(ranking, Comparator
                .comparingInt(Player::getBingoRound)
                .thenComparingInt(Player::getGuessCount)
                .thenComparing(Player::getName));

        int displayRank = 0;
        int previousRound = -1;
        int previousGuessCount = -1;

        for (int i = 0; i < ranking.length; i++) {
            Player player = ranking[i];
            if (player.getBingoRound() != previousRound || player.getGuessCount() != previousGuessCount) {
                displayRank = i + 1;
            }

            System.out.println("第" + displayRank + "名 | "
                    + player.getName()
                    + " | 完成回合: 第" + toChineseNumber(player.getBingoRound()) + "回合"
                    + " | 猜测次数: " + player.getGuessCount()
                    + " | 命中率: " + String.format("%.2f", player.getHitRate()) + "%");

            previousRound = player.getBingoRound();
            previousGuessCount = player.getGuessCount();
        }
        System.out.println();
    }

    private static void printRulesScreen() {
        printBanner("游戏规则");
        printSectionTitle("基本结构");
        System.out.println("1. 每名玩家拥有一张 5x5 的 Bingo 卡牌。");
        System.out.println("2. 第一列数字范围是 1~16，第二列是 17~32，依此类推直到 65~80。");
        System.out.println("3. 中心位置是 FR，表示 Free 空格，不需要猜。");
        System.out.println();

        printSectionTitle("覆盖区域");
        System.out.println("1. 被覆盖的目标一共 13 个位置。");
        System.out.println("2. 其中真正需要猜中的数字有 12 个：四个角 + 中间 3x3 区域里除中心外的 8 个位置。");
        System.out.println("3. 程序初始显示时，未翻开的目标数字会用 xx 代替。");
        System.out.println();

        printSectionTitle("回合流程");
        System.out.println("1. 每一回合中，仍未 BINGO 的玩家按顺序各自猜一个 1~80 的数字。");
        System.out.println("2. 每名玩家的猜测序列互相独立，且同一名玩家不会重复猜同一个数字。");
        System.out.println("3. 如果猜中的数字正好位于自己卡牌的覆盖区域，就会被翻开。");
        System.out.println("4. 某位玩家翻开全部 12 个目标数字后，立刻达成 BINGO，并退出后续回合。");
        System.out.println();

        printSectionTitle("结算内容");
        System.out.println("1. 程序会显示每回合的行动记录、命中播报和状态面板。");
        System.out.println("2. 当所有玩家都 BINGO 后，会输出最终排名、每位玩家的猜测序列和完整卡牌。");
        System.out.println();

        printSectionTitle("演示模式");
        System.out.println("1. 发牌结束后，程序会暂停，等待按回车键开始第一回合。");
        System.out.println("2. 每一回合展示结束后，程序都会暂停，方便课堂展示和讲解。");
        System.out.println("3. 每位玩家都会拥有独立代号、终端编号和风格标签。");
        System.out.println();
    }

    private static void runMenu(Scanner scanner) {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readMenuChoice(scanner);

            switch (choice) {
                case 1:
                    int playerCount = promptForPositiveInt(scanner, "请输入玩家人数：");
                    System.out.println();
                    BingoGame game = new BingoGame(playerCount, scanner);
                    game.play();
                    waitForEnter(scanner, "按回车键返回主菜单...");
                    break;
                case 2:
                    printRulesScreen();
                    waitForEnter(scanner, "按回车键返回主菜单...");
                    break;
                case 3:
                    printBanner("感谢使用 BINGO 游戏终端");
                    running = false;
                    break;
                default:
                    break;
            }
        }
    }

    private static void printMainMenu() {
        printBanner("BINGO 游戏终端");
        printSectionTitle("主菜单");
        System.out.println("1. 开始游戏");
        System.out.println("2. 查看规则");
        System.out.println("3. 退出系统");
        System.out.println();
    }

    private static int readMenuChoice(Scanner scanner) {
        while (true) {
            System.out.print("请选择功能编号：");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            if ("1".equals(input) || "2".equals(input) || "3".equals(input)) {
                return Integer.parseInt(input);
            }

            System.out.println("菜单编号无效，请输入 1、2 或 3。");
        }
    }

    private static int promptForPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                int value = Integer.parseInt(input);
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }

            System.out.println("玩家人数必须是正整数。");
        }
    }

    private static void waitForEnter(Scanner scanner, String prompt) {
        System.out.print(prompt);
        scanner.nextLine();
        System.out.println();
    }

    private void pauseForRound(String prompt) {
        printSectionTitle("演示节奏控制");
        System.out.print(prompt);
        scanner.nextLine();
        System.out.println();
    }

    private void printWrappedList(String label, String content, String indent) {
        System.out.println(label);

        String[] parts = content.split(", ");
        StringBuilder line = new StringBuilder(indent);
        for (int i = 0; i < parts.length; i++) {
            String token = parts[i];
            if (i < parts.length - 1) {
                token += ", ";
            }

            if (line.length() + token.length() > WRAP_WIDTH && line.length() > indent.length()) {
                System.out.println(line);
                line = new StringBuilder(indent);
            }
            line.append(token);
        }

        if (line.length() > indent.length()) {
            System.out.println(line);
        } else if ("无".equals(content)) {
            System.out.println(indent + content);
        }
    }

    private static void printBanner(String title) {
        String border = repeat('=', SCREEN_WIDTH);
        System.out.println(border);
        System.out.println(centerText(title, SCREEN_WIDTH));
        System.out.println(border);
    }

    private static void printCelebrationBanner(String title) {
        String border = repeat('*', SCREEN_WIDTH);
        System.out.println(border);
        System.out.println(centerText(title, SCREEN_WIDTH));
        System.out.println(border);
    }

    private static void printSectionTitle(String title) {
        String side = repeat('-', 22);
        System.out.println(side + " " + title + " " + side);
    }

    private static void printSystemLine(String text) {
        System.out.println("[系统] " + text);
    }

    private static String centerText(String text, int width) {
        int textWidth = getDisplayWidth(text);
        if (textWidth >= width) {
            return text;
        }
        int totalPadding = width - textWidth;
        int leftPadding = totalPadding / 2;
        int rightPadding = totalPadding - leftPadding;
        return repeat(' ', leftPadding) + text + repeat(' ', rightPadding);
    }

    private static String padRight(String text, int width) {
        int textWidth = getDisplayWidth(text);
        if (textWidth >= width) {
            return text;
        }
        return text + repeat(' ', width - textWidth);
    }

    private static String repeat(char character, int count) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    private static int getDisplayWidth(String text) {
        int width = 0;
        for (int i = 0; i < text.length(); i++) {
            width += isWideCharacter(text.charAt(i)) ? 2 : 1;
        }
        return width;
    }

    private static boolean isWideCharacter(char ch) {
        Character.UnicodeBlock block = Character.UnicodeBlock.of(ch);
        return block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                || block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A
                || block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_B
                || block == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION
                || block == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS
                || block == Character.UnicodeBlock.HANGUL_SYLLABLES
                || block == Character.UnicodeBlock.HANGUL_JAMO
                || block == Character.UnicodeBlock.HIRAGANA
                || block == Character.UnicodeBlock.KATAKANA;
    }

    private static String toChineseNumber(int number) {
        if (number < 0) {
            return String.valueOf(number);
        }
        if (number < 10) {
            return CHINESE_DIGITS[number];
        }
        if (number < 20) {
            return number == 10 ? "十" : "十" + CHINESE_DIGITS[number % 10];
        }
        if (number < 100) {
            int tens = number / 10;
            int ones = number % 10;
            return CHINESE_DIGITS[tens] + "十" + (ones == 0 ? "" : CHINESE_DIGITS[ones]);
        }
        if (number < 1000) {
            int hundreds = number / 100;
            int remainder = number % 100;
            if (remainder == 0) {
                return CHINESE_DIGITS[hundreds] + "百";
            }
            if (remainder < 10) {
                return CHINESE_DIGITS[hundreds] + "百零" + CHINESE_DIGITS[remainder];
            }
            return CHINESE_DIGITS[hundreds] + "百" + toChineseNumber(remainder);
        }
        return String.valueOf(number);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        runMenu(scanner);
        scanner.close();
    }
}
