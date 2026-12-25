// Módulo: rootaccess.model.GameObserver
// Propósito: Recebe eventos do jogo.
// Aluno: B - Pedro Moroni (30016458)
// Revisor: equipa

package rootaccess.model;

public interface GameObserver {

    // PM
    void onTurn(TurnEvent event);

    // PM
    void onGameOver(GameResult result);
}