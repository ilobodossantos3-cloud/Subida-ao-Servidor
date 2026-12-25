// Módulo: rootaccess.model.ReturnCell
// Propósito: Representa uma casa que recua ou bloqueia.
// Aluno: A - Igor Santos (30016495)
// Revisor: equipa

package rootaccess.model;

public class ReturnCell extends Cell implements Effect {

    public enum Kind {
        FIREWALL("Firewall"),
        HONEYPOT("Honeypot");

        private final String label;

        Kind(String label) { this.label = label; }

        public String getLabel() { return label; }
    }

    private final Kind kind;
    private final int destination;

    public ReturnCell(int number, String name, Kind kind, int destination) {
        super(number, name);
        if (kind == null) {
            throw new IllegalArgumentException("O tipo de recuo é obrigatório");
        }
        if (destination < 1 || destination >= number) {
            throw new IllegalArgumentException(
                    "Destino de recuo inválido na casa " + number + ": " + destination);
        }
        this.kind = kind;
        this.destination = destination;
    }

    public Kind getKind() { return kind; }

    @Override
    public int getDestination() { return destination; }

    /** A firewall mantém o jogador na casa; o honeypot aplica o recuo definido. */
    @Override
    public int redirect() {
        if (kind == Kind.FIREWALL) {
            return getNumber();
        }
        return destination;
    }

    @Override
    public boolean hasEffect() { return true; }

    @Override
    public String describeEffect() {
        if (kind == Kind.FIREWALL) {
            return "Firewall! " + getNumber() + ": responde para passar";
        }
        return kind.getLabel() + "! " + getNumber() + " -> " + destination;
    }

    @Override
    public String describe() {
        return getName() + " (" + describeEffect() + ")";
    }
}