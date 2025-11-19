package src.main.java;

import java.io.*;
import java.util.ArrayList;

public class PlayerLogin {
    private String name;
    private String username;
    private String email;
    private String accessCode;

    public PlayerLogin(String name, String username, String email, String accessCode) {
        this.name = name;
        this.username = username;
        this.email = email;
        this.accessCode = accessCode;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getAccessCode() {
        return accessCode;
    }

    // Método para salvar os dados de login em um arquivo
    public static void saveLoginData(ArrayList<PlayerLogin> players) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("login.txt"))) {
            for (PlayerLogin player : players) {
                writer.write(player.getName() + "," + player.getUsername() + "," + player.getEmail() + "," + player.getAccessCode());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Método para carregar os dados de login de um arquivo
    public static ArrayList<PlayerLogin> loadLoginData() {
        ArrayList<PlayerLogin> players = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("login.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 4) {
                    String name = data[0];
                    String username = data[1];
                    String email = data[2];
                    String accessCode = data[3];
                    players.add(new PlayerLogin(name, username, email, accessCode));
                }
            }
        } catch (IOException e) {
            // Se arquivo não existir ou erro, retorna lista vazia
            // e imprime stacktrace somente se quiser debugar
            // e.printStackTrace();
        }
        return players;
    }
}
