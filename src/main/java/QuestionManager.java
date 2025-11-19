package src.main.java;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;
import java.util.List;
import java.util.ArrayList;
import javax.swing.Timer; // Importante para o Timer do Swing

public class QuestionManager {
    private List<Question> questions;
    private List<Question> originalQuestions;
    private QuestionPanel questionPanel;
    private boolean isQuestionActive = false;
    public Block currentCollidedGhost;
    private int boardWidth;
    private int boardHeight;

    public QuestionManager(int boardWidth, int boardHeight) {
        this.boardWidth = boardWidth;
        this.boardHeight = boardHeight;
        loadQuestions();
        questionPanel = new QuestionPanel();
        questionPanel.setVisible(false);
    }

    private void loadQuestions() {
        originalQuestions = new ArrayList<>();
        originalQuestions.add(new Question("Qual modificador exige que o nome do arquivo seja igual ao nome da classe?", new String[]{"private", "public", "static"}, 1));
        originalQuestions.add(new Question("Java é uma linguagem:", new String[]{"Dinamicamente tipada", "Fortemente tipada", "Fracamente tipada"}, 1));
        originalQuestions.add(new Question("No comando java MyClass test, qual é o primeiro argumento de linha de comando?", new String[]{"test", "MyClass", "java"}, 0));
        originalQuestions.add(new Question("Qual é a forma de reutilização de software em que uma nova classe adquire membros de uma classe existente e adiciona novas capacidades?", new String[]{"Encapsulamento", "Polimorfismo", "Herança"}, 2));
        originalQuestions.add(new Question("Como é chamado o pacote em que as classes compiladas no mesmo diretório são colocadas em Java?", new String[]{"Pacote global", "Pacote padrão", "Pacote raiz"}, 1));
        originalQuestions.add(new Question("Quando não se sabe quantas vezes um conjunto de instruções será repetido, qual tipo de valor pode ser utilizado para terminar a repetição?", new String[]{"Valor padrão", "Valor constante", "Valor sentinela"}, 2));
        originalQuestions.add(new Question("Qual estrutura permite percorrer os elementos de um array sem usar um contador explícito?", new String[]{"For aprimorado", "While tradicional", "Do-while"}, 0));
        originalQuestions.add(new Question("Quando um objeto de uma subclasse é instanciado, ocorre automaticamente uma chamada a um construtor da superclasse. Como essa chamada é realizada em Java?", new String[]{"Apenas por meio da palavra-chave super(), que deve ser chamada explicitamente em todas as subclasses.", "Não ocorre nenhuma chamada automática ao construtor da superclasse, sendo necessário criá-la manualmente em todas as subclasses.", "Implícita ou explicitamente, e se não for chamada explicitamente, o construtor padrão da superclasse é invocado automaticamente."}, 2));
        originalQuestions.add(new Question("Métodos que realizam tarefas comuns e não exigem a criação de objetos são chamados de:", new String[]{"Dinãmicos", "Estáticos", "Virtuais"}, 1));
        originalQuestions.add(new Question("Em Java, qual das seguintes opções descreve corretamente os tipos de instruções usadas para controlar repetições por contador e por sentinela?", new String[]{"Instruções do-while são usadas para repetição controlada por contador, enquanto instruções for são usadas para repetição controlada por sentinela.", "Instruções while são usadas para repetição controlada por contador, enquanto instruções do-while são usadas para repetição controlada por sentinela.", "Instruções for são usadas para repetição controlada por contador, enquanto instruções while são usadas para repetição controlada por sentinela."}, 2));
        questions = new ArrayList<>(originalQuestions);
    }

    public void showQuestion(Block collidedGhost, QuestionAnswerCallback callback) {
        if (questions.isEmpty()) {
            questions = new ArrayList<>(originalQuestions);
        }

        currentCollidedGhost = collidedGhost;
        isQuestionActive = true;

        Question q = questions.get(0);
        questionPanel.displayQuestion(q, e -> {
            int selectedIndex = Integer.parseInt(e.getActionCommand());
            questionPanel.setVisible(false);

            callback.onAnswer(selectedIndex, q, currentCollidedGhost);

            if (q.isCorrect(selectedIndex)) {
                questions.remove(0); // Remove a pergunta atual se a resposta estiver correta
            }

            isQuestionActive = false;
            currentCollidedGhost = null;
        });
        questionPanel.setVisible(true);
    }

