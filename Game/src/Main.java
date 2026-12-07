public class Main {
    public static void main(String[] args) {

        //Objekte erstelle
        Spieler stev = new Spieler("Stev", 10, 3);
        Gegner zombi = new Gegner("Zombi", 10, 2);

        // Szenario 3: Kampf
        while (stev.istAmLeben() && zombi.istAmLeben()) {
            System.out.println(stev.lebensanzeige());
            System.out.println(zombi.lebensanzeige());
            System.out.println("Press Enter to attack!");
            IO.readln();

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


        /*









        System.out.println(spieler);



        boolean amLeben = true;
        int leben = 10;
        int szenario = 1;

        while (amLeben) {


            //überpfüft ob tot
            String Lenbensanzeige = switch (leben) {
                case 1 -> "|";
                case 2 -> "||";
                case 3 -> "|||";
                case 4 -> "||||";
                case 5 -> "|||||";
                case 6 -> "||||||";
                case 7 -> "|||||||";
                case 8 -> "||||||||";
                case 9 -> "|||||||||";
                case 10 -> "|||||||||||";
                default -> "worng";
            };
            System.out.println(Lenbensanzeige);
            if (leben <= 0) {
                amLeben = false;
                System.out.println("du bist tot.");
            }


            if (szenario == 1) {
                //hir arbeitet Elias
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
                szenario++;
            }
            if (szenario == 2) {
                System.out.println("welcome to the arena of colossal. Brave warrion, we ask you to entertain those gloryous nobles with you strategetic fighting abilitys. ");
                szenario++;
            }
            if (szenario == 3){
                System.out.println("pleac stop now");
            }

        }
        */
    }
}