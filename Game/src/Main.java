import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        Spieler player = new Spieler("Stev", 10, 2);
        Gegner enemy = new Gegner("Zombie", 10, 4);

        while (player.istAmLeben() && enemy.istAmLeben()) {
            System.out.println(player.lebensanzeige());
            System.out.println(enemy.lebensanzeige());
            System.out.println("Press Enter to attack!");
            input.nextLine();

            player.attack(enemy);
            if (enemy.istAmLeben()) {
                enemy.attack(player);
            }
        }

        if (player.istAmLeben()) {
            System.out.println("You defeated " + enemy.name + "!");
        } else {
            System.out.println("You were defeated.");
        }
    }
}
