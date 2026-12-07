import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        Spieler spieler = new Spieler("Stev", 10, 2);
        Gegner gegner = new Gegner("Zombie", 10, 4);

        while (spieler.istAmLeben() && gegner.istAmLeben()) {
            System.out.println(spieler.lebensanzeige());
            System.out.println(gegner.lebensanzeige());
            System.out.println("Druecke Enter zum Angreifen.");
            input.nextLine();

            spieler.attack(gegner);

            if (gegner.istAmLeben()) {
                gegner.attack(spieler);
            }
        }

        if (spieler.istAmLeben()) {
            System.out.println("Du hast " + gegner.name + " besiegt!");
        } else {
            System.out.println("Du bist besiegt worden.");
        }
    }
}
