package src.main.java;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;

public class Ranking extends JPanel implements KeyListener {
    private JLabel titleLabel;
    private JTextArea rankingArea;
    private JButton backButton;
    private JButton clearNamesButton;
    private ArrayList<Player> players;

    public Ranking() {
        setLayout(new BorderLayout());
        titleLabel = new JLabel("Ranking", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 36));
        titleLabel.setForeground(new Color(175, 161, 45));
        add(titleLabel, BorderLayout.NORTH);

        rankingArea = new JTextArea();
        rankingArea.setFont(new Font("Serif", Font.PLAIN, 24));
        rankingArea.setEditable(false);
        rankingArea.setBackground(new Color(34, 85, 34));
        rankingArea.setForeground(new Color(255, 255, 224));
        rankingArea.setMargin(new Insets(15, 15, 15, 15));
        add(new JScrollPane(rankingArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(8, 66, 8));

        clearNamesButton = new JButton("Limpar Nomes");
        styleButton(clearNamesButton);
        clearNamesButton.addActionListener(e -> clearRanking());
        buttonPanel.add(clearNamesButton);

        backButton = new JButton("Voltar ao Menu");
        styleButton(backButton);
        backButton.addActionListener(e -> backToMenu());
        buttonPanel.add(backButton);

        add(buttonPanel, BorderLayout.SOUTH);

        setBackground(new Color(8, 66, 8));
        setFocusable(true);
        addKeyListener(this);

        players = new ArrayList<>();
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Serif", Font.BOLD, 24));
        button.setForeground(new Color(255, 255, 224));
        button.setBackground(new Color(8, 66, 8, 220));
        button.setOpaque(true);
        button.setBorder(BorderFactory.createLineBorder(new Color(175, 161, 45, 250), 3));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(50, 120, 50, 230));
                button.setForeground(new Color(255, 255, 200));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(34, 85, 34, 220));
                button.setForeground(new Color(255, 255, 224));
            }
        });

        button.setPreferredSize(new Dimension(220, 60));
    }

    public void setPlayers(ArrayList<Player> players) {
        this.players = players;
    }

    public void displayRanking(String rankingData) {
        // Exibe os dados formatados do ranking
        rankingArea.setText(rankingData);
    }

    private void backToMenu() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        frame.setContentPane(new Menu(frame));
        frame.revalidate();
        frame.repaint();
        frame.getContentPane().requestFocusInWindow();
    }

    private void clearRanking() {
        // Apagar arquivo ranking.txt para limpar nomes e pontuações
        File rankingFile = new File("ranking.txt");
        if (rankingFile.exists()) {
            if (rankingFile.delete()) {
                players.clear();
                displayRanking("Ranking limpo. Nenhum jogador registrado.");
                JOptionPane.showMessageDialog(this, "Ranking foi limpo com sucesso!", "Limpar Ranking", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Falha ao tentar limpar o ranking.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            players.clear();
            displayRanking("Ranking vazio. Nenhum jogador registrado.");
            JOptionPane.showMessageDialog(this, "Ranking já está vazio.", "Limpar Ranking", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Não faz nada
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            backToMenu();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        // Não faz nada
    }
}
