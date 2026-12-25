// Módulo: rootaccess.model.RandomDice
// Propósito: Implementa o dado aleatório.
// Aluno: D - Gonçalo Veríssimo
// Revisor: equipa

package rootaccess.model;

import java.util.Random;

public class RandomDice implements Dice {

    private final Random random;

    public RandomDice() {
        this(new Random());
    }

    public RandomDice(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("O gerador aleatório é obrigatório");
        }
        this.random = random;
    }

    /** Gera um valor aleatório dentro das seis faces do dado. */
    @Override
    public int roll() {
        return random.nextInt(6) + 1;
    }

    @Override
    public String getModeName() {
        return "aleatório";
    }
}