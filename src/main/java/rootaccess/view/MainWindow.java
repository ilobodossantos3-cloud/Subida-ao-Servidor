// Módulo: rootaccess.view.MainWindow
// Propósito: Liga a interface ao jogo.
// Aluno: C - Cleiton Muangala (30016337)
// Revisor: equipa

package rootaccess.view;

import rootaccess.controller.GameController;
import rootaccess.model.Avatar;
import rootaccess.model.Board;
import rootaccess.model.Dice;
import rootaccess.model.FirewallQuestion;
import rootaccess.model.Game;
import rootaccess.model.GameObserver;
import rootaccess.model.GameResult;
import rootaccess.model.ManualDice;
import rootaccess.model.Player;
import rootaccess.model.RandomDice;
import rootaccess.model.TurnEvent;

import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class MainWindow extends JFrame implements GameObserver {

    private static final Color BG_MAIN = new Color(6, 10, 16);
    private static final int CONFIG_ROW_COUNT = 4;
    private static final int CONFIG_NAME_COLUMN = 1;
    private static final int CONFIG_AVATAR_COLUMN = 2;
    private static final int CONFIG_DICE_ROW = 7;
    private static final int FIRST_PLAYER_ROW = 2;

    private final GameController controller;
    private final BoardPanel boardPanel;
    private final ControlPanel controlPanel;
    private final LogPanel logPanel;
    private GameResult pendingGameOver;

    public MainWindow() {
        super("Root Access: Subida ao Servidor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(BG_MAIN);
        setLayout(new BorderLayout(12, 12));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        this.controller = new GameController(new RandomDice());
        this.controller.setObserver(this);
        this.boardPanel = new BoardPanel(controller.getGame());
        this.logPanel = new LogPanel();
        this.controlPanel = new ControlPanel(controller, logPanel,
                () -> promptNewGameConfiguration());

        JPanel rightColumn = new JPanel(new BorderLayout(0, 8));
        rightColumn.setBackground(BG_MAIN);
        rightColumn.setPreferredSize(new Dimension(340, 640));
        rightColumn.add(controlPanel, BorderLayout.NORTH);
        rightColumn.add(logPanel, BorderLayout.CENTER);

        add(boardPanel, BorderLayout.CENTER);
        add(rightColumn, BorderLayout.EAST);

        pack();
        setMinimumSize(new Dimension(1140, 700));
        setLocationRelativeTo(null);

        if (!promptNewGameConfiguration()) {
            dispose();
        }
    }

    /** Recolhe e valida a configuração antes de iniciar e apresentar uma nova partida. */
    public boolean promptNewGameConfiguration() {
        JPanel configPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JComboBox<Integer> countCombo =
                new JComboBox<>(new Integer[]{2, 3, 4});
        JTextField[] nameFields = {
                new JTextField("Jogador 1", 12),
                new JTextField("Jogador 2", 12),
                new JTextField("Jogador 3", 12),
                new JTextField("Jogador 4", 12)
        };
        List<JComboBox<Avatar>> avatarCombos = new ArrayList<>();

        for (int i = 0; i < CONFIG_ROW_COUNT; i++) {
            JComboBox<Avatar> avatarCombo = new JComboBox<>(Avatar.values());
            avatarCombo.setSelectedItem(Avatar.at(i));
            avatarCombos.add(avatarCombo);
        }

        gbc.gridx = 0;
        gbc.gridy = 0;
        configPanel.add(new JLabel("Número de jogadores (2-4):"), gbc);
        gbc.gridx = CONFIG_NAME_COLUMN;
        gbc.gridwidth = 2;
        configPanel.add(countCombo, gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 1;
        gbc.gridx = 0;
        configPanel.add(headerLabel("Jogador"), gbc);
        gbc.gridx = CONFIG_NAME_COLUMN;
        configPanel.add(headerLabel("Nome"), gbc);
        gbc.gridx = CONFIG_AVATAR_COLUMN;
        configPanel.add(headerLabel("Avatar"), gbc);

        for (int i = 0; i < CONFIG_ROW_COUNT; i++) {
            gbc.gridy = i + FIRST_PLAYER_ROW;
            gbc.gridx = 0;
            configPanel.add(new JLabel("Jogador " + (i + 1) + ":"), gbc);
            gbc.gridx = CONFIG_NAME_COLUMN;
            configPanel.add(nameFields[i], gbc);
            gbc.gridx = CONFIG_AVATAR_COLUMN;
            configPanel.add(avatarCombos.get(i), gbc);
        }

        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 3;
        JLabel note = new JLabel("Cada jogador escolhe um avatar diferente dos restantes.");
        note.setFont(new Font("SansSerif", Font.PLAIN, 11));
        note.setForeground(new Color(120, 145, 160));
        configPanel.add(note, gbc);
        gbc.gridwidth = 1;

        JRadioButton randomMode = new JRadioButton("Aleatório (o jogo sorteia 1-6)", true);
        JRadioButton manualMode = new JRadioButton("Manual (o jogador escreve 1-6)");
        ButtonGroup diceModes = new ButtonGroup();
        diceModes.add(randomMode);
        diceModes.add(manualMode);
        JPanel diceModeRow = new JPanel(new GridLayout(1, 2, 8, 0));
        diceModeRow.add(randomMode);
        diceModeRow.add(manualMode);
        gbc.gridy = CONFIG_DICE_ROW;
        gbc.gridx = 0;
        configPanel.add(headerLabel("Modo do dado"), gbc);
        gbc.gridx = CONFIG_NAME_COLUMN;
        gbc.gridwidth = 2;
        configPanel.add(diceModeRow, gbc);
        gbc.gridwidth = 1;

        updatePlayerRows(countCombo, nameFields, avatarCombos);
        countCombo.addActionListener(event ->
                updatePlayerRows(countCombo, nameFields, avatarCombos));

        while (true) {
            int option = JOptionPane.showConfirmDialog(
                    this,
                    configPanel,
                    "Configuração Inicial — Root Access",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );
            if (option != JOptionPane.OK_OPTION) {
                return false;
            }

            int playerCount = (Integer) countCombo.getSelectedItem();
            List<String> names = new ArrayList<>();
            List<Avatar> avatars = new ArrayList<>();
            Set<Avatar> used = EnumSet.noneOf(Avatar.class);
            int duplicate = -1;

            for (int i = 0; i < playerCount; i++) {
                String rawName = nameFields[i].getText().trim();
                names.add(rawName.isEmpty() ? "Jogador " + (i + 1) : rawName);
                Avatar avatar = (Avatar) avatarCombos.get(i).getSelectedItem();
                avatars.add(avatar);
                if (!used.add(avatar)) {
                    duplicate = i + 1;
                }
            }

            if (duplicate >= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "O Jogador " + duplicate + " escolheu um avatar que já está em uso.\n"
                                + "Escolhe um avatar diferente para cada jogador.",
                        "Avatares repetidos",
                        JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            Dice selectedDice = manualMode.isSelected()
                    ? new ManualDice()
                    : new RandomDice();
            controller.start(names, avatars, selectedDice);
            pendingGameOver = null;

            boardPanel.setGame(controller.getGame());
            controlPanel.setGame(controller.getGame());
            logPanel.clear();
            logPanel.append("Jogo iniciado no modo de dado " + selectedDice.getModeName() + ". "
                    + (manualMode.isSelected()
                    ? "Escreve um valor de 1 a 6 e carrega em Lançar."
                    : "Clica no dado ou no botão para lançar."));
            String roster = IntStream.range(0, names.size())
                    .mapToObj(i -> avatars.get(i).getGlyph() + " " + names.get(i))
                    .collect(Collectors.joining(", "));
            logPanel.append("Avatares: " + roster + ". Objetivo: chegar à casa "
                    + Board.SIZE + ".");
            return true;
        }
    }

    private static void updatePlayerRows(JComboBox<Integer> countCombo,
                                         JTextField[] nameFields,
                                         List<JComboBox<Avatar>> avatarCombos) {
        int count = (Integer) countCombo.getSelectedItem();
        for (int i = 0; i < CONFIG_ROW_COUNT; i++) {
            boolean active = i < count;
            nameFields[i].setEnabled(active);
            avatarCombos.get(i).setEnabled(active);
        }
    }
    private static JLabel headerLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Monospaced", Font.BOLD, 11));
        label.setForeground(new Color(90, 200, 220));
        return label;
    }

    @Override
    public void onTurn(TurnEvent event) {
        if (event == null) { return; }
        controlPanel.setAnimating(true, event);
        if (event.getFirewallCorrect() == null) {
            boardPanel.holdAtStart(event);
            controlPanel.showRoll(event, () -> presentTurn(event));
        } else {
            presentTurn(event);
        }
    }

    /** Mostra o turno e coordena animação, resposta de firewall e fim de jogo. */
    private void presentTurn(TurnEvent event) {
        if (!event.getMessage().isEmpty()) {
            logPanel.append(event.getMessage());
        }
        if (Boolean.FALSE.equals(event.getFirewallCorrect())) {
            SoundEffects.playDenied();
        }
        Runnable effectSound = event.getFirewallCorrect() != null
                ? SoundEffects::playFirewallPass
                : SoundEffects::playEvent;
        boardPanel.animateTurn(event, SoundEffects::playStep, effectSound, () -> {
            if (event.isAwaitingFirewall()) {
                controlPanel.refreshPositions();
                OptionalInt choice = askFirewall(event.getQuestion());
                if (choice.isPresent()) {
                    controller.answerFirewall(choice.getAsInt());
                } else {
                    controller.giveUpFirewall();
                }
                return;
            }
            controlPanel.setAnimating(false, null);
            if (pendingGameOver != null) {
                GameResult result = pendingGameOver;
                pendingGameOver = null;
                showGameOver(result);
            }
        });
    }

    /** Recolhe uma resposta ou devolve vazio quando o jogador desiste. */
    private OptionalInt askFirewall(FirewallQuestion question) {
        JLabel prompt = new JLabel("<html><body style='width:360px'>"
                + escapeHtml(question.getPrompt()) + "</body></html>");
        prompt.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel optionsPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        ButtonGroup group = new ButtonGroup();
        JRadioButton[] buttons = new JRadioButton[question.getOptions().size()];
        for (int i = 0; i < buttons.length; i++) {
            buttons[i] = new JRadioButton(question.getOptionLabel(i));
            buttons[i].setFont(new Font("SansSerif", Font.PLAIN, 12));
            group.add(buttons[i]);
            optionsPanel.add(buttons[i]);
        }

        JLabel hint = new JLabel("Acertar: avança 1 casa. Errar ou desistir: ficas na firewall.");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(new Color(120, 145, 160));

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.add(prompt, BorderLayout.NORTH);
        panel.add(optionsPanel, BorderLayout.CENTER);
        panel.add(hint, BorderLayout.SOUTH);

        Game game = controller.getGame();
        String cellName = game.getBoard().getCell(question.getFirewallCell()).getName();
        String title = "Firewall — " + question.getFirewallCell() + " " + cellName;
        Object[] actions = {"Responder", "Desistir (conta como errada)"};

        while (true) {
            int choice = JOptionPane.showOptionDialog(
                    this,
                    panel,
                    title,
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.WARNING_MESSAGE,
                    null,
                    actions,
                    actions[0]
            );
            if (choice != 0) {
                return OptionalInt.empty();
            }
            for (int i = 0; i < buttons.length; i++) {
                if (buttons[i].isSelected()) {
                    return OptionalInt.of(i);
                }
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Escolhe uma das opções antes de responder.",
                    "Resposta em falta",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @Override
    public void onGameOver(GameResult result) {
        pendingGameOver = result;
    }

    /** Apresenta o resultado final correspondente a vitória, limite ou empate. */
    private void showGameOver(GameResult result) {
        controlPanel.refreshState();
        boardPanel.repaint();

        if (result == null) {
            return;
        }

        String endMessage;
        if (result.isDraw()) {
            String tiedNames = result.getWinners().stream()
                    .map(player -> player.getAvatar().getGlyph() + " " + player.getName())
                    .collect(Collectors.joining(", "));
            endMessage = "Fim às " + Game.MAX_ROUNDS + " rondas! Empate na frente entre: "
                    + tiedNames + ".";
        } else if (result.isRoundLimit()) {
            Player leader = result.getWinners().get(0);
            endMessage = "Fim às " + Game.MAX_ROUNDS + " rondas! "
                    + leader.getAvatar().getGlyph() + " " + leader.getName()
                    + " ficou em primeiro lugar.";
        } else {
            Player winner = result.getWinners().get(0);
            endMessage = "🏆 ROOT MASTER! " + winner.getAvatar().getGlyph() + " "
                    + winner.getName() + " conquistou o servidor Root!";
        }

        logPanel.append(endMessage);
        JOptionPane.showMessageDialog(
                this,
                endMessage,
                "Fim do Jogo — Root Access",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public LogPanel getLogPanel() {
        return logPanel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            if (window.isDisplayable()) {
                window.setVisible(true);
            }
        });
    }
}