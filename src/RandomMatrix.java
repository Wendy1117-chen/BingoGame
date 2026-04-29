import java.util.Random;//生成随机数
import java.util.HashSet;//去重

public class RandomMatrix {
    public static void main(String[] args) {
        Random random = new Random();
        int [][] matrix = new int[5][5];
        for(int i =0;i<5;i++){
        HashSet<Integer> set = new HashSet<>();//在这一行中，新建一个集合，每一行一个集合，判断是否重复
            // 去重的使用方法  HashSet<数据类型>
        while (set.size() < 5) {//只要每行少于5个随机数就继续生成
            int num = random.nextInt(20) + 1;
            set.add(num);//加入新生成的随机数
        }
        int index = 0;
        for (int num : set) {
            matrix[i][index++] = num;
        }
    }
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                System.out.printf("%4d", matrix[i][j]);
            }
            System.out.println();
        }

    }
}