    public boolean isQuestionActive() {
        return isQuestionActive;
    }

    public QuestionPanel getQuestionPanel() {
        return questionPanel;
    }

    public interface QuestionAnswerCallback {
        void onAnswer(int selectedIndex, Question question, Block collidedGhost);
    }

    public static class Question {
        String questionText;
        String[] options;
        int correctIndex;

        public Question(String questionText, String[] options, int correctIndex) {
            this.questionText = questionText;
            this.options = options;
            this.correctIndex = correctIndex;
        }

        public boolean isCorrect(int index) {
            return index == correctIndex;
        }
    }

    public class QuestionPanel extends JPanel {
        private JTextArea questionTextArea;
        private JButton[] optionButtons;
        private int selectedIndex = 0;
        private Question currentQuestion;
        private ActionListener answerListener;

        private final Color _COLOR = new Color(239, 201, 78);
        private final Color _BROWN = new Color(60, 30, 10);
        private final Color LIGHT_GOLD = new Color(2, 64, 17);
        private final Color BORDER_COLOR = new Color(248, 229, 59, 250);

        private boolean isNavigating = false; // Controle para evitar navegação rápida

        public QuestionPanel() {
            setLayout(new BorderLayout(10, 20));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            questionTextArea = new JTextArea();
            questionTextArea.setEditable(false);
            questionTextArea.setLineWrap(true);
            questionTextArea.setWrapStyleWord(true);
            questionTextArea.setFont(new Font("Times New Roman", Font.BOLD, 16));
            questionTextArea.setForeground(_BROWN);
            questionTextArea.setBackground(new Color(255, 255, 255, 200));
            questionTextArea.setMargin(new Insets(10, 15, 10, 15));

            JScrollPane scrollPane = new JScrollPane(questionTextArea);
            scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
            scrollPane.setOpaque(false);
            scrollPane.getViewport().setOpaque(false);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            add(scrollPane, BorderLayout.CENTER);

            JPanel buttonsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
            buttonsPanel.setOpaque(false);
            buttonsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

            optionButtons = new JButton[3];

            for (int i = 0; i < 3; i++) {
                optionButtons[i] = createZeldaStyleButton();
                buttonsPanel.add(optionButtons[i]);
            }
            add(buttonsPanel, BorderLayout.SOUTH);

            // Adiciona um KeyListener para gerenciar a navegação
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    // Importante: Checa se a pergunta está ativa E se não estamos no meio de uma navegação
                    if (isQuestionActive && !isNavigating) {
                        isNavigating = true; // Ativa o bloqueio de navegação

                        int keyCode = e.getKeyCode();
                        if (keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_UP) {
                            selectPrevious();
                        } else if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_DOWN) {
                            selectNext();
                        } else if (keyCode == KeyEvent.VK_ENTER) {
                            confirmSelection();
                            // Não precisa de timer para ENTER, pois ele já vai fechar o painel
                            isNavigating = false; // Desativa o bloqueio imediatamente para ENTER
                            return; // Sai do método keyPressed
                        }

                        // Define um timer para desativar o controle de navegação após um pequeno delay
                        // Diminuímos o tempo para tornar a navegação mais responsiva
                        new Timer(100, new ActionListener() { // <<< Mudei de 200 para 100 milissegundos
                            @Override
                            public void actionPerformed(ActionEvent evt) {
                                isNavigating = false; // Desativa o controle de navegação
                                ((Timer) evt.getSource()).stop(); // Para o timer
                            }
                        }).start();
                    }
                }
            });
            setFocusable(true); // Permite que o painel receba foco para capturar eventos de teclado
        }

        private JButton createZeldaStyleButton() {
            JButton button = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g.create();

                    if (getModel().isPressed()) {
                        g2d.setColor(_COLOR.darker());
                    } else if (getModel().isRollover()) {
                        g2d.setColor(_COLOR.brighter());
                    } else {
                        g2d.setColor(_COLOR);
                    }
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                    g2d.setStroke(new BasicStroke(2));
                    g2d.setColor(_BROWN);
                    g2d.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
                    g2d.dispose();

                    super.paintComponent(g);
                }
            };

            button.setFont(new Font("Times New Roman", Font.PLAIN, 14));
            button.setForeground(_BROWN);
            button.setHorizontalAlignment(SwingConstants.CENTER);
            button.setVerticalAlignment(SwingConstants.CENTER);
            button.setContentAreaFilled(false);
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));

            button.addActionListener(e -> {
                // Desabilita todos os botões enquanto processa a resposta
                for (JButton btn : optionButtons) {
                    btn.setEnabled(false);
                }
                confirmSelection(); // Chama a confirmação da seleção
            });

            return button;
        }

        public void displayQuestion(Question q, ActionListener listener) {
            this.currentQuestion = q;
            this.answerListener = listener;

            questionTextArea.setText(q.questionText);
            questionTextArea.setCaretPosition(0);

            for (int i = 0; i < q.options.length; i++) {
                optionButtons[i].setText("<html><center>" + q.options[i] + "</center></html>");
                optionButtons[i].setEnabled(true); // Habilita os botões ao exibir a pergunta
            }

            adjustPanelSize(); // Chama o método para ajustar o tamanho do painel
            selectedIndex = 0;
            highlightSelection();
            setVisible(true);

            // MUITO IMPORTANTE: Garante que o painel tenha foco para receber eventos de teclado
            // Isso deve ser chamado APÓS o painel se tornar visível e ter seus componentes prontos.
            SwingUtilities.invokeLater(() -> requestFocusInWindow());

            repaint();
        }

        private void adjustPanelSize() {
            int maxWidth = 550;
            questionTextArea.setSize(maxWidth - 30, Short.MAX_VALUE);
            int questionHeight = questionTextArea.getPreferredSize().height;

            int buttonHeight = 0;
            for (JButton button : optionButtons) {
                buttonHeight = Math.max(buttonHeight, button.getPreferredSize().height);
            }

            // Calcule a altura total com um padding confortável
            int totalHeight = questionHeight + buttonHeight + 350; // Ajuste o valor para dar mais espaço vertical
            int y = (boardHeight - totalHeight) / 2; // Centraliza verticalmente o painel
            if (y < 0) y = 0; // Garante que o painel não saia da tela

            // Centraliza horizontalmente e verticalmente
            setBounds((boardWidth - maxWidth) / 2, y, maxWidth, totalHeight);

            // Ajuste o tamanho preferido do questionTextArea
            questionTextArea.setPreferredSize(new Dimension(maxWidth - 30, questionHeight));
        }

        private void highlightSelection() {
            for (int i = 0; i < optionButtons.length; i++) {
                if (i == selectedIndex) {
                    optionButtons[i].setForeground(LIGHT_GOLD);
                    optionButtons[i].setFont(new Font("Times New Roman", Font.BOLD, 15));
                } else {
                    optionButtons[i].setForeground(_BROWN);
                    optionButtons[i].setFont(new Font("Times New Roman", Font.PLAIN, 14));
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            g2d.setColor(new Color(_COLOR.getRed(), _COLOR.getGreen(), _COLOR.getBlue(), 220));
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

            g2d.setStroke(new BasicStroke(3));
            g2d.setColor(BORDER_COLOR);
            g2d.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 15, 15);
        }

        public void selectNext() {
            selectedIndex = (selectedIndex + 1) % optionButtons.length; // Navega para a próxima opção
            highlightSelection();
            repaint();
        }

        public void selectPrevious() {
            selectedIndex = (selectedIndex - 1 + optionButtons.length) % optionButtons.length; // Navega para a opção anterior
            highlightSelection();
            repaint();
        }

        public void confirmSelection() {
            if (answerListener != null && currentQuestion != null) {
                ActionEvent event = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, String.valueOf(selectedIndex));
                answerListener.actionPerformed(event);
            }
        }

        public Color get_COLOR() {
            return _COLOR;
        }
    }
}