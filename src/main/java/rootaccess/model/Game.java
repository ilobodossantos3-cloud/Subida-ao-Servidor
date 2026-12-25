// Módulo: rootaccess.model.Game
// Propósito: Coordena turnos, regras e fim do jogo.
// Aluno: B - Pedro Moroni (30016458)
// Revisor: equipa

package rootaccess.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Game {

    public static final int MAX_PLAYERS = 4;
    public static final int MIN_PLAYERS = 2;
    public static final int MAX_ROUNDS = 40;

    private static final String[] PLAYER_COLORS = {"verde", "azul", "amarelo", "rosa"};

    private final Board board;
    private final List<GameObserver> observers = new ArrayList<>();
    private final List<Player> players = new ArrayList<>();
    private final Dice dice;
    private int currentPlayerIndex;
    private int round;
    private GameResult result;
    private final QuestionBank questions = new QuestionBank();
    private FirewallQuestion pendingQuestion;
    private int pendingRoll;
    private int pendingFrom;
    private int pendingRaw;
    private int pendingLanded;

    // PM
    public Game() {
        this(new RandomDice());
    }

    // PM
    public Game(Dice dice) {
        if (dice == null) {
            throw new IllegalArgumentException("O dado é obrigatório");
        }
        this.board = new Board();
        this.dice = dice;
    }

    // PM
    public void start(int playerCount) {
        if (playerCount < MIN_PLAYERS || playerCount > MAX_PLAYERS) {
            throw new IllegalArgumentException("O número de jogadores deve ser entre 2 e 4");
        }
        List<String> names = new ArrayList<>();
        for (int i = 1; i <= playerCount; i++) {
            names.add("Jogador " + i);
        }
        List<Avatar> avatars = new ArrayList<>();
        for (int i = 0; i < playerCount; i++) {
            avatars.add(Avatar.at(i));
        }
        start(names, avatars);
    }

    // PM
    public void start(List<String> names) {
        if (names == null) {
            throw new IllegalArgumentException("O jogo precisa de 2 a 4 jogadores");
        }
        List<Avatar> avatars = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            avatars.add(Avatar.at(i));
        }
        start(names, avatars);
    }

    // PM
    /** Cria jogadores e reinicia os dados da partida após validar toda a configuração. */
    public void start(List<String> names, List<Avatar> avatars) {
        if (names == null || names.size() < MIN_PLAYERS || names.size() > MAX_PLAYERS) {
            throw new IllegalArgumentException("O jogo precisa de 2 a 4 jogadores");
        }
        if (avatars == null || avatars.size() != names.size()) {
            throw new IllegalArgumentException("É preciso um avatar por jogador");
        }

        List<Player> newPlayers = new ArrayList<>();
        Set<Avatar> used = new HashSet<>();
        for (int i = 0; i < names.size(); i++) {
            if (names.get(i) == null || names.get(i).isBlank()) {
                throw new IllegalArgumentException("O jogador precisa de um nome");
            }
            if (avatars.get(i) == null || !used.add(avatars.get(i))) {
                throw new IllegalArgumentException("Os avatares têm de ser diferentes");
            }
            newPlayers.add(new Player(names.get(i), PLAYER_COLORS[i], avatars.get(i)));
        }

        players.clear();
        players.addAll(newPlayers);
        currentPlayerIndex = 0;
        round = 1;
        result = null;
        clearPendingFirewall();
    }

    // PM
    /** Executa um turno, incluindo o ressalto no Root, efeitos e verificação de vitória. */
    public TurnEvent playTurn() throws InvalidDiceValueException {
        if (result != null) {
            throw new IllegalStateException("O jogo já terminou");
        }
        if (pendingQuestion != null) {
            throw new IllegalStateException("Responde à pergunta da firewall antes de lançar");
        }
        if (players.isEmpty()) {
            throw new IllegalStateException("O jogo ainda não foi iniciado");
        }

        Player player = players.get(currentPlayerIndex);
        int roll = dice.roll();
        if (roll < 1 || roll > 6) {
            throw new IllegalStateException("O dado devolveu um valor fora do intervalo 1-6: " + roll);
        }

        int from = player.getPosition();
        int raw = from + roll;
        int landed = raw <= Board.SIZE ? raw : 2 * Board.SIZE - raw;

        if (board.isFirewall(landed)) {
            return openFirewallQuestion(player, roll, from, raw, landed);
        }

        int finalPos = board.applyEffect(landed);
        player.moveTo(finalPos);

        String message = createTurnMessage(player, roll, from, raw, landed, finalPos);
        TurnEvent event = new TurnEvent(player, roll, from, raw, landed, finalPos, message);

        if (finalPos == Board.SIZE) {
            result = GameResult.winner(player);
        } else {
            advanceTurn();
        }

        notifyTurn(event);
        if (result != null) {
            notifyGameOver();
        }
        return event;
    }

    // PM
    /** Regista o turno suspenso até o jogador responder à pergunta da firewall. */
    private TurnEvent openFirewallQuestion(Player player, int roll, int from, int raw, int landed) {
        player.moveTo(landed);
        pendingQuestion = questions.nextFor(landed);
        pendingRoll = roll;
        pendingFrom = from;
        pendingRaw = raw;
        pendingLanded = landed;
        String message = player.getAvatar().getGlyph() + " " + player.getName()
                + " lançou " + roll + " (dado " + dice.getModeName() + "): casa "
                + from + " -> " + landed
                + ". Firewall! Responde à pergunta para passar.";
        TurnEvent event = new TurnEvent(player, roll, from, raw, landed, landed,
                message, pendingQuestion, null);
        notifyTurn(event);
        return event;
    }

    // PM
    /** Resolve a pergunta pendente e usa a resposta para determinar o avanço. */
    public TurnEvent answerFirewall(int optionIndex) {
        FirewallQuestion question = requirePendingQuestion();
        if (optionIndex < 0 || optionIndex >= question.getOptions().size()) {
            throw new IllegalArgumentException("Opção inexistente: " + optionIndex);
        }
        boolean correct = optionIndex == question.getCorrectIndex();
        String verdict = correct ? "✅ Resposta certa. " : "❌ Resposta errada. ";
        return resolveFirewall(correct, verdict);
    }

    // PM
    /** Regista a desistência como resposta errada à firewall pendente. */
    public TurnEvent giveUpFirewall() {
        requirePendingQuestion();
        return resolveFirewall(false, "❌ Sem resposta (desistiu). ");
    }

    // PM
    private FirewallQuestion requirePendingQuestion() {
        if (pendingQuestion == null) {
            throw new IllegalStateException("Não há pergunta de firewall pendente");
        }
        return pendingQuestion;
    }

    // PM
    /** Aplica a resposta à firewall e conclui o turno sem encadear outro efeito. */
    private TurnEvent resolveFirewall(boolean correct, String verdict) {
        FirewallQuestion question = pendingQuestion;
        Player player = players.get(currentPlayerIndex);
        int landed = pendingLanded;
        int finalPos = correct ? Math.min(Board.SIZE, landed + 1) : landed;
        player.moveTo(finalPos);

        String message = verdict
                + question.getExplanation()
                + (correct
                ? " Passa da casa " + landed + " para a casa " + finalPos + "."
                : " Fica retido na casa " + landed + ".");
        TurnEvent event = new TurnEvent(player, pendingRoll, pendingFrom, pendingRaw,
                landed, finalPos, message, null, correct);
        clearPendingFirewall();

        if (finalPos == Board.SIZE) {
            result = GameResult.winner(player);
        } else {
            advanceTurn();
        }

        notifyTurn(event);
        if (result != null) {
            notifyGameOver();
        }
        return event;
    }

    // PM
    private void notifyTurn(TurnEvent event) {
        for (GameObserver observer : new ArrayList<>(observers)) {
            observer.onTurn(event);
        }
    }

    // PM
    /** Limpa os dados guardados enquanto uma resposta de firewall estava pendente. */
    private void clearPendingFirewall() {
        pendingQuestion = null;
        pendingRoll = 0;
        pendingFrom = 0;
        pendingRaw = 0;
        pendingLanded = 0;
    }

    // PM
    public boolean isAwaitingFirewall() {
        return pendingQuestion != null;
    }

    // PM
    public FirewallQuestion getPendingQuestion() {
        return pendingQuestion;
    }

    // PM
    private String createTurnMessage(Player player, int roll, int from, int raw,
                                     int landed, int finalPos) {
        StringBuilder message = new StringBuilder()
                .append(player.getAvatar().getGlyph()).append(' ')
                .append(player.getName()).append(" lançou ").append(roll)
                .append(" (dado ").append(dice.getModeName()).append(")")
                .append(": casa ").append(from).append(" -> ").append(landed).append('.');
        if (raw > Board.SIZE) {
            message.append(" Ultrapassou o Root e ressaltou para a casa ").append(landed).append('.');
        }
        if (landed != finalPos) {
            message.append(' ').append(board.getCell(landed).describe());
        }
        return message.toString();
    }

    // PM
    /** Avança o jogador ativo e encerra a partida ao atingir o limite de rondas. */
    private void advanceTurn() {
        currentPlayerIndex++;
        if (currentPlayerIndex == players.size()) {
            currentPlayerIndex = 0;
            if (round == MAX_ROUNDS) {
                result = determineRoundLimitResult();
            } else {
                round++;
            }
        }
    }

    // PM
    /** Determina o(s) líder(es) pela posição ao terminar o limite de rondas. */
    private GameResult determineRoundLimitResult() {
        int maxPosition = -1;
        List<Player> leaders = new ArrayList<>();
        for (Player player : players) {
            if (player.getPosition() > maxPosition) {
                maxPosition = player.getPosition();
                leaders.clear();
                leaders.add(player);
            } else if (player.getPosition() == maxPosition) {
                leaders.add(player);
            }
        }
        return GameResult.roundLimit(leaders);
    }

    // PM
    private void notifyGameOver() {
        for (GameObserver observer : new ArrayList<>(observers)) {
            observer.onGameOver(result);
        }
    }

    // PM
    public void addObserver(GameObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("O observador não pode ser nulo");
        }
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    // PM
    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    // PM
    /** Reinicia posições e estado da partida, mantendo os jogadores configurados. */
    public void restart() {
        for (Player player : players) {
            player.reset();
        }
        currentPlayerIndex = 0;
        round = players.isEmpty() ? 0 : 1;
        result = null;
        clearPendingFirewall();
    }

    // PM
    public Board getBoard() { return board; }

    // PM
    public Dice getDice() { return dice; }

    // PM
    public List<Player> getPlayers() { return Collections.unmodifiableList(players); }

    // PM
    public Player getCurrentPlayer() {
        return players.isEmpty() ? null : players.get(currentPlayerIndex);
    }

    // PM
    public int getRound() { return round; }

    // PM
    public GameResult getResult() { return result; }
}