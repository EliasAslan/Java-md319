public class Spieler {
    public static final int MAX_AUSDAUER = 6;
    public final String name;
    public int leben, maxLeben, schaden, tränke, ausdauer = MAX_AUSDAUER, gold, kombo;
    public boolean blockt;

    public Spieler(String name, int leben, int schaden, int tränke) {
        this.name = name; this.leben = leben; this.maxLeben = leben;
        this.schaden = schaden; this.tränke = tränke;
    }
    public int attack(Gegner ziel) {
        int treffer = schaden + (kombo >= 2 ? 2 : 0);
        ziel.leben -= treffer;
        return treffer;
    }
    public int finisher(Gegner ziel) {
        int treffer = schaden * 2 + 3;
        ziel.leben -= treffer;
        return treffer;
    }
    public boolean trankBenutzen() {
        if (tränke == 0 || leben == maxLeben) return false;
        tränke--; int heilung = Math.min(10, maxLeben - leben); leben += heilung;
        return true;
    }
    public boolean istAmLeben() { return leben > 0; }
    public String lebensanzeige() { return name + ": " + Math.max(0, leben) + "/" + maxLeben + " Leben"; }
    public String status() { return lebensanzeige() + " | Schaden: " + schaden + " | Tränke: " + tränke + " | Kombo: " + kombo; }
}
