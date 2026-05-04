
public class Player {
    private String name;
    private BingoCard card;
    private int[] drawnNumbers;
    private int drawnCount;
    
    public Player(String name) {
        this.name = name;
        this.card = new BingoCard();
        this.drawnNumbers = new int[80];
        this.drawnCount = 0;
    }
    
    public String getName() {
        return name;
    }
    
    public BingoCard getCard() {
        return card;
    }
    
    public void addDrawnNumber(int num) {
        if (drawnCount &lt; 80) {
            drawnNumbers[drawnCount++] = num;
        }
    }
    
    public int[] getDrawnNumbers() {
        int[] result = new int[drawnCount];
        for (int i = 0; i &lt; drawnCount; i++) {
            result[i] = drawnNumbers[i];
        }
        return result;
    }
    
    public boolean hasBingo() {
        return card.checkBingo();
    }
}
