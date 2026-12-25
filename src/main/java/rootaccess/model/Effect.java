// Módulo: rootaccess.model.Effect
// Propósito: Define o contrato dos efeitos das casas.
// Aluno: A - Igor Santos (30016495)
// Revisor: equipa

package rootaccess.model;

public interface Effect {

    /** Devolve a casa para onde o efeito encaminha o jogador. */
    int getDestination();

    /** Descreve o efeito para apresentação na interface. */
    String describeEffect();
}