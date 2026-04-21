import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

// BACKLOG ALIGNMENT: Implementa prioridades iniciais -> Sistema de diálogo, Intro narrativa, Primeira escolha
public class SankofaGame extends JPanel implements Runnable, KeyListener {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int FPS = 60;
    private static final int SCALE = 5; // Escala Pixel Art
    private static final int TILE = 16; // Tamanho base do sprite

    // Máquina de Estados Narrativos
    private enum State { INTRO, DIALOGUE, PLAY, CHOICE, RESULT }
    private State currentState = State.INTRO;

    // Jogador
    private int px = 200, py = 300;
    private boolean kUp, kDown, kLeft, kRight;
    private BufferedImage sprite;

    // Sistema de Diálogo & Escolhas
    private final List<String> lines = new ArrayList<>();
    private int lineIndex = 0;
    private boolean choiceMade = false;
    private String choiceResult = "";

    // Thread & Loop
    private Thread loop;
    private boolean running = false;

    public SankofaGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(15, 12, 8)); // Tom terroso escuro
        setFocusable(true);
        addKeyListener(this);
        
        generatePixelSprite();
        loadAct1Narrative();
    }

    // BACKLOG: Introdução narrativa (Ato 1 - Kongo)
    private void loadAct1Narrative() {
        lines.add("O vento sopra sobre as terras de Kongo...");
        lines.add("Voz Espiritual: 'Kofi... o equilíbrio foi quebrado.'");
        lines.add("Voz Espiritual: 'Os ancestrais silenciam. Você é a ponte.'");
        lines.add("Voz Espiritual: 'Escolha: Seguir o chamado dos espíritos ou buscar o caminho sozinho?'");
    }

    // BACKLOG: Gráficos Pixel Art (renderização com interpolação NEAREST_NEIGHBOR)
    private void generatePixelSprite() {
        sprite = new BufferedImage(TILE, TILE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sprite.createGraphics();
        g.setColor(new Color(60, 30, 15)); g.fillRect(4, 6, 8, 8); // Corpo
        g.setColor(new Color(180, 130, 80)); g.fillRect(5, 2, 6, 4); // Rosto
        g.setColor(Color.BLACK); g.fillRect(6, 3, 2, 2); g.fillRect(8, 3, 2, 2); // Olhos
        g.setColor(new Color(40, 20, 10)); g.fillRect(4, 0, 8, 3); // Cabeça/Capuz
        g.dispose();
    }

    public void start() {
        running = true;
        loop = new Thread(this);
        loop.start();
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        double nsPerTick = 1_000_000_000.0 / FPS;
        double delta = 0;

        while (running) {
            long now = System.nanoTime();
            delta += (now - lastTime) / nsPerTick;
            lastTime = now;

            if (delta >= 1) {
                update();
                repaint();
                delta--;
            }
            try { Thread.sleep(2); } catch (InterruptedException ignored) {}
        }
    }

    private void update() {
        if (currentState == State.PLAY) {
            if (kUp) py -= 2;
            if (kDown) py += 2;
            if (kLeft) px -= 2;
            if (kRight) px += 2;
            px = Math.max(0, Math.min(WIDTH - TILE*SCALE, px));
            py = Math.max(0, Math.min(HEIGHT - TILE*SCALE, py));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // Fundo atmosférico
        g2.setColor(new Color(20, 15, 10));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        // Sprite Pixel Art
        if (sprite != null) g2.drawImage(sprite, px, py, TILE*SCALE, TILE*SCALE, null);

        // UI & Diálogo
        if (currentState == State.INTRO || currentState == State.DIALOGUE) drawDialogueBox(g2);
        else if (currentState == State.CHOICE) drawChoiceUI(g2);
        else if (currentState == State.RESULT) drawResultUI(g2);
        else if (currentState == State.PLAY) drawPlayHUD(g2);
    }

    private void drawDialogueBox(Graphics2D g2) {
        int x=50, y=HEIGHT-140, w=WIDTH-100, h=110;
        g2.setColor(new Color(0,0,0,180)); g2.fillRect(x,y,w,h);
        g2.setColor(new Color(160,120,60)); g2.drawRect(x,y,w,h);

        g2.setFont(new Font("Courier New", Font.PLAIN, 16));
        g2.setColor(Color.WHITE);
        if (lineIndex < lines.size()) {
            String text = lines.get(lineIndex);
            g2.drawString(text, x+20, y+35);
        }
        g2.drawString("[ESPAÇO] Continuar", x+20, y+h-15);
    }

    private void drawChoiceUI(Graphics2D g2) {
        int x=WIDTH/2-180, y=HEIGHT/2-60, w=360, h=120;
        g2.setColor(new Color(0,0,0,200)); g2.fillRect(x,y,w,h);
        g2.setColor(new Color(200,160,80)); g2.drawRect(x,y,w,h);
        g2.setFont(new Font("Courier New", Font.PLAIN, 18));
        g2.setColor(Color.WHITE);
        g2.drawString("1. Seguir a voz dos ancestrais", x+20, y+40);
        g2.drawString("2. Buscar respostas sozinho", x+20, y+70);
        g2.drawString("[1] ou [2] para escolher", x+20, y+105);
    }

    private void drawResultUI(Graphics2D g2) {
        int x=WIDTH/2-150, y=HEIGHT/2-40, w=300, h=80;
        g2.setColor(new Color(0,0,0,200)); g2.fillRect(x,y,w,h);
        g2.setFont(new Font("Courier New", Font.PLAIN, 18));
        g2.setColor(new Color(220,200,150));
        g2.drawString(choiceResult, x+20, y+45);
        g2.setColor(Color.WHITE);
        g2.drawString("[ESPAÇO] Entrar em Kongo", x+50, y+75);
    }

    private void drawPlayHUD(Graphics2D g2) {
        g2.setFont(new Font("Courier New", Font.PLAIN, 14));
        g2.setColor(Color.WHITE);
        g2.drawString("ATO 1: KONGO | Exploração", 20, 30);
        g2.drawString("WASD ou Setas para mover", 20, 50);
        g2.drawString("Espiritualidade: " + (choiceMade ? "Conectado" : "Neutra"), 20, 70);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_W || key == KeyEvent.VK_UP) kUp = true;
        if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN) kDown = true;
        if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) kLeft = true;
        if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) kRight = true;

        if (key == KeyEvent.VK_SPACE) {
            if (currentState == State.INTRO || currentState == State.DIALOGUE) {
                lineIndex++;
                if (lineIndex >= lines.size()) currentState = State.CHOICE;
                else currentState = State.DIALOGUE;
            } else if (currentState == State.RESULT) {
                currentState = State.PLAY;
            }
        }

        if (key == KeyEvent.VK_1 && currentState == State.CHOICE) {
            choiceMade = true; choiceResult = "Ancestrais: 'A tradição guia seus passos.'";
            currentState = State.RESULT;
        }
        if (key == KeyEvent.VK_2 && currentState == State.CHOICE) {
            choiceMade = false; choiceResult = "Ancestrais: 'A solidão fortalece, mas isola.'";
            currentState = State.RESULT;
        }
    }

    @Override public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) kUp = false;
        if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) kDown = false;
        if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) kLeft = false;
        if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) kRight = false;
    }
    @Override public void keyTyped(KeyEvent e) {}

    // ENTRY POINT
    public static void main(String[] args) {
        JFrame frame = new JFrame("SANKOFA - Ato 1: Kongo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(new SankofaGame());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        
        // Inicia o game loop após a janela aparecer
        SwingUtilities.invokeLater(() -> new SankofaGame().start());
    }
}