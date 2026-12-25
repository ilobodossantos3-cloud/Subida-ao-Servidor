// Módulo: rootaccess.view.ControlPanel
// Propósito: Apresenta o estado e os controlos.
// Aluno: D - Gonçalo Veríssimo
// Revisor: equipa

package rootaccess.view;

import rootaccess.controller.GameController;
import rootaccess.model.Board;
import rootaccess.model.Game;
import rootaccess.model.InvalidDiceValueException;
import rootaccess.model.ManualDice;
import rootaccess.model.Player;
import rootaccess.model.TurnEvent;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Objects;

public class ControlPanel extends JPanel {

    private static final Color BG_DARK = new Color(10, 15, 22);
    private static final Color BG_CARD = new Color(13, 21, 30);
    private static final Color BORDER_CYAN = new Color(25, 95, 110);
    private static final Color TEXT_GREEN = new Color(0, 230, 140);
    private static final Color TEXT_CYAN = new Color(90, 200, 220);
    private static final Color TEXT_ERROR = new Color(255, 110, 110);
    private static final Color TEXT_HINT = new Color(120, 145, 160);

    private static final String CARD_RANDOM = "aleatorio";
    private static final String CARD_MANUAL = "manual";

    private Game game;
    private final GameController controller;
    private final LogPanel logPanel;
    private final Runnable onRestart;
    private final DicePanel dicePanel;
    private final JLabel currentPlayerLabel;
    private final JTextArea positionsArea;
    private final JButton restartButton;
    private final JCheckBox soundToggle;
    private final JPanel rollControls;
    private final CardLayout rollCards;
    private final JButton randomRollButton;
    private final JTextField manualField;
    private final JButton manualRollButton;
    private final JLabel diceTitle;
    private final JLabel feedbackLabel;
    private boolean animating;
    private boolean manualMode;

    public ControlPanel(GameController controller, LogPanel logPanel, Runnable onRestart) {
        this.controller = Objects.requireNonNull(controller, "O controlador é obrigatório");
        this.game = controller.getGame();
        this.logPanel = Objects.requireNonNull(logPanel, "O registo é obrigatório");
        this.onRestart = Objects.requireNonNull(onRestart, "A ação de reinício é obrigatória");

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(BG_DARK);

        currentPlayerLabel = new JLabel("> -");
        currentPlayerLabel.setFont(new Font("Monospaced", Font.BOLD, 15));
        currentPlayerLabel.setForeground(TEXT_GREEN);
        add(createInfoCard(cardTitle("Jogador Atual"), currentPlayerLabel));
        add(Box.createVerticalStrut(8));

        dicePanel = new DicePanel(this::onDieClicked);
        dicePanel.setPreferredSize(new Dimension(210, 150));

        randomRollButton = createStyledButton("Lançar dado (aleatório)");
        randomRollButton.addActionListener(event -> rollRandom());
        JPanel randomCard = new JPanel(new BorderLayout());
        randomCard.setBackground(BG_CARD);
        randomCard.add(randomRollButton, BorderLayout.CENTER);

        manualField = new JTextField(3);
        manualField.setFont(new Font("Monospaced", Font.BOLD, 14));
        manualField.setToolTipText("Escreve um inteiro de 1 a 6 e carrega em Enter");
        manualField.getAccessibleContext().setAccessibleName("Valor do dado (1 a 6)");
        manualField.addActionListener(event -> rollManual());
        manualRollButton = createStyledButton("Lançar");
        manualRollButton.addActionListener(event -> rollManual());
        manualRollButton.setMaximumSize(null);
        JLabel manualLabel = new JLabel("Valor (1-6):");
        manualLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        manualLabel.setForeground(TEXT_CYAN);
        JPanel manualCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        manualCard.setBackground(BG_CARD);
        manualCard.add(manualLabel);
        manualCard.add(manualField);
        manualCard.add(manualRollButton);

        rollCards = new CardLayout();
        rollControls = new JPanel(rollCards);
        rollControls.setBackground(BG_CARD);
        rollControls.add(randomCard, CARD_RANDOM);
        rollControls.add(manualCard, CARD_MANUAL);

        feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("SansSerif", Font.BOLD, 11));

