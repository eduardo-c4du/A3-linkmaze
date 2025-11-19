package src.main.java;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        // Cria a janela principal do menu
        JFrame frame = new JFrame("LINK-MAZE: UMA AVENTURA EDUCATIVA NO ENSINO DE JAVA");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(630, 710);
        frame.setLocationRelativeTo(null); // Centraliza a janela na tela
        frame.add(new Menu(frame)); // Passa a referência da janela do menu
        frame.setVisible(true); // Torna a janela visível
    }

    public static void startGame(String playerName) {
        // Lógica para iniciar o jogo
        JFrame gameFrame = new JFrame("Pac-Man Game");
        gameFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Fecha apenas a janela do jogo
        gameFrame.setResizable(false); // Jogos 2D fixos geralmente não são redimensionáveis para evitar distorção

        PacMan pacManPanel = new PacMan(playerName, gameFrame); // Passa o frame para o PacMan
        gameFrame.add(pacManPanel); // Adiciona o painel PacMan ao frame

        // Define o tamanho da janela explicitamente
        int desiredWidth = 1000; // Valor menor que 1280
        int desiredHeight = 700; // Valor menor que 960

        gameFrame.setSize(desiredWidth, desiredHeight); // Define o tamanho da janela
        gameFrame.setLocationRelativeTo(null); // Centraliza a janela na tela

        gameFrame.setVisible(true); // Torna a janela do jogo visível
        pacManPanel.requestFocusInWindow(); // Garante que o painel tenha foco para eventos de teclado
    }
}

