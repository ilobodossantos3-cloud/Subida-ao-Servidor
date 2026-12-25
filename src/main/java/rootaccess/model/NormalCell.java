// Módulo: rootaccess.model.NormalCell
// Propósito: Representa uma casa sem efeito.
// Aluno: A - Igor Santos (30016495)
// Revisor: equipa

package rootaccess.model;

public class NormalCell extends Cell {

    public NormalCell(int number, String name) {
        super(number, name);
    }

    /** Uma casa normal não altera a posição onde o jogador aterrou. */
    @Override
    public int redirect() {
        return getNumber();
    }

    @Override
    public String describe() {
        return getName();
    }
}