        JPanel diceBox = new JPanel();
        diceBox.setLayout(new BoxLayout(diceBox, BoxLayout.Y_AXIS));
        diceBox.setBackground(BG_CARD);
        for (JComponent part : new JComponent[]{dicePanel, rollControls, feedbackLabel}) {
            part.setAlignmentX(Component.LEFT_ALIGNMENT);
            diceBox.add(part);
        }
        diceTitle = cardTitle("Dado");
        add(createInfoCard(diceTitle, diceBox));
        add(Box.createVerticalStrut(8));

        positionsArea = new JTextArea(4, 20);
        positionsArea.setEditable(false);
        positionsArea.setBackground(BG_CARD);
        positionsArea.setForeground(TEXT_CYAN);
        positionsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(createInfoCard(cardTitle("Posição Atual (Casas 0-50)"), positionsArea));
        add(Box.createVerticalStrut(8));

        JPanel controlsBox = new JPanel();
        controlsBox.setLayout(new BoxLayout(controlsBox, BoxLayout.Y_AXIS));
        controlsBox.setBackground(BG_CARD);
        controlsBox.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_CYAN, 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel controlsTitle = new JLabel("Controlos");
        controlsTitle.setFont(new Font("Monospaced", Font.BOLD, 13));
        controlsTitle.setForeground(TEXT_CYAN);
        controlsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlsBox.add(controlsTitle);
        controlsBox.add(Box.createVerticalStrut(8));

        soundToggle = new JCheckBox("Sons ligados", true);
        soundToggle.setFont(new Font("Monospaced", Font.PLAIN, 12));
        soundToggle.setForeground(TEXT_CYAN);
        soundToggle.setBackground(BG_CARD);
        soundToggle.setFocusPainted(false);
        soundToggle.addActionListener(event -> {
            SoundEffects.setEnabled(soundToggle.isSelected());
            if (soundToggle.isSelected()) {
                SoundEffects.playClick();
            }
        });
        controlsBox.add(soundToggle);
        controlsBox.add(Box.createVerticalStrut(8));

        restartButton = createStyledButton("↻ Reiniciar");
        restartButton.addActionListener(event -> {
            SoundEffects.playClick();
            this.onRestart.run();
        });
        JButton quitButton = createStyledButton("Sair");
        quitButton.addActionListener(event -> System.exit(0));
        JPanel buttonsRow = new JPanel(new GridLayout(1, 2, 6, 0));
        buttonsRow.setBackground(BG_CARD);
        buttonsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        buttonsRow.add(restartButton);
        buttonsRow.add(quitButton);
        controlsBox.add(buttonsRow);

