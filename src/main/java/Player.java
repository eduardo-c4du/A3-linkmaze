package src.main.java;

import java.io.*;
import java.util.ArrayList;

public class Player {
    String name;
    int score;
    int lives;

    public Player(String name, int score, int lives) {
        this.name = name;
        this.score = score;
        this.lives = lives;
    }

    // Getters
    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public int getLives() {
        return lives;
    }

    // Método para salvar o ranking em um arquivo
    public static void saveRanking(ArrayList<Player> players) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("ranking.txt"))) {
            for (Player player : players) {
                writer.write(player.getName() + "," + player.getScore() + "," + player.getLives());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Método para carregar o ranking de um arquivo
    public static ArrayList<Player> loadRanking() {
        ArrayList<Player> players = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("ranking.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 3) {
                    String name = data[0];
                    int score = Integer.parseInt(data[1]);
                    int lives = Integer.parseInt(data[2]);
                    players.add(new Player(name, score, lives));
                }
            }
        } catch (IOException e) {
            // Se arquivo não existir ou erro, retorna ranking vazio
            // e imprime stacktrace somente se quiser debugar
            // e.printStackTrace();
        }
        return players;
    }
}
