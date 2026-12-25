// Módulo: rootaccess.model.GameObserver
// Propósito: Recebe eventos do jogo.
// Aluno: B - Pedro Moroni (30016458)
// Revisor: equipa

package rootaccess.model;

public interface GameObserver {

    // PM
    /** Recebe o evento produzido após uma jogada ou resposta de firewall. */
    void onTurn(TurnEvent event);

    // PM
    /** Recebe o resultado quando a partida termina. */
    void onGameOver(GameResult result);
}