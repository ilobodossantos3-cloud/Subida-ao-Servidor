// Módulo: rootaccess.model.FirewallQuestion
// Propósito: Representa uma pergunta de firewall.
// Aluno: D - Gonçalo Veríssimo
// Revisor: equipa

package rootaccess.model;

import java.util.List;

public final class FirewallQuestion {

    private final int firewallCell;
    private final String prompt;
    private final List<String> options;
    private final int correctIndex;
    private final String explanation;

    /** Cria uma pergunta de firewall validando o enunciado, as opções e a resposta. */
    public FirewallQuestion(int firewallCell, String prompt, List<String> options,
                            int correctIndex, String explanation) {
        if (firewallCell < 1 || firewallCell > Board.SIZE) {
            throw new IllegalArgumentException("Firewall inválida: " + firewallCell);
        }
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("A pergunta precisa de enunciado");
        }
        if (options == null || options.size() < 2) {
            throw new IllegalArgumentException("A pergunta precisa de pelo menos duas opções");
        }
        if (correctIndex < 0 || correctIndex >= options.size()) {
            throw new IllegalArgumentException("Índice de resposta correta inválido");
        }
        for (String option : options) {
            if (option == null || option.isBlank()) {
                throw new IllegalArgumentException("As opções não podem estar vazias");
            }
        }
        this.firewallCell = firewallCell;
        this.prompt = prompt;
        this.options = List.copyOf(options);
        this.correctIndex = correctIndex;
        this.explanation = explanation == null ? "" : explanation;
    }

    public int getFirewallCell() { return firewallCell; }

    public String getPrompt() { return prompt; }

    public List<String> getOptions() { return options; }

    public int getCorrectIndex() { return correctIndex; }

    public String getExplanation() { return explanation; }

    /** Formata uma opção com a letra usada na resposta apresentada ao jogador. */
    public String getOptionLabel(int index) {
        if (index < 0 || index >= options.size()) {
            throw new IllegalArgumentException("Opção inexistente: " + index);
        }
        return (char) ('A' + index) + ") " + options.get(index);
    }
}