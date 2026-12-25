// Módulo: rootaccess.model.GameResult
// Propósito: Representa o resultado final.
// Aluno: B - Pedro Moroni (30016458)
// Revisor: equipa

package rootaccess.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class GameResult {

    public enum Type {
        ROOT_WIN,
        ROUND_LIMIT,
        DRAW
    }

    private final Type type;
    private final List<Player> winners;

    private GameResult(Type type, List<Player> winners) {
        if (type == null || winners == null || winners.isEmpty()) {
            throw new IllegalArgumentException("O resultado precisa de um tipo e pelo menos um jogador");
        }
        this.type = type;
        this.winners = Collections.unmodifiableList(new ArrayList<>(winners));
    }

    // PM
    /** Cria o resultado de uma vitória por chegada à casa Root. */
    public static GameResult winner(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("O vencedor é obrigatório");
        }
        return new GameResult(Type.ROOT_WIN, Collections.singletonList(player));
    }

    // PM
    /** Cria o resultado do limite de rondas, incluindo empates entre líderes. */
    public static GameResult roundLimit(List<Player> leaders) {
        if (leaders == null || leaders.isEmpty()) {
            throw new IllegalArgumentException("É necessário indicar pelo menos um jogador");
        }
        Type type = leaders.size() > 1 ? Type.DRAW : Type.ROUND_LIMIT;
        return new GameResult(type, leaders);
    }

    // PM
    public Type getType() { return type; }

    // PM
    public List<Player> getWinners() { return winners; }

    // PM
    public boolean isDraw() { return type == Type.DRAW; }

    // PM
    public boolean isRoundLimit() { return type == Type.ROUND_LIMIT || type == Type.DRAW; }
}