package src.main.java;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import java.util.*;
import javax.swing.*;
import java.util.List;

public class PacMan extends JPanel implements ActionListener, KeyListener {

    public static Image pacmanRightImage;
    private int rowCount = 32;
    private int columnCount = 34;
    private int tileSize = 32;
    private int boardWidth = columnCount * tileSize;
    private int boardHeight = rowCount * tileSize;
    private int currentPhase = 1;
    private static Image wallImage, backgroundImage, goblinfacilImage, goblinmedioImage,
            goblindificilImage, goblinbossImage, princesazeldaImage;

    private Image pacmanUpImage, pacmanUp2Image, pacmanDownImage, pacmanDown2Image,
            pacmanLeftImage, pacmanLeft2Image, pacmanRight2Image;

    private JFrame gameFrame;
    private GraphicsDevice gd;


    private String[] tileMap = {
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX", // Linha 0 (33 X's para boardWidth 34*32)
            "X                             X ",
            "X  XXX    XXX     XX   XX  XX X ",
            "X   X      X      XX    X  XX X ",
            "0              D              0 ",
            "0                             0 ",
            "X                  X  XX  XX  X ",
            "X  XXX    XXX     XX   X  XX  X ",
            "X    X      X                 X ", // Zelda removida do tileMap
            "X                             X ", // Linha 9
            "X                 XX  XX  XX  X ",
            "X   XXX    X      XX   X  XX  X ",
            "0         XXX                 0 ",
            "0                             0 ",
            "X     X         L XX  XX  XX  X ", // Pac-Man (L)
            "X    XXX  XXX     XX   X  XX  X ",
            "X                             X ",
            "X                             X ",
            "X   XXX   XXX     XX  XX  XX  X ",
            "X                             X ",
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
    };


    static HashSet<Block> walls;
    HashSet<Block> foods;
    List<Block> ghosts; // Lista dos goblins atualmente ativos na tela
    List<Block> wave1Goblins; // Ondas 1: 4 goblins fáceis
    List<Block> wave2Goblins; // Onda 2: 3 goblins médios
    List<Block> wave3Goblins; // Onda 3: 2 goblins difíceis
    Block bossGoblin;          // Onda final: boss
    Block zeldaGhost;          // Zelda só aparece no final após o boss ser derrotado
    Block pacman;
    private boolean playerWon = false;

    private javax.swing.Timer gameLoop;
    char[] directions = {'U', 'D', 'L', 'R'};
    Random random = new Random();
    int score = 0;
    int lives = 3;
    boolean gameOver = false;

    private JLabel gifLabel;
    private ArrayList<Player> players = new ArrayList<>();
    private String playerName;
    private int animationCounter = 0;
    private int animationSpeed = 5;
    private boolean animationToggle = false;

    private QuestionManager questionManager;

    // NEW flag to control win message display and pause
    private boolean showWinMessage = false;

    public PacMan(String playerName, JFrame gameFrame) {
        this.playerName = playerName;
        this.gameFrame = gameFrame;
        this.gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();

        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.BLACK);
        addKeyListener(this);
        setFocusable(true);

        loadImages();
        setupUI();

        questionManager = new QuestionManager(boardWidth, boardHeight);
        add(questionManager.getQuestionPanel());

        loadMap(); // carrega paredes e Pac-Man
        setupWaves(); // prepara ondas de goblins e boss

        loadWave(1); // carrega a primeira onda de goblins

