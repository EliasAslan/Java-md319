import java.util.Random;

public class Gegner {
    public final String name;
    public int leben, schaden;
    public final int maxLeben;
    public final int belohnung, typ;
    private int aktion;

    public Gegner(String name, int leben, int schaden, int belohnung, int typ) {
        this.name = name; this.leben = leben; this.maxLeben = leben; this.schaden = schaden;
        this.belohnung = belohnung; this.typ = typ;
    }
    public void naechsteAktion(Random random) {
        aktion = random.nextInt(typ == 0 ? 2 : 3);
        if (typ == 3 && leben < 21) aktion = 2;
    }
    public String ansage() {
        if (aktion == 0) return "Der Gegner holt zu einem normalen Angriff aus.";
        if (aktion == 1) return "Achtung: Ein schneller Angriff! Ausweichen ist besonders wirksam.";
        return "Gefahr: Ein schwerer Angriff! Blocken reduziert den Schaden stark.";
    }
    public int attack(Spieler ziel, boolean ausgewichen, Random random) {
        if (ausgewichen) { ziel.ausdauer = Math.min(Spieler.MAX_AUSDAUER, ziel.ausdauer + 2); return 0; }
        int schaden = this.schaden;
        if (aktion == 1) schaden += 2;
        if (aktion == 2) schaden += 5;
        if (ziel.blockt) schaden = Math.max(1, schaden / 3);
        ziel.leben -= schaden;
        return schaden;
    }
    public boolean istAmLeben() { return leben > 0; }
    public String lebensanzeige() { return name + ": " + Math.max(0, leben) + " Leben"; }
}
