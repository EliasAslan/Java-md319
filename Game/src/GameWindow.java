import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;

@SuppressWarnings("serial")
public class GameWindow extends JFrame {
    private static final Color INK = new Color(32, 27, 38);
    private static final Color GOLD = new Color(242, 190, 96);
    private static final Color PAPER = new Color(250, 235, 203);
    private static final int HERO_START_X = 405;
    private static final int ENEMY_X = 690;
    private static final int MIN_HERO_X = 245;
    private static final int MAX_HERO_X = 480;
    private static final int ATTACK_RANGE = 255;

    private enum State { INTRO, PLAYER_TURN, RESOLVING, BETWEEN_FIGHTS, GAME_OVER, VICTORY }
    private enum Pose { IDLE, WALK, ATTACK, HIT, DODGE, BLOCK, DRINK }

    private final Random random = new Random();
    private final ArenaPanel arena;
    private final JTextArea story = new JTextArea();
    private final JLabel hint = new JLabel(" ", SwingConstants.CENTER);
    private final JButton continueButton = new JButton();
    private final List<JButton> combatButtons = new ArrayList<>();
    private final JButton moveLeftButton = button("Links  [A / ←]", () -> move(-1));
    private final JButton moveRightButton = button("Rechts  [D / →]", () -> move(1));
    private final JButton attackButton = button("Angriff  [Leertaste]", this::attack);
    private final JButton dodgeButton = button("Ausweichen  [Shift]", this::dodge);
    private final JButton blockButton = button("Blocken  [B]", this::block);
    private final JButton potionButton = button("Trank  [H]", this::potion);
    private final JButton finisherButton = button("Finisher  [F]", this::finisher);

    private Spieler player;
    private Gegner[] opponents;
    private Gegner enemy;
    private int round;
    private int heroX = HERO_START_X;
    private State state = State.INTRO;
    private Pose heroPose = Pose.IDLE;
    private Pose enemyPose = Pose.IDLE;
    private long heroPoseStarted;
    private long enemyPoseStarted;
    private int heroPoseDuration;
    private int enemyPoseDuration;
    private boolean dodging;

    @SuppressWarnings("this-escape")
    public GameWindow() {
        super("Stev: Die letzte Nacht");
        resetGame();
        arena = new ArenaPanel(this);
        buildWindow();
        addStory("DIE LETZTE NACHT VON STEV");
        addStory("Du warst Wache am Nordtor. Als du dich weigertest, ein Dorf niederzubrennen, warf dich der Statthalter in die Arena.");
        addStory("Vier Kämpfe trennen dich von der Freiheit. Der Schlüssel zum Stadttor hängt jedoch am Hals des Champions.");
        addStory("Bewege dich mit A/D oder den Pfeiltasten. Angriffe brauchen Ausdauer und funktionieren nur in Reichweite.");
        addStory("Lies die Ansage des Gegners: Ausweichen hilft gegen jeden Angriff, Blocken schwächt den nächsten.");
        updateControls();

        Timer animationTimer = new Timer(33, event -> {
            long now = System.currentTimeMillis();
            if (heroPose != Pose.IDLE && now - heroPoseStarted >= heroPoseDuration) heroPose = Pose.IDLE;
            if (enemyPose != Pose.IDLE && now - enemyPoseStarted >= enemyPoseDuration) enemyPose = Pose.IDLE;
            arena.repaint();
        });
        animationTimer.start();
    }

