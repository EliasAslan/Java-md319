public class Spieler {

    //Attributes (Zustand)
    public String name;
    public int leben;
    public int attakDameg;

    //Constructors (übergabe)
    public Spieler(String name, int leben, int attakDameg) {
        this.name = name;
        this.leben = leben;
        this.attakDameg = attakDameg;
    }

    //Methoden (Verhalten)
    public void attak(Gegner ziel) {
        ziel.leben -= attakDameg;
        System.out.println(name + " hits " + ziel.name + " for " + attakDameg + " damage!");
    }

    public boolean istAmLeben() {
        return leben > 0;
    }

    public String lebensanzeige() {
        return name + ": " + "|".repeat(Math.max(leben, 0));
    }
}