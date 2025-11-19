package src.main.java;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class Menu extends JPanel implements ActionListener {
    private JComboBox<String> playerSelectCombo; // Lista para selecionar jogador existente
    private JButton loginButton;                  // botão para fazer login com a conta selecionada
    private JButton registerButton;               // botão para criar nova conta
    private JButton deleteButton;                 // botão para apagar conta
    private JFrame parentFrame;
    private BufferedImage backgroundImage;

    private JTextField newNameField;
    private JTextField newUsernameField;
    private JTextField newEmailField;
    private JPasswordField newAccessCodeField;
    private JPanel registerPanel;

    private ArrayList<PlayerLogin> players; // Lista de perfis

    public Menu(JFrame frame) {
        this.parentFrame = frame;
        setLayout(new GridBagLayout());
        setBackground(new Color(2, 25, 2, 220));

        loadPlayers();
        setupBackground();
        setupLoginUI();
        setupRegisterUI();
        setFocusable(true);
    }

    private void loadPlayers() {
        players = PlayerLogin.loadLoginData(); // Carrega os dados dos jogadores
        if (players == null) {
            players = new ArrayList<>();
        }
    }

    private void setupBackground() {
        try {
            backgroundImage = ImageIO.read(new File("./src/main/resources/sprites/imagem menu 7.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setupLoginUI() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel selectLabel = new JLabel("Selecione ou crie uma conta:");
        selectLabel.setForeground(new Color(255, 255, 224));
        selectLabel.setFont(new Font("Serif", Font.BOLD, 22));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        add(selectLabel, gbc);

        playerSelectCombo = new JComboBox<>();
        for (PlayerLogin p : players) {
            playerSelectCombo.addItem(p.getName());
        }
        playerSelectCombo.setBackground(new Color(2, 25, 2, 220));
        playerSelectCombo.setForeground(new Color(255, 255, 224));
        playerSelectCombo.setFont(new Font("Serif", Font.BOLD, 18));
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        add(playerSelectCombo, gbc);

        loginButton = new JButton("Login");
        styleButton(loginButton);
        loginButton.addActionListener(e -> loginWithSelectedUser ());

        deleteButton = new JButton("Apagar Conta");
        styleButton(deleteButton);
        deleteButton.addActionListener(e -> deleteSelectedAccount());

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(loginButton);
        buttonPanel.add(deleteButton);

        gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.NONE;
        add(buttonPanel, gbc);

        registerButton = new JButton("Nova Conta");
        styleButton(registerButton);
        registerButton.addActionListener(e -> toggleRegisterPanel(true));
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        add(registerButton, gbc);
    }

    private void setupRegisterUI() {
        registerPanel = new JPanel();
        registerPanel.setLayout(new GridBagLayout());
        registerPanel.setBackground(new Color(8, 66, 8, 220));
        registerPanel.setVisible(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel nameLabel = new JLabel("Nome:");
        nameLabel.setForeground(new Color(255, 255, 224));
        gbc.gridx = 0;
        gbc.gridy = 0;
        registerPanel.add(nameLabel, gbc);

        newNameField = new JTextField(20);
        gbc.gridx = 1;
        registerPanel.add(newNameField, gbc);

        JLabel usernameLabel = new JLabel("Nome de usuário:");
        usernameLabel.setForeground(new Color(255, 255, 224));
        gbc.gridx = 0;
        gbc.gridy = 1;
        registerPanel.add(usernameLabel, gbc);

        newUsernameField = new JTextField(20);
        gbc.gridx = 1;
        registerPanel.add(newUsernameField, gbc);

        JLabel emailLabel = new JLabel("E-mail:");
        emailLabel.setForeground(new Color(255, 255, 224));
        gbc.gridx = 0;
        gbc.gridy = 2;
        registerPanel.add(emailLabel, gbc);

        newEmailField = new JTextField(20);
        gbc.gridx = 1;
        registerPanel.add(newEmailField, gbc);

        JLabel accessCodeLabel = new JLabel("Código de acesso:");
        accessCodeLabel.setForeground(new Color(255, 255, 224));
        gbc.gridx = 0;
        gbc.gridy = 3;
        registerPanel.add(accessCodeLabel, gbc);

        newAccessCodeField = new JPasswordField(20);
        gbc.gridx = 1;
        registerPanel.add(newAccessCodeField, gbc);

        JButton createAccountButton = new JButton("Criar Conta");
        styleButton(createAccountButton);
        gbc.gridx = 0;
        gbc.gridy = 4;
        registerPanel.add(createAccountButton, gbc);
        createAccountButton.addActionListener(e -> createNewAccount());

        JButton cancelRegisterButton = new JButton("Cancelar");
        styleButton(cancelRegisterButton);
        gbc.gridx = 1;
        registerPanel.add(cancelRegisterButton, gbc);
        cancelRegisterButton.addActionListener(e -> toggleRegisterPanel(false));

        GridBagConstraints registerGbc = new GridBagConstraints();
        registerGbc.gridx = 0;
        registerGbc.gridy = 4;
        registerGbc.gridwidth = 3;
        registerGbc.insets = new Insets(10, 10, 0, 10);
        registerGbc.anchor = GridBagConstraints.CENTER;
        add(registerPanel, registerGbc);
    }

    private void toggleRegisterPanel(boolean show) {
        registerPanel.setVisible(show);
        loginButton.setEnabled(!show);
        registerButton.setEnabled(!show);
        deleteButton.setEnabled(!show);
        playerSelectCombo.setEnabled(!show);
        if (show) {
            newNameField.requestFocusInWindow();
        }
    }

    private void createNewAccount() {
        String name = newNameField.getText().trim();
        String username = newUsernameField.getText().trim();
        String email = newEmailField.getText().trim();
        String accessCode = new String(newAccessCodeField.getPassword()).trim();

        if (name.isEmpty() || username.isEmpty() || email.isEmpty() || accessCode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos para criar a conta.", "Erro", JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (PlayerLogin p : players) {
            if (p.getUsername().equalsIgnoreCase(username)) {
                JOptionPane.showMessageDialog(this, "Nome de usuário já existe. Escolha outro.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        PlayerLogin newPlayer = new PlayerLogin(name, username, email, accessCode);
        players.add(newPlayer);
        PlayerLogin.saveLoginData(players);

        JOptionPane.showMessageDialog(this, "Conta criada com sucesso! Faça login para jogar.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);

        newNameField.setText("");
        newUsernameField.setText("");
        newEmailField.setText("");
        newAccessCodeField.setText("");
        toggleRegisterPanel(false);

        refreshPlayerSelectCombo();
    }

    private void loginWithSelectedUser () {
        int selectedIndex = playerSelectCombo.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um jogador para continuar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        PlayerLogin selectedPlayer = players.get(selectedIndex);
        String accessCodeInput = JOptionPane.showInputDialog(this, "Digite o código de acesso para " + selectedPlayer.getName() + ":");
        if (accessCodeInput == null) return; // Cancelado

        if (!accessCodeInput.equals(selectedPlayer.getAccessCode())) {
            JOptionPane.showMessageDialog(this, "Código de acesso incorreto.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Bem-vindo, " + selectedPlayer.getName() + "!\nEmail: " + selectedPlayer.getEmail(), "Login realizado", JOptionPane.INFORMATION_MESSAGE);

        parentFrame.dispose();
        App.startGame(selectedPlayer.getName());
    }

    private void deleteSelectedAccount() {
        int selectedIndex = playerSelectCombo.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um jogador para apagar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PlayerLogin selectedPlayer = players.get(selectedIndex);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja apagar a conta de: " + selectedPlayer.getName() + "?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            players.remove(selectedIndex);
            PlayerLogin.saveLoginData(players);

            refreshPlayerSelectCombo();

            JOptionPane.showMessageDialog(this, "Conta removida com sucesso.", "Removido", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void refreshPlayerSelectCombo() {
        playerSelectCombo.removeAllItems();
        for (PlayerLogin p : players) {
            playerSelectCombo.addItem(p.getName());
        }
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Serif", Font.BOLD, 18));
        button.setForeground(new Color(255, 255, 224));
        button.setBackground(new Color(8, 66, 8, 220));
        button.setOpaque(true);
        button.setBorder(BorderFactory.createLineBorder(new Color(175, 161, 45, 250), 2));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Usamos listeners lambda, não usaremos aqui
    }
}