        add(controlsBox);
        configureDiceMode();
        refreshState();
    }

    public void setGame(Game game) {
        this.game = Objects.requireNonNull(game, "O jogo é obrigatório");
        dicePanel.reset();
        animating = false;
        configureDiceMode();
        clearFeedback();
        manualField.setText("");
        refreshState();
        focusRollControl();
    }

    private void configureDiceMode() {
        manualMode = game != null && game.getDice() instanceof ManualDice;
        rollCards.show(rollControls, manualMode ? CARD_MANUAL : CARD_RANDOM);
        dicePanel.setIdleCaption(manualMode ? "ESCREVE 1-6" : "CLICA NO DADO");
        diceTitle.setText(manualMode ? "Dado · modo manual" : "Dado · modo aleatório");
    }

    public void setAnimating(boolean animating, TurnEvent event) {
        this.animating = animating;
        refreshState();
        if (animating && event != null) {
            currentPlayerLabel.setText("> " + event.getPlayer().getAvatar().getGlyph() + " "
                    + event.getPlayer().getName() + " a jogar...");
        } else if (!animating) {
            focusRollControl();
        }
    }

    public void showRoll(TurnEvent event, Runnable then) {
        dicePanel.showResult(event.getDice(), !manualMode, then);
    }

    private void onDieClicked() {
        if (manualMode) {
            showHint("Escreve um valor de 1 a 6 no campo e carrega em Lançar.");
            manualField.requestFocusInWindow();
        } else {
            rollRandom();
        }
    }

    private void rollRandom() {
        playTurn(null);
    }

    private void rollManual() {
        playTurn(manualField.getText());
    }

    /** Evita jogadas durante animações e mantém o estado intacto perante entrada inválida. */
    private void playTurn(String manualInput) {
        if (animating) {
            return;
        }
        Player current = game.getCurrentPlayer();
        try {
            controller.playTurn(manualInput);
            clearFeedback();
            manualField.setText("");
        } catch (InvalidDiceValueException ex) {
            showError(ex.getMessage());
            logPanel.append("ENTRADA INVÁLIDA: " + ex.getMessage()
                    + " O estado do jogo não mudou; continua a vez de "
                    + (current == null ? "-" : current.getName()) + ".");
            SoundEffects.playDenied();
            manualField.selectAll();
            manualField.requestFocusInWindow();
        } catch (IllegalStateException ex) {
            logPanel.append("AVISO: " + ex.getMessage());
        }
    }

    /** Sincroniza os controlos com o estado da partida e com o turno ativo. */
    public void refreshState() {
        boolean finished = game.getResult() != null;
        boolean hasPlayers = !game.getPlayers().isEmpty();
        boolean canRoll = hasPlayers && !finished && !animating && !game.isAwaitingFirewall();
        dicePanel.setInteractionEnabled(canRoll);
        randomRollButton.setEnabled(canRoll);
        manualField.setEnabled(canRoll);
        manualRollButton.setEnabled(canRoll);
        restartButton.setEnabled(!animating);

        Player current = game.getCurrentPlayer();
        if (finished) {
            currentPlayerLabel.setText("> Jogo Terminado");
        } else if (current != null) {
            currentPlayerLabel.setText(current.getAvatar().getGlyph() + " "
                    + current.getName() + " (Ronda " + game.getRound()
                    + "/" + Game.MAX_ROUNDS + ")");
        } else {
            currentPlayerLabel.setText("> -");
        }

        if (!animating) {
            refreshPositions();
        }
    }

    public void refreshPositions() {
        StringBuilder positions = new StringBuilder();
        List<Player> players = game.getPlayers();
        for (Player player : players) {
            positions.append("> ").append(player.getAvatar().getGlyph()).append(' ')
                    .append(player.getName())
                    .append(": Casa ").append(player.getPosition()).append(" / ")
                    .append(Board.SIZE).append('\n');
        }
        positionsArea.setText(positions.toString().trim());
    }

    private void focusRollControl() {
        if (manualMode) {
            manualField.requestFocusInWindow();
        } else {
            dicePanel.requestFocusInWindow();
        }
    }

    private void showError(String message) {
        feedbackLabel.setForeground(TEXT_ERROR);
        feedbackLabel.setText("<html>" + escapeHtml(message) + "</html>");
    }

    private void showHint(String message) {
        feedbackLabel.setForeground(TEXT_HINT);
        feedbackLabel.setText("<html>" + escapeHtml(message) + "</html>");
    }

    private void clearFeedback() {
        if (manualMode) {
            showHint("Escreve 1-6 e carrega em Lançar (ou Enter).");
        } else {
            feedbackLabel.setText(" ");
        }
    }

    /** Escapa texto dinâmico antes de o inserir no conteúdo HTML das mensagens. */
    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private JLabel cardTitle(String text) {
        JLabel titleLabel = new JLabel(text);
        titleLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        titleLabel.setForeground(TEXT_CYAN);
        return titleLabel;
    }

    private JPanel createInfoCard(JLabel titleLabel, JComponent content) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_CYAN, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Monospaced", Font.BOLD, 12));
        button.setBackground(new Color(16, 34, 48));
        button.setForeground(TEXT_CYAN);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_CYAN, 1, true),
                new EmptyBorder(7, 12, 7, 12)
        ));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }
}