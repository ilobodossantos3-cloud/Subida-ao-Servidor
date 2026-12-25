// Módulo: rootaccess.model.TurnEvent
// Propósito: Representa o resultado de um turno.
// Aluno: B - Pedro Moroni (30016458)
// Revisor: equipa

package rootaccess.model;

public final class TurnEvent {

    private final Player player;
    private final int dice;
    private final int from;
    private final int raw;
    private final int landed;
    private final int finalPos;
    private final String message;
    private final FirewallQuestion question;
    private final Boolean firewallCorrect;

    // PM
    public TurnEvent(Player player, int dice, int from, int raw, int landed,
                     int finalPos, String message) {
        this(player, dice, from, raw, landed, finalPos, message, null, null);
    }

    // PM
    public TurnEvent(Player player, int dice, int from, int raw, int landed,
                     int finalPos, String message, FirewallQuestion question,
                     Boolean firewallCorrect) {
        if (player == null) {
            throw new IllegalArgumentException("O jogador do turno é obrigatório");
        }
        this.player = player;
        this.dice = dice;
        this.from = from;
        this.raw = raw;
        this.landed = landed;
        this.finalPos = finalPos;
        this.message = message == null ? "" : message;
        this.question = question;
        this.firewallCorrect = firewallCorrect;
    }

    // PM
    public Player getPlayer() { return player; }

    // PM
    public int getDice() { return dice; }

    // PM
    public int getFrom() { return from; }

    // PM
    public int getRaw() { return raw; }

    // PM
    public int getLanded() { return landed; }

    // PM
    public int getFinalPos() { return finalPos; }

    // PM
    public String getMessage() { return message; }

    // PM
    public FirewallQuestion getQuestion() { return question; }

    // PM
    public Boolean getFirewallCorrect() { return firewallCorrect; }

    // PM
    /** Indica que o turno aguarda uma resposta, em vez de já a ter resolvido. */
    public boolean isAwaitingFirewall() {
        return question != null && firewallCorrect == null;
    }
}