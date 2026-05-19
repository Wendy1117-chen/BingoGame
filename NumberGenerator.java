import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NumberGenerator {
    private final List<Integer> numbers;
    private int index;

    public NumberGenerator() {
        numbers = new ArrayList<>();
        reset();
    }

    public int drawNumber() {
        if (!hasNext()) {
            throw new IllegalStateException("No more numbers available.");
        }
        return numbers.get(index++);
    }

    public boolean hasNext() {
        return index < numbers.size();
    }

    public int getCount() {
        return index;
    }

    public void reset() {
        numbers.clear();
        for (int number = 1; number <= 80; number++) {
            numbers.add(number);
        }
        Collections.shuffle(numbers);
        index = 0;
    }
}
