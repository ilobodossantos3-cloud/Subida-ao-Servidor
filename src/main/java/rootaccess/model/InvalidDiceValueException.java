// Módulo: rootaccess.model.InvalidDiceValueException
// Propósito: Indica uma entrada inválida no dado.
// Aluno: D - Gonçalo Veríssimo
// Revisor: equipa

package rootaccess.model;

public class InvalidDiceValueException extends Exception {

    private static final long serialVersionUID = 1L;

    private final String input;

    public InvalidDiceValueException(String input) {
        super(describe(input));
        this.input = input;
    }

    public String getInput() {
        return input;
    }

    /** Constrói a mensagem adequada para entrada ausente ou valor inválido. */
    private static String describe(String input) {
        if (input == null || input.isBlank()) {
            return "Nenhum valor introduzido. Escreve um inteiro entre 1 e 6.";
        }
        return "Valor de dado inválido: \"" + input + "\". Escreve um inteiro entre 1 e 6.";
    }
}