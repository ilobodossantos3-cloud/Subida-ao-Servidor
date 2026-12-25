// Módulo: rootaccess.model.ManualDice
// Propósito: Implementa o dado manual.
// Aluno: D - Gonçalo Veríssimo
// Revisor: equipa

package rootaccess.model;

public class ManualDice implements Dice {

    private String input;

    public void setInput(String input) {
        this.input = input;
    }

    /** Valida o valor introduzido e consome a entrada apenas num lançamento válido. */
    @Override
    public int roll() throws InvalidDiceValueException {
        if (input == null) {
            throw new InvalidDiceValueException(null);
        }

        final int value;
        try {
            value = Integer.parseInt(input.trim());
        } catch (NumberFormatException ex) {
            throw new InvalidDiceValueException(input);
        }

        if (value < 1 || value > 6) {
            throw new InvalidDiceValueException(input);
        }
        input = null;
        return value;
    }

    @Override
    public String getModeName() {
        return "manual";
    }
}