        gameLoop = new javax.swing.Timer(50, this);
        gameLoop.start();
    }

    private void setupWaves() {
        wave1Goblins = new ArrayList<>();
        wave2Goblins = new ArrayList<>();
        wave3Goblins = new ArrayList<>();

        // Adiciona 4 goblins fáceis na onda 1
        wave1Goblins.add(new Block(goblinfacilImage, 1 * tileSize, 1 * tileSize, tileSize, tileSize, tileSize, "goblinFacil"));
        wave1Goblins.add(new Block(goblinfacilImage, 4 * tileSize, 1 * tileSize, tileSize, tileSize, tileSize, "goblinFacil"));
        wave1Goblins.add(new Block(goblinfacilImage, 7 * tileSize, 6 * tileSize, tileSize, tileSize, tileSize, "goblinFacil"));
        wave1Goblins.add(new Block(goblinfacilImage, 1 * tileSize, 7 * tileSize, tileSize, tileSize, tileSize, "goblinFacil"));

        // Adiciona 3 goblins médios na onda 2
        wave2Goblins.add(new Block(goblinmedioImage, 15 * tileSize, 8 * tileSize, tileSize, tileSize, tileSize, "goblinMedio"));
        wave2Goblins.add(new Block(goblinmedioImage, 12 * tileSize, 10 * tileSize, tileSize, tileSize, tileSize, "goblinMedio"));
        wave2Goblins.add(new Block(goblinmedioImage, 17 * tileSize, 10 * tileSize, tileSize, tileSize, tileSize, "goblinMedio"));

        // Adiciona 2 goblins difíceis na onda 3
        wave3Goblins.add(new Block(goblindificilImage, 14 * tileSize, 4 * tileSize, tileSize, tileSize, tileSize, "goblinDificil"));
        wave3Goblins.add(new Block(goblindificilImage, 20 * tileSize, 4 * tileSize, tileSize, tileSize, tileSize, "goblinDificil"));

        // Boss goblin na posição final
        bossGoblin = new Block(goblinbossImage, 15 * tileSize, 4 * tileSize, tileSize, tileSize, tileSize, "goblinBoss");

        // Zelda inicializada mas não adicionada ainda. Será adicionada após derrotar o boss
        zeldaGhost = new Block(princesazeldaImage, 18 * tileSize, 6 * tileSize, tileSize, tileSize, tileSize, "zelda");
    }

    private void loadImages() {
        System.out.println("Iniciando carregamento de imagens...");
        try {
            URL bgUrl = getClass().getResource("/sprites/background.png");
            backgroundImage = new ImageIcon(bgUrl).getImage();

            URL wallUrl = getClass().getResource("/sprites/wall.png");
            wallImage = new ImageIcon(wallUrl).getImage();

            URL goblinFUrl = getClass().getResource("/sprites/goblinfacil.gif");
            goblinfacilImage = new ImageIcon(goblinFUrl).getImage();

            URL goblinMUrl = getClass().getResource("/sprites/goblinmedio.gif");
            goblinmedioImage = new ImageIcon(goblinMUrl).getImage();

            URL goblinDUrl = getClass().getResource("/sprites/goblindificil.gif");
            goblindificilImage = new ImageIcon(goblinDUrl).getImage();

            URL goblinBUrl = getClass().getResource("/sprites/goblinboss.gif");
            goblinbossImage = new ImageIcon(goblinBUrl).getImage();

            URL zeldaUrl = getClass().getResource("/sprites/princesazelda.gif");
            princesazeldaImage = new ImageIcon(zeldaUrl).getImage();

            pacmanUpImage = loadImage("/sprites/pacmanUp.png");
            pacmanUp2Image = loadImage("/sprites/pacmanUp2.png");
            pacmanDownImage = loadImage("/sprites/pacmanDown.png");
            pacmanDown2Image = loadImage("/sprites/pacmanDown2.png");
            pacmanLeftImage = loadImage("/sprites/pacmanLeft.png");
            pacmanLeft2Image = loadImage("/sprites/pacmanLeft2.png");
            pacmanRightImage = loadImage("/sprites/pacmanRight.png");
            pacmanRight2Image = loadImage("/sprites/pacmanRight2.png");

            System.out.println("Carregamento de imagens concluído.");
        } catch (Exception e) {
            System.err.println("EXCEÇÃO GERAL AO CARREGAR IMAGENS: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Image loadImage(String path) {
        URL url = getClass().getResource(path);
        return new ImageIcon(url).getImage();
    }

    private void setupUI() {
        System.out.println("Iniciando setup da UI...");
        try {
            URL skullUrl = getClass().getResource("/sprites/Skull.gif");
            ImageIcon skullGifIcon = new ImageIcon(skullUrl);
            gifLabel = new JLabel(skullGifIcon);
            gifLabel.setBounds(0, 0, getWidth(), getHeight());
            gifLabel.setVisible(false);
            add(gifLabel);
            System.out.println("Skull.gif adicionado à UI.");
        } catch (Exception e) {
            System.err.println("EXCEÇÃO GERAL AO CARREGAR Skull.gif na UI: " + e.getMessage());
            e.printStackTrace();
        }

        players = Player.loadRanking();
        System.out.println("Ranking de jogadores carregado.");
    }

    public void loadMap() {
        System.out.println("Iniciando carregamento do mapa...");
        walls = new HashSet<>();
        foods = new HashSet<>();
        ghosts = new ArrayList<>();
        boolean pacmanFound = false;
        zeldaGhost = null; // Zelda não está no mapa inicialmente

        for (int r = 0; r < tileMap.length; r++) {
            String row = tileMap[r];
            for (int c = 0; c < row.length(); c++) {
                char tileMapChar = row.charAt(c);
                int x = c * tileSize;
                int y = r * tileSize;

                if (tileMapChar == 'X') {
                    walls.add(new Block(wallImage, x, y, tileSize, tileSize, tileSize, "wall"));
                } else if (tileMapChar == 'L') {
                    if (pacman == null) {
                        pacman = new Block(pacmanRightImage, x, y, tileSize, tileSize, tileSize, "pacman");
                        pacman.speedMultiplier = 1;
                        pacmanFound = true;
                        System.out.println("Pac-Man inicializado na posição: (" + x + ", " + y + ")");
                    } else {
                        pacman.x = x;
                        pacman.y = y;
                        System.out.println("Pac-Man relocado para: (" + x + ", " + y + ")");
                    }
                }
            }
        }

        if (!pacmanFound) {
            System.err.println("AVISO: Caractere 'L' (Pac-Man) NÃO encontrado no tileMap! Pac-Man pode ser nulo.");
        }
    }

    private void loadWave(int phase) {
        ghosts.clear();

        switch (phase) {
            case 1:
                ghosts.addAll(wave1Goblins);
                System.out.println("Onda 1 (goblins fáceis) carregada.");
                break;
            case 2:
                ghosts.addAll(wave2Goblins);
                System.out.println("Onda 2 (goblins médios) carregada.");
                break;
            case 3:
                ghosts.addAll(wave3Goblins);
                System.out.println("Onda 3 (goblins difíceis) carregada.");
                break;
            case 4:
                ghosts.add(bossGoblin);
                System.out.println("Onda 4 (boss goblin) carregada.");
                break;
            case 5:
                // Zelda aparece somente após derrotar o boss
                if (zeldaGhost != null) {
                    ghosts.add(zeldaGhost);
                    System.out.println("Zelda apareceu!");
                }
                break;
            default:
                System.out.println("Todas as ondas completadas.");
                ghosts.clear();
                break;
        }

        for (Block ghost : ghosts) {
            char newDirection = directions[random.nextInt(directions.length)];
            ghost.updateDirection(newDirection);
            ghost.reset();
        }
    }

    private void initGhosts() {
        System.out.println("Inicializando fantasmas...");
        // Zelda não inicializa aqui, só aparece na última fase
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
        if (pacman != null && pacman.image != null) {
            g.drawImage(pacman.image, pacman.x, pacman.y, pacman.width, pacman.height, null);
        }
        for (Block ghost : ghosts) {
            if (ghost != null && ghost.image != null) {
                g.drawImage(ghost.image, ghost.x, ghost.y, ghost.width, ghost.height, null);
            }
        }
        for (Block wall : walls) {
            if (wall != null && wall.image != null) {
                g.drawImage(wall.image, wall.x, wall.y, wall.width, wall.height, null);
            }
        }
        drawHUD(g);

        gifLabel.setBounds(0, 0, getWidth(), getHeight());
        gifLabel.setVisible(gameOver);

        if (showWinMessage) drawWinMessage(g);
    }

    private void drawHUD(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        int heartsX = tileSize / 2, heartsY = tileSize / 2;
        for (int i = 0; i < lives; i++) g.drawString("❤️", heartsX + i * 24, heartsY);
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        g.drawString("Pontos: " + score, heartsX + lives * 24 + 10, heartsY);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        String phaseText = switch (currentPhase) {
            case 1 -> "Onda 1: Goblins Fáceis Restantes: " + ghosts.size();
            case 2 -> "Onda 2: Goblins Médios Restantes: " + ghosts.size();
            case 3 -> "Onda 3: Goblins Difíceis Restantes: " + ghosts.size();
            case 4 -> "Chefe Final: Goblin Boss";
            case 5 -> "Objetivo Final: Zelda apareceu!";
            default -> "";
        };
        g.drawString(phaseText, getWidth() - 300, 20);
    }

    private void drawWinMessage(Graphics g) {
        String winMessage = "Parabéns pela Jornada";
        Graphics2D g2 = (Graphics2D) g;
        g2.setFont(new Font("Arial Black", Font.BOLD, 40));
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(winMessage);
        int textHeight = fm.getHeight();
        int x = (getWidth() - textWidth) / 2;
        int y = (getHeight() + textHeight) / 2;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(new Color(184, 134, 11));
        g2.drawString(winMessage, x, y - 3);
        g2.drawString(winMessage, x, y + 3);
        g2.setColor(new Color(255, 215, 0));
        g2.drawString(winMessage, x, y);
    }

    public void move() {
        if (questionManager.isQuestionActive() || showWinMessage || gameOver) return;

        int oldX = pacman.x;
        int oldY = pacman.y;

        pacman.x += pacman.velocityX;
        pacman.y += pacman.velocityY;

        if (pacman.x + pacman.width < 0) {
            pacman.x = getWidth();
        } else if (pacman.x > getWidth()) {
            pacman.x = -pacman.width;
        }

        pacman.y = Math.max(0, Math.min(getHeight() - pacman.height, pacman.y));

        boolean collisionDetected = false;
        for (Block wall : walls) {
            if (collision(pacman, wall)) {
                collisionDetected = true;
                break;
            }
        }

        if (collisionDetected) {
            pacman.x = oldX;
            pacman.y = oldY;
        }

        Block collidedGhost = null;
        for (Block ghost : ghosts) {
            int ghostOldX = ghost.x;
            int ghostOldY = ghost.y;

            ghost.x += ghost.velocityX;
            ghost.y += ghost.velocityY;

            if (ghost.x + ghost.width < 0) {
                ghost.x = getWidth();
            } else if (ghost.x > getWidth()) {
                ghost.x = -ghost.width;
            }

            for (Block wall : walls) {
                if (collision(ghost, wall)) {
                    ghost.x = ghostOldX;
                    ghost.y = ghostOldY;
                    ghost.updateDirection(directions[random.nextInt(directions.length)]);
                    break;
                }
            }

            if (collision(ghost, pacman)) {
                collidedGhost = ghost;
            }
        }

        // Verificar colisão direta com Zelda separadamente, sem perguntas
        if (zeldaGhost != null && collision(pacman, zeldaGhost)) {
            showWinMessage = true;
            gameLoop.stop();
            repaint();
            return;
        }

        if (collidedGhost != null) {
            gameLoop.stop();
            questionManager.showQuestion(collidedGhost, (selectedIndex, question, ghost) -> {
                if (question.isCorrect(selectedIndex)) {
                    if (ghost == bossGoblin) {
                        ghosts.remove(ghost);
                        score += 50 * currentPhase;
                        currentPhase++;
                        loadWave(currentPhase); // Avança para a fase 5 onde a Zelda aparece
                        repaint();
                        gameLoop.start();
                        return;
                    }
                    ghosts.remove(ghost);
                    score += 50 * currentPhase;

                    if (ghosts.isEmpty()) {
                        currentPhase++;
                        loadWave(currentPhase);
                    }
                } else {
                    lives--;
                    if (lives == 0) {
                        gameOver = true;
                        gameLoop.stop();
                    } else {
                        resetPositions();
                    }
                }
                repaint();
                if (!gameOver && !showWinMessage) gameLoop.start();
            });
            return;
        }

        animationCounter++;
        if (animationCounter >= animationSpeed) {
            animationToggle = !animationToggle;
            animationCounter = 0;
        }

        switch (pacman.direction) {
            case 'U' -> pacman.image = animationToggle ? pacmanUpImage : pacmanUp2Image;
            case 'D' -> pacman.image = animationToggle ? pacmanDownImage : pacmanDown2Image;
            case 'L' -> pacman.image = animationToggle ? pacmanLeftImage : pacmanLeft2Image;
            case 'R' -> pacman.image = animationToggle ? pacmanRightImage : pacmanRight2Image;
            default -> pacman.image = pacmanRightImage;
        }
    }


    private void showRanking() {
        boolean jogadorExistente = false;
        for (Player p : players) {
            if (p.getName().equalsIgnoreCase(playerName)) {
                if (score > p.getScore()) {
                    p.score = score;
                    p.lives = lives;
                }
                jogadorExistente = true;
                break;
            }
        }
        if (!jogadorExistente) {
            players.add(new Player(playerName, score, lives));
        }
        players.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
        Player.saveRanking(players);

        StringBuilder rankingData = new StringBuilder();
        rankingData.append("Posição\tNome\tPontuação\tVidas\n");
        rankingData.append("--------------------------------------------------------------\n");

        int maxExibir = Math.min(players.size(), 10);
        for (int i = 0; i < maxExibir; i++) {
            Player p = players.get(i);
            String posicao = switch (i) {
                case 0 -> "1º";
                case 1 -> "2º";
                case 2 -> "3º";
                default -> (i + 1) + "º";
            };
            rankingData.append(String.format("%s\t%s\t%d\t%d\n", posicao, p.getName(), p.getScore(), p.getLives()));
        }
        Ranking rankingPanel = new Ranking();
        rankingPanel.setPlayers(players);
        rankingPanel.displayRanking(rankingData.toString());

        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        frame.setContentPane(rankingPanel);
        frame.revalidate();
        frame.repaint();
        rankingPanel.requestFocusInWindow();
    }

    public static boolean collision(Block a, Block b) {
        return a.x < b.x + b.width &&
                a.x + a.width > b.x &&
                a.y < b.y + b.height &&
                a.y + a.height > b.y;
    }

    public void resetPositions() {
        pacman.velocityX = 0;
        pacman.velocityY = 0;
        for (Block ghost : ghosts) {
            ghost.reset();
            ghost.updateDirection(directions[random.nextInt(directions.length)]);
        }
        if (zeldaGhost != null) {
            zeldaGhost.reset();
            zeldaGhost.updateDirection(directions[random.nextInt(directions.length)]);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            if (gd.getFullScreenWindow() == gameFrame) {
                gd.setFullScreenWindow(null);
            }
            gameFrame.dispose();
            return;
        }
        if (gameOver) {
            showRanking();
            return;
        }
        if (showWinMessage) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                showWinMessage = false;
                gameLoop.start();
                repaint();
            }
            return;
        }
        if (questionManager.isQuestionActive()) {
            return;
        }
        if (pacman == null) {
            System.err.println("ERRO: Pac-Man é nulo em keyPressed! Não é possível mover.");
            return;
        }
        char oldDirection = pacman.direction;
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> pacman.updateDirection('U');
            case KeyEvent.VK_DOWN -> pacman.updateDirection('D');
            case KeyEvent.VK_LEFT -> pacman.updateDirection('L');
            case KeyEvent.VK_RIGHT -> pacman.updateDirection('R');
        }
        int testX = pacman.x + pacman.velocityX;
        int testY = pacman.y + pacman.velocityY;
        Rectangle tempPacmanBounds = new Rectangle(testX, testY, pacman.width, pacman.height);
        boolean collisionAfterMoveAttempt = walls.stream()
                .anyMatch(wall -> tempPacmanBounds.intersects(new Rectangle(wall.x, wall.y, wall.width, wall.height)));
        if (collisionAfterMoveAttempt) {
            pacman.direction = oldDirection;
            pacman.updateVelocity();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (gameOver || showWinMessage) {
            showRanking();
        }
    }
}

