public class Spieler {
    public String name;
    public int leben;
    public int schaden;

    public Spieler(String name, int leben, int schaden) {
        this.name = name;
        this.leben = leben;
        this.schaden = schaden;
    }

    public void attack(Gegner ziel) {
        ziel.leben = ziel.leben - schaden;
        System.out.println(name + " greift an und macht " + schaden + " Schaden.");
    }

    public boolean istAmLeben() {
        return leben > 0;
    }

    public String lebensanzeige() {
        return name + ": " + leben + " Leben";
    }
}
