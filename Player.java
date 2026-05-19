import java.util.ArrayList;
import java.util.List;

public class Player {
    private final String name;
    private final String codeName;
    private final String terminalTag;
    private final String styleLabel;
    private final BingoCard card;
    private final NumberGenerator generator;
    private final List<Integer> guessedNumbers;
    private boolean bingo;
    private int bingoRound;

    public Player(String name, String codeName, String terminalTag, String styleLabel) {
        this.name = name;
        this.codeName = codeName;
        this.terminalTag = terminalTag;
        this.styleLabel = styleLabel;
        this.card = new BingoCard();
        this.generator = new NumberGenerator();
        this.guessedNumbers = new ArrayList<>();
        this.bingo = false;
        this.bingoRound = -1;
    }

    public String getName() {
        return name;
    }

    public String getCodeName() {
        return codeName;
    }

    public String getTerminalTag() {
        return terminalTag;
    }

    public String getStyleLabel() {
        return styleLabel;
    }

    public BingoCard getCard() {
        return card;
    }

    public boolean hasBingo() {
        return bingo;
    }

    public int getBingoRound() {
        return bingoRound;
    }

    public int guessNumber() {
        int guess = generator.drawNumber();
        guessedNumbers.add(guess);
        return guess;
    }

    public void recordBingo(int round) {
        bingo = true;
        bingoRound = round;
    }

    public int getGuessCount() {
        return guessedNumbers.size();
    }

    public int getHitCount() {
        return card.getRevealedCoveredCount();
    }

    public int getRemainingCount() {
        return card.getRemainingCoveredCount();
    }

    public int getTargetCount() {
        return card.getTotalCoveredCount();
    }

    public String getStatusLabel() {
        return bingo ? "已BINGO" : "进行中";
    }

    public String getProgressLabel() {
        return getHitCount() + "/" + getTargetCount();
    }

    public String getProfileSummary() {
        return "代号 " + codeName + " | 终端 " + terminalTag + " | 风格 " + styleLabel;
    }

    public double getHitRate() {
        if (getGuessCount() == 0) {
            return 0.0;
        }
        return getHitCount() * 100.0 / getGuessCount();
    }

    public String getGuessedNumbersAsString() {
        if (guessedNumbers.isEmpty()) {
            return "无";
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < guessedNumbers.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(guessedNumbers.get(i));
        }
        return builder.toString();
    }
}