    private void buildWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 720));
        setSize(1100, 820);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBackground(INK);
        root.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        setContentPane(root);

        JLabel title = new JLabel("STE V  |  DIE LETZTE NACHT", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 25));
        title.setForeground(GOLD);
        title.setBorder(BorderFactory.createEmptyBorder(2, 0, 4, 0));
        root.add(title, BorderLayout.NORTH);

        arena.setPreferredSize(new Dimension(1000, 480));
        root.add(arena, BorderLayout.CENTER);

        JPanel lower = new JPanel(new BorderLayout(0, 7));
        lower.setOpaque(false);
        hint.setForeground(new Color(244, 211, 157));
        hint.setFont(new Font("SansSerif", Font.BOLD, 13));
        lower.add(hint, BorderLayout.NORTH);
        story.setEditable(false);
        story.setLineWrap(true);
        story.setWrapStyleWord(true);
        story.setFont(new Font("Serif", Font.PLAIN, 16));
        story.setForeground(PAPER);
        story.setBackground(new Color(25, 22, 31));
        story.setCaretColor(GOLD);
        story.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        JScrollPane storyScroll = new JScrollPane(story);
        storyScroll.setBorder(BorderFactory.createLineBorder(new Color(119, 88, 59)));
        storyScroll.setPreferredSize(new Dimension(1000, 135));
        lower.add(storyScroll, BorderLayout.CENTER);

        JPanel controls = new JPanel(new GridLayout(2, 1, 0, 5));
        controls.setOpaque(false);
        JPanel movement = new JPanel();
        movement.setOpaque(false);
        movement.add(moveLeftButton);
        movement.add(moveRightButton);
        movement.add(attackButton);
        movement.add(dodgeButton);
        movement.add(blockButton);
        JPanel resources = new JPanel();
        resources.setOpaque(false);
        resources.add(potionButton);
        resources.add(finisherButton);
        resources.add(continueButton);
        controls.add(movement);
        controls.add(resources);
        lower.add(controls, BorderLayout.SOUTH);
        root.add(lower, BorderLayout.SOUTH);

        continueButton.addActionListener(event -> continueStory());
        bindKey("pressed A", "move-left", () -> move(-1));
        bindKey("pressed LEFT", "move-left-arrow", () -> move(-1));
        bindKey("pressed D", "move-right", () -> move(1));
        bindKey("pressed RIGHT", "move-right-arrow", () -> move(1));
        bindKey("pressed SPACE", "attack", this::attack);
        bindKey("pressed SHIFT", "dodge", this::dodge);
        bindKey("pressed B", "block", this::block);
        bindKey("pressed H", "potion", this::potion);
        bindKey("pressed F", "finisher", this::finisher);
    }

    private void resetGame() {
        player = new Spieler("Stev", 30, 7, 3);
        opponents = new Gegner[] {
            new Gegner("Arena-Sklave", 18, 4, 10, 0),
            new Gegner("Veteran", 25, 6, 15, 1),
            new Gegner("Bestienjäger", 32, 7, 20, 2),
            new Gegner("Champion der Arena", 42, 9, 30, 3)
        };
        enemy = null;
        round = -1;
        heroX = HERO_START_X;
        state = State.INTRO;
        heroPose = Pose.IDLE;
        enemyPose = Pose.IDLE;
    }

    private JButton button(String label, Runnable action) {
        JButton result = new JButton(label);
        result.setFont(new Font("SansSerif", Font.BOLD, 13));
        result.setFocusable(false);
        result.addActionListener(event -> action.run());
        combatButtons.add(result);
        return result;
    }

    private void bindKey(String key, String name, Runnable action) {
        getRootPane().getInputMap(JPanel.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), name);
        getRootPane().getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    private void updateControls() {
        boolean playing = state == State.PLAYER_TURN;
        for (JButton button : combatButtons) button.setEnabled(playing);
        moveLeftButton.setEnabled(playing && heroX > MIN_HERO_X);
        moveRightButton.setEnabled(playing && heroX < MAX_HERO_X);
        attackButton.setEnabled(playing && player.ausdauer >= 2 && ENEMY_X - heroX <= ATTACK_RANGE);
        dodgeButton.setEnabled(playing && player.ausdauer >= 3);
        potionButton.setEnabled(playing && player.tränke > 0 && player.leben < player.maxLeben);
        finisherButton.setEnabled(playing && player.kombo >= 3 && player.ausdauer >= 3);
        continueButton.setVisible(!playing && state != State.RESOLVING);
        continueButton.setEnabled(!playing && state != State.RESOLVING);

        switch (state) {
            case INTRO -> continueButton.setText("Geschichte beginnen");
            case BETWEEN_FIGHTS -> continueButton.setText("Nächster Kampf");
            case GAME_OVER, VICTORY -> continueButton.setText("Neue Geschichte");
            default -> continueButton.setText(" ");
        }
        String movementHint = playing && ENEMY_X - heroX > ATTACK_RANGE
            ? "Zu weit weg zum Angreifen - rücke mit A/D näher heran."
            : " ";
        hint.setText(movementHint);
    }

    private void continueStory() {
        if (state == State.INTRO) {
            startBattle(0);
        } else if (state == State.BETWEEN_FIGHTS) {
            startBattle(round + 1);
        } else if (state == State.GAME_OVER || state == State.VICTORY) {
            resetGame();
            story.setText("");
            addStory("DIE LETZTE NACHT VON STEV");
            addStory("Du warst Wache am Nordtor. Als du dich weigertest, ein Dorf niederzubrennen, warf dich der Statthalter in die Arena.");
            addStory("Vier Kämpfe trennen dich von der Freiheit. Der Schlüssel zum Stadttor hängt jedoch am Hals des Champions.");
            addStory("Bewege dich mit A/D oder den Pfeiltasten. Angriffe brauchen Ausdauer und funktionieren nur in Reichweite.");
            updateControls();
        }
    }

    private void startBattle(int index) {
        round = index;
        enemy = opponents[index];
        heroX = HERO_START_X;
        enemy.naechsteAktion(random);
        state = State.PLAYER_TURN;
        addStory("\nKAMPF " + (round + 1) + " / " + opponents.length + "  -  " + enemy.name);
        addStory(battleIntroduction(round));
        addStory("ANSAGE: " + enemy.ansage());
        updateControls();
        arena.repaint();
    }

    private String battleIntroduction(int index) {
        return switch (index) {
            case 0 -> "Ein Mitgefangener tritt in den Sand. Seine Ketten klirren. \"Wenn du gewinnst, nimm den Schlüssel. Nicht das Gold.\"";
            case 1 -> "Der Veteran erkennt deinen Wachen-Gruß. \"Der Schlüssel ist echt. Und die Menge da oben hat genug.\"";
            case 2 -> "Der Bestienjäger versperrt den Weg zum Champion. Die Ränge werden still - niemand will länger zusehen.";
            default -> "Der Champion wartet unter dem Stadttor-Wappen. Der Schlüssel glänzt an seiner Brust. \"Ich habe ihn getragen, weil niemand je weit genug kam.\"";
        };
    }

    private void move(int direction) {
        if (state != State.PLAYER_TURN) return;
        int nextX = heroX + direction * 48;
        nextX = Math.max(MIN_HERO_X, Math.min(MAX_HERO_X, nextX));
        if (nextX == heroX) return;
        heroX = nextX;
        player.kombo = 0;
        animateHero(Pose.WALK, 360);
        addStory("Du " + (direction < 0 ? "weichst zurück" : "rückst vor") + ". Bewegung kostet deinen Zug.");
        finishPlayerAction(false);
        updateControls();
    }

    private void attack() {
        if (state != State.PLAYER_TURN) return;
        if (player.ausdauer < 2) {
            addStory("Du bist zu erschöpft für einen Angriff.");
            return;
        }
        if (ENEMY_X - heroX > ATTACK_RANGE) {
            addStory("Dein Schlag geht ins Leere. Rücke mit A/D näher heran.");
            return;
        }
        int comboBefore = player.kombo;
        int damage = player.attack(enemy);
        player.ausdauer -= 2;
        player.kombo++;
        animateHero(Pose.ATTACK, 430);
        animateEnemy(Pose.HIT, 360);
        addStory("Du triffst " + enemy.name + " für " + damage + " Schaden."
            + (comboBefore >= 2 ? " Deine Kombo verstärkt den Treffer!" : ""));
        finishPlayerAction(false);
        updateControls();
    }

    private void finisher() {
        if (state != State.PLAYER_TURN || player.kombo < 3 || player.ausdauer < 3) return;
        if (ENEMY_X - heroX > ATTACK_RANGE) {
            addStory("Du bist zu weit entfernt. Rücke näher heran, bevor du den Finisher einsetzt.");
            return;
        }
        int damage = player.finisher(enemy);
        player.ausdauer -= 3;
        player.kombo = 0;
        animateHero(Pose.ATTACK, 520);
        animateEnemy(Pose.HIT, 420);
        addStory("FINISHER! Ein gewaltiger Treffer verursacht " + damage + " Schaden.");
        finishPlayerAction(false);
        updateControls();
    }

    private void dodge() {
        if (state != State.PLAYER_TURN || player.ausdauer < 3) return;
        player.ausdauer -= 3;
        player.kombo = 0;
        dodging = true;
        animateHero(Pose.DODGE, 440);
        addStory("Du springst zur Seite und wartest auf den angekündigten Angriff.");
        finishPlayerAction(true);
        updateControls();
    }

    private void block() {
        if (state != State.PLAYER_TURN) return;
        player.blockt = true;
        player.kombo = 0;
        animateHero(Pose.BLOCK, 440);
        addStory("Du hebst deine Deckung. Der nächste Treffer wird stark abgeschwächt.");
        finishPlayerAction(false);
        updateControls();
    }

    private void potion() {
        if (state != State.PLAYER_TURN) return;
        if (player.tränke == 0) {
            addStory("Du hast keinen Trank mehr.");
            return;
        }
        if (player.leben == player.maxLeben) {
            addStory("Du bist bereits vollständig geheilt.");
            return;
        }
        int oldHealth = player.leben;
        player.trankBenutzen();
        animateHero(Pose.DRINK, 400);
        addStory("Du trinkst einen Trank und gewinnst " + (player.leben - oldHealth) + " Leben zurück.");
        player.kombo = 0;
        finishPlayerAction(false);
        updateControls();
    }

    private void finishPlayerAction(boolean dodged) {
        state = State.RESOLVING;
        dodging = dodged;
        updateControls();
        later(260, this::resolveEnemyTurn);
    }

    private void resolveEnemyTurn() {
        if (!enemy.istAmLeben()) {
            winRound();
            return;
        }

        String attackDescription = enemy.ansage();
        animateEnemy(Pose.ATTACK, 360);
        later(270, () -> {
            boolean wasDodging = dodging;
            boolean blocked = player.blockt;
            int damage = enemy.attack(player, dodging, random);
            player.blockt = false;
            if (dodging) {
                addStory("Perfektes Ausweichen! Du entgehst dem Treffer und erhältst 2 Ausdauer.");
            } else if (blocked) {
                addStory("Dein Block fängt den Angriff ab. Du erleidest nur " + damage + " Schaden.");
            } else {
                addStory(enemy.name + " trifft dich für " + damage + " Schaden."
                    + (attackDescription.contains("schwer") ? " Der schwere Hieb lässt den Boden erbeben!" : ""));
            }
            player.ausdauer = Math.min(Spieler.MAX_AUSDAUER, player.ausdauer + 1);
            dodging = false;
            animateHero(wasDodging ? Pose.DODGE : Pose.HIT, 320);
            arena.repaint();

            if (!player.istAmLeben()) {
                state = State.GAME_OVER;
                addStory("\nDu sinkst in den Sand. Doch von den Rängen klingt dein Name weiter.");
                updateControls();
                return;
            }

            enemy.naechsteAktion(random);
            state = State.PLAYER_TURN;
            addStory("ANSAGE: " + enemy.ansage());
            updateControls();
            arena.repaint();
        });
    }

    private void winRound() {
        player.gold += enemy.belohnung;
        player.maxLeben = Math.min(40, player.maxLeben + 2);
        player.leben = player.maxLeben;
        player.tränke++;
        player.ausdauer = Spieler.MAX_AUSDAUER;
        player.kombo = 0;
        animateHero(Pose.BLOCK, 500);
        addStory("\nSIEG! +" + enemy.belohnung + " Ruhm. Du erhältst einen Trank und erholst dich vollständig.");

        if (round == 0) {
            addStory("Der Gefangene drückt dir im Vorbeigehen einen rostigen Schlüsselrohling in die Hand.");
        } else if (round == 1) {
            addStory("Der Veteran senkt die Klinge. Von den Rängen antwortet ein erster Ruf: \"Freiheit!\"");
        } else if (round == 2) {
            addStory("Die Menge erhebt sich. Zum ersten Mal klingt die Arena nach Hoffnung.");
        }

        if (round == opponents.length - 1) {
            state = State.VICTORY;
            addStory("\nDer Champion legt den Schlüssel in deine Hand und öffnet selbst das Tor.");
            addStory("Gemeinsam mit den Gefangenen trittst du in die Morgenluft. Hinter euch verstummt die Arena.");
            addStory("*** STEV IST FREI! *** Ruhm: " + player.gold);
        } else {
            state = State.BETWEEN_FIGHTS;
        }
        updateControls();
        arena.repaint();
    }

    private void later(int milliseconds, Runnable action) {
        Timer timer = new Timer(milliseconds, event -> {
            ((Timer) event.getSource()).stop();
            action.run();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void animateHero(Pose pose, int duration) {
        heroPose = pose;
        heroPoseStarted = System.currentTimeMillis();
        heroPoseDuration = duration;
    }

    private void animateEnemy(Pose pose, int duration) {
        enemyPose = pose;
        enemyPoseStarted = System.currentTimeMillis();
        enemyPoseDuration = duration;
    }

    private void addStory(String line) {
        story.append(line + "\n");
        story.setCaretPosition(story.getDocument().getLength());
    }

    private double progress(Pose pose, long started, int duration, long now) {
        if (pose == Pose.IDLE || duration == 0) return 0;
        return Math.max(0, Math.min(1, (double) (now - started) / duration));
    }

    @SuppressWarnings("serial")
    private static class ArenaPanel extends JPanel {
        private static final int WIDTH = 1000;
        private static final int HEIGHT = 480;
        private final GameWindow game;

        ArenaPanel(GameWindow game) {
            this.game = game;
            setBackground(new Color(25, 28, 43));
            setBorder(BorderFactory.createLineBorder(new Color(119, 88, 59), 2));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double scale = Math.min((double) getWidth() / WIDTH, (double) getHeight() / HEIGHT);
            int xOffset = (int) ((getWidth() - WIDTH * scale) / 2);
            int yOffset = (int) ((getHeight() - HEIGHT * scale) / 2);
            g.translate(xOffset, yOffset);
            g.scale(scale, scale);
            game.drawArena(g);
            g.dispose();
        }
    }

    private void drawArena(Graphics2D g) {
        long now = System.currentTimeMillis();
        drawBackground(g, now);
        drawHud(g);

        if (enemy != null) {
            double heroProgress = progress(heroPose, heroPoseStarted, heroPoseDuration, now);
            double enemyProgress = progress(enemyPose, enemyPoseStarted, enemyPoseDuration, now);
            drawFighter(g, heroX, 386, true, 0, heroPose, heroProgress, now);
            drawFighter(g, ENEMY_X, 386, false, enemy.typ, enemyPose, enemyProgress, now);
            drawName(g, "STEV", heroX, 410, new Color(229, 236, 250));
            drawName(g, enemy.name, ENEMY_X, 410, new Color(255, 224, 185));
        } else {
            drawFighter(g, HERO_START_X, 386, true, 0, Pose.IDLE, 0, now);
            drawName(g, "STEV", HERO_START_X, 410, new Color(229, 236, 250));
            g.setFont(new Font("Serif", Font.BOLD, 29));
            g.setColor(new Color(255, 227, 177));
            centerText(g, "DIE LETZTE NACHT VON STEV", 500, 300);
            g.setFont(new Font("Serif", Font.PLAIN, 17));
            g.setColor(new Color(255, 239, 211));
            centerText(g, "Eine Arena. Vier Gegner. Ein Weg in die Freiheit.", 500, 329);
        }

        if (state == State.VICTORY) drawVictoryLight(g);
        if (state == State.GAME_OVER) drawDefeatShade(g);
    }

    private void drawBackground(Graphics2D g, long now) {
        g.setPaint(new GradientPaint(0, 0, new Color(23, 31, 57), 0, 330, new Color(111, 73, 63)));
        g.fillRect(0, 0, 1000, 480);

        g.setColor(new Color(186, 128, 83));
        g.setStroke(new BasicStroke(18));
        g.drawArc(70, 5, 860, 355, 0, 180);
        g.setStroke(new BasicStroke(8));
        g.setColor(new Color(77, 57, 57));
        g.drawLine(130, 75, 130, 355);
        g.drawLine(870, 75, 870, 355);

        for (int row = 0; row < 4; row++) {
            int y = 110 + row * 39;
            for (int seat = 0; seat < 36; seat++) {
                int x = 89 + seat * 23 + (row % 2) * 9;
                double flicker = Math.sin(now / 310.0 + seat * 1.7 + row * 2.4) * 12;
                int red = clampColor(130 + (int) flicker + (seat % 5) * 8);
                int green = clampColor(87 + (int) (flicker / 2) + (row % 2) * 15);
                int blue = clampColor(91 + (int) (flicker / 3));
                g.setColor(new Color(red, green, blue));
                g.fillOval(x, y, 11, 12);
                g.setColor(new Color(30, 30, 43));
                g.fillRect(x + 2, y + 10, 7, 7);
            }
        }

        g.setColor(new Color(255, 227, 167, 32));
        g.fill(new Polygon(new int[] {150, 360, 500}, new int[] {40, 350, 350}, 3));
        g.fill(new Polygon(new int[] {850, 640, 500}, new int[] {40, 350, 350}, 3));

        g.setPaint(new GradientPaint(0, 345, new Color(194, 139, 82), 0, 480, new Color(112, 71, 47)));
        g.fillRect(0, 345, 1000, 135);
        g.setColor(new Color(235, 190, 126, 100));
        for (int i = 0; i < 17; i++) {
            int x = (i * 83 + 26) % 1000;
            int y = 356 + (i * 37) % 110;
            g.fillOval(x, y, 3 + i % 4, 2 + i % 3);
        }
        g.setColor(new Color(75, 45, 37, 130));
        g.fillRect(0, 340, 1000, 8);
    }

    private void drawHud(Graphics2D g) {
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        drawHealthPanel(g, 26, 22, 300, player.name, player.leben, player.maxLeben,
            new Color(81, 194, 127));
        if (enemy == null) {
            g.setColor(new Color(24, 21, 29, 215));
            g.fillRoundRect(674, 22, 300, 54, 12, 12);
            g.setColor(new Color(229, 216, 193));
            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            g.drawString("DAS STADTTOR", 687, 42);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.drawString("Der Schlüssel wartet beim Champion", 687, 62);
        } else {
            drawHealthPanel(g, 674, 22, 300, enemy.name, enemy.leben, enemy.maxLeben,
                new Color(222, 91, 83));
        }

        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.setColor(new Color(245, 220, 180));
        g.drawString("AUSDAUER", 28, 91);
        drawBar(g, 105, 78, 210, 14, player.ausdauer, Spieler.MAX_AUSDAUER, new Color(84, 177, 218));
        g.drawString("TRÄNKE " + player.tränke + "   KOMBO " + player.kombo + "   RUHM " + player.gold, 355, 88);

        if (enemy != null && state != State.GAME_OVER && state != State.VICTORY
            && state != State.BETWEEN_FIGHTS) {
            g.setColor(new Color(33, 25, 32, 220));
            g.fillRoundRect(265, 100, 470, 43, 12, 12);
            g.setColor(new Color(255, 218, 164));
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            centerText(g, enemy.ansage(), 500, 127);
        }
    }

    private void drawHealthPanel(Graphics2D g, int x, int y, int width, String name,
                                 int health, int maxHealth, Color color) {
        g.setColor(new Color(24, 21, 29, 215));
        g.fillRoundRect(x, y, width, 54, 12, 12);
        g.setColor(new Color(229, 216, 193));
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        g.drawString(name.toUpperCase(), x + 13, y + 20);
        drawBar(g, x + 13, y + 29, width - 26, 13, health, maxHealth, color);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.drawString(Math.max(0, health) + " / " + maxHealth, x + width - 64, y + 22);
    }

    private void drawBar(Graphics2D g, int x, int y, int width, int height,
                         int value, int maximum, Color color) {
        g.setColor(new Color(65, 53, 56));
        g.fillRoundRect(x, y, width, height, height, height);
        int filled = maximum <= 0 ? 0 : (int) (width * Math.max(0, Math.min(1, (double) value / maximum)));
        if (filled > 0) {
            g.setColor(color);
            g.fillRoundRect(x, y, filled, height, height, height);
        }
    }

    private void drawFighter(Graphics2D g, int baseX, int baseline, boolean hero, int type,
                             Pose pose, double progress, long now) {
        double idle = Math.sin(now / 180.0 + (hero ? 0 : 1.5)) * 2.5;
        double lunge = pose == Pose.ATTACK ? Math.sin(progress * Math.PI) * (hero ? 80 : -75) : 0;
        double recoil = pose == Pose.HIT ? Math.sin(progress * 9 * Math.PI) * (1 - progress) * 12 : 0;
        double dodge = pose == Pose.DODGE ? -Math.sin(progress * Math.PI) * 38 : 0;
        double x = baseX + lunge + recoil + dodge;
        double y = baseline + idle;
        Color armor = hero ? new Color(58, 112, 171) : enemyArmor(type);
        Color trim = hero ? new Color(224, 191, 113) : new Color(200, 154, 99);

        g.setColor(new Color(40, 31, 34, 105));
        g.fill(new Ellipse2D.Double(x - 53, baseline - 1, 106, 19));

        Graphics2D fighter = (Graphics2D) g.create();
        fighter.translate(x, y);
        fighter.scale(hero ? 1 : -1, 1);
        fighter.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        double walk = pose == Pose.WALK ? Math.sin(progress * Math.PI * 4) * 15 : 0;
        fighter.setColor(new Color(48, 43, 47));
        fighter.drawLine(-16, -57, -22 + (int) walk, -13);
        fighter.drawLine(16, -57, 22 - (int) walk, -13);
        fighter.setStroke(new BasicStroke(15, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        fighter.drawLine(-22 + (int) walk, -13, -35 + (int) walk, -7);
        fighter.drawLine(22 - (int) walk, -13, 36 - (int) walk, -7);

        Path2D torso = new Path2D.Double();
        torso.moveTo(-25, -137);
        torso.lineTo(22, -137);
        torso.lineTo(34, -79);
        torso.lineTo(23, -57);
        torso.lineTo(-23, -57);
        torso.lineTo(-34, -79);
        torso.closePath();
        fighter.setColor(armor);
        fighter.fill(torso);
        fighter.setColor(trim);
        fighter.setStroke(new BasicStroke(4));
        fighter.drawLine(-24, -127, 24, -127);
        fighter.drawLine(0, -122, 0, -61);
        fighter.setColor(new Color(42, 37, 41));
        fighter.fillRoundRect(-27, -65, 54, 11, 5, 5);

        fighter.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        fighter.setColor(armor.darker());
        fighter.drawLine(-24, -128, -43, -101);
        fighter.drawLine(-43, -101, -32, -79);
        int swordAngle = pose == Pose.ATTACK ? (int) (-120 + Math.sin(progress * Math.PI) * 100) : -82;
        if (pose == Pose.BLOCK) {
            fighter.setColor(new Color(141, 91, 50));
            fighter.fill(new Polygon(new int[] {26, 58, 61, 31}, new int[] {-139, -131, -94, -89}, 4));
            fighter.setColor(trim);
            fighter.setStroke(new BasicStroke(3));
            fighter.draw(new Polygon(new int[] {26, 58, 61, 31}, new int[] {-139, -131, -94, -89}, 4));
            fighter.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            fighter.setColor(armor.darker());
            fighter.drawLine(24, -128, 44, -111);
        } else if (pose == Pose.DRINK) {
            fighter.setColor(new Color(144, 67, 87));
            fighter.fillRoundRect(27, -143, 16, 24, 5, 5);
            fighter.setColor(new Color(222, 191, 113));
            fighter.fillRect(31, -148, 8, 6);
            fighter.setColor(armor.darker());
            fighter.drawLine(24, -128, 34, -135);
        } else {
            double armSwing = pose == Pose.ATTACK ? Math.sin(progress * Math.PI) * 38 : 0;
            fighter.setColor(armor.darker());
            fighter.drawLine(24, -128, 42, -108);
            fighter.drawLine(42, -108, 49, -105);
            fighter.setColor(new Color(232, 224, 203));
            fighter.setStroke(new BasicStroke(5));
            fighter.drawLine(49, -105, 66, -148 - (int) armSwing);
            fighter.setColor(trim);
            fighter.setStroke(new BasicStroke(3));
            fighter.drawLine(48, -104, 51, -98);
        }

        fighter.setColor(new Color(201, 151, 111));
        fighter.fillOval(-22, -181, 44, 44);
        fighter.setColor(hero ? new Color(44, 51, 65) : new Color(78, 57, 47));
        fighter.fillArc(-24, -188, 48, 35, 0, 180);
        fighter.setColor(trim);
        fighter.setStroke(new BasicStroke(4));
        fighter.drawLine(-23, -156, 23, -156);
        fighter.setColor(new Color(42, 42, 46));
        fighter.setStroke(new BasicStroke(3));
        fighter.drawLine(3, -165, 12, -165);
        fighter.setColor(new Color(244, 217, 171));
        fighter.fillOval(7, -166, 4, 4);

        if (type == 3 && !hero) {
            fighter.setColor(new Color(181, 69, 61));
            fighter.fillRect(-28, -136, 56, 8);
            fighter.setColor(new Color(227, 194, 117));
            fighter.fillOval(-6, -134, 12, 12);
        }
        fighter.dispose();

        if (pose == Pose.HIT) {
            g.setColor(new Color(255, 232, 164, 170));
            g.fillOval((int) x - 40, (int) y - 180, 7, 7);
            g.fillOval((int) x + 32, (int) y - 151, 6, 6);
        }
    }

    private void drawName(Graphics2D g, String name, int x, int y, Color color) {
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.setColor(color);
        centerText(g, name, x, y);
    }

    private void drawVictoryLight(Graphics2D g) {
        g.setColor(new Color(255, 224, 152, 55));
        g.fillOval(440, 150, 120, 120);
        g.setColor(new Color(255, 241, 190));
        g.setFont(new Font("Serif", Font.BOLD, 23));
        centerText(g, "DAS TOR STEHT OFFEN", 500, 180);
    }

    private void drawDefeatShade(Graphics2D g) {
        g.setColor(new Color(18, 15, 24, 145));
        g.fillRect(0, 0, 1000, 480);
        g.setColor(new Color(255, 225, 203));
        g.setFont(new Font("Serif", Font.BOLD, 29));
        centerText(g, "DIE ARENA HAT GEWONNEN", 500, 235);
    }

    private static Color enemyArmor(int type) {
        return switch (type) {
            case 0 -> new Color(132, 86, 66);
            case 1 -> new Color(105, 111, 119);
            case 2 -> new Color(82, 119, 78);
            default -> new Color(131, 56, 68);
        };
    }

    private static int clampColor(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static void centerText(Graphics2D g, String text, int x, int y) {
        g.drawString(text, x - g.getFontMetrics().stringWidth(text) / 2, y);
    }
}
