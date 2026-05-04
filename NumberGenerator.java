
public class NumberGenerator {
    private boolean[] used;
    private int count;
    
    public NumberGenerator() {
        used = new boolean[81];
        count = 0;
    }
    
    public int drawNumber() {
        int num;
        do {
            num = 1 + (int)(Math.random() * 80);
        } while (used[num]);
        
        used[num] = true;
        count++;
        return num;
    }
    
    public boolean hasDrawn(int num) {
        return used[num];
    }
    
    public int getCount() {
        return count;
    }
    
    public void reset() {
        used = new boolean[81];
        count = 0;
    }
}
