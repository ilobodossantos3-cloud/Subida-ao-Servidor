package rootaccess.controller;

import rootaccess.model.Avatar;
import rootaccess.model.Dice;
import rootaccess.model.Game;
import rootaccess.model.GameObserver;
import rootaccess.model.GameResult;
import rootaccess.model.InvalidDiceValueException;
import rootaccess.model.ManualDice;
import rootaccess.model.TurnEvent;

import java.util.List;

public final class GameController implements GameObserver {

    private Game game;
    private GameObserver observer;

    public GameController(Dice dice) {
        setGame(new Game(dice));
    }

    public void start(List<String> names, List<Avatar> avatars, Dice dice) {
        Game nextGame = new Game(dice);
        nextGame.start(names, avatars);
        setGame(nextGame);
    }

    public void playTurn(String manualInput) throws InvalidDiceValueException {
        if (game.getDice() instanceof ManualDice manualDice) {
            manualDice.setInput(manualInput);
        }
        game.playTurn();
    }

    public TurnEvent answerFirewall(int optionIndex) {
        return game.answerFirewall(optionIndex);
    }

    public TurnEvent giveUpFirewall() {
        return game.giveUpFirewall();
    }

    public Game getGame() {
        return game;
    }

    public void setObserver(GameObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("O observador não pode ser nulo");
        }
        this.observer = observer;
    }

    @Override
    public void onTurn(TurnEvent event) {
        if (observer != null) {
            observer.onTurn(event);
        }
    }

    @Override
    public void onGameOver(GameResult result) {
        if (observer != null) {
            observer.onGameOver(result);
        }
    }

    private void setGame(Game game) {
        if (this.game != null) {
            this.game.removeObserver(this);
        }
        this.game = game;
        this.game.addObserver(this);
    }
}
