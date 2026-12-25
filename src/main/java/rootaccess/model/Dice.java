// Módulo: rootaccess.model.Dice
// Propósito: Define o contrato do dado.
// Aluno: D - Gonçalo Veríssimo
// Revisor: equipa

package rootaccess.model;

public interface Dice {

    /** Devolve um lançamento válido ou sinaliza uma entrada manual inválida. */
    int roll() throws InvalidDiceValueException;

    default String getModeName() {
        return "predefinido";
    }
}