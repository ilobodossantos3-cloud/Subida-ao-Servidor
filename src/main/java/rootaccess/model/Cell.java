// Módulo: rootaccess.model.Cell
// Propósito: Representa uma casa do tabuleiro.
// Aluno: A - Igor Santos (30016495)
// Revisor: equipa

package rootaccess.model;

public abstract class Cell {

    private final int number;
    private final String name;

    /** Inicializa uma casa apenas com número e nome válidos. */
    protected Cell(int number, String name) {
        if (number < 1 || number > Board.SIZE) {
            throw new IllegalArgumentException("Número de casa inválido: " + number);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A casa " + number + " precisa de um nome");
        }
        this.number = number;
        this.name = name;
    }

    public int getNumber() { return number; }

    public String getName() { return name; }

    public Zone getZone() { return Zone.of(number); }

    public abstract int redirect();

    public boolean hasEffect() { return false; }

    public abstract String describe();

    @Override
    public String toString() {
        return number + " " + name;
    }
}