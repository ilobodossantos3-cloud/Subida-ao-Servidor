// Módulo: rootaccess.model.Dice
// Propósito: Define o contrato do dado.
// Aluno: D - Gonçalo Veríssimo
// Revisor: equipa

package rootaccess.model;

public interface Dice {

    int roll() throws InvalidDiceValueException;

    default String getModeName() {
        return "predefinido";
    }
}