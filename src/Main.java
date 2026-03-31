import presentation.MainMenu;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        new MainMenu().run(sc);
        sc.close();
    }
}
