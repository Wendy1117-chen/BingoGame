import  java.util.Scanner;
public class StarTable {
    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        System.out.print("请输入：");
        int n = scanner.nextInt();
        for(int i = 1;i <= n;i++){
            for(int j =1;j<=n;j++){
                System.out.print(" * ");
            }

            System.out.println();
        }
        scanner.close();

    }
}
