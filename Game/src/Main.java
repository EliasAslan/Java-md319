import java.util.Random;
import java.util.Scanner;
public class Main {
    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        //Objekte erstelle
        Spieler stev = new Spieler("Stev", 10, 2);
        Gegner zombi = new Gegner("Zombi", 10, 4);

        // Szenario 3: Kampf
        while (stev.istAmLeben() && zombi.istAmLeben()) {
            System.out.println(stev.lebensanzeige());
            System.out.println(zombi.lebensanzeige());
            System.out.println("Press Enter to attack!");
            input.nextLine();

            stev.attak(zombi);
            if (zombi.istAmLeben()) {
                zombi.attak(stev);
            }
        }

        // Ergebnis
        if (stev.istAmLeben()) {
            System.out.println("You defeated " + zombi.name + "!");
        } else {
            System.out.println("du bist tot.");
        }
        boolean amLeben = true;
        int leben = 3;
        int szenario = 1;

        while (amLeben) {


            //überpfüft ob tot




            //hir arbeitet Elias
            Random rand = new Random();

            System.out.println("Hello Warrior");
            System.out.println("are you doing good? (y/n) : ");
            String greeting = IO.readln();
            if (greeting.equals("y")) {
                System.out.println("thats nice to hear!");
            } else if (greeting.equals("n")) {
                System.out.println("sad to hear that 😢");
            } else {
                System.out.println("well anyways");
            }


            System.out.println("you are here to fight, so lets test your skills with the first enemy");
            while (amLeben) {
                String Lenbensanzeige = switch (leben) {
                    case 1 -> "|";
                    case 2 -> "||";
                    case 3 -> "|||";

                    default -> "worng";
                };
                System.out.println(Lenbensanzeige);
                int enemy = rand.nextInt(2) + 1;
                System.out.println("was willst du jetzt machen? (1 attacke, 2 quit)");
                String choice = input.nextLine();
                if (choice.equals("1")) {
                    System.out.println("you did 15 damage");
                }else if (choice.equals("2")) {
                    break;
                }
                if (enemy == 1) {
                    System.out.println("the enemy did 15 damage");
                    leben--;
                    System.out.println(Lenbensanzeige);
                } else if (enemy == 2) {
                    System.out.println("the enemy screams");
                }
                if (leben < 0) {
                    amLeben = false;
                    System.out.println("du bist tot.");
                }

            }
            System.out.println("holla");


        }
        */
    }
}