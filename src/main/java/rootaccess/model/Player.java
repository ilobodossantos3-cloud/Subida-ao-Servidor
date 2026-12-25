// Módulo: rootaccess.model.Player
// Propósito: Representa um jogador.
// Aluno: A - Igor Santos (30016495)
// Revisor: equipa

package rootaccess.model;

public class Player {

    private final String name;
    private final String color;
    private final Avatar avatar;
    private int position;

    public Player(String name, String color) {
        this(name, color, Avatar.at(0));
    }

    public Player(String name, String color, Avatar avatar) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O jogador precisa de um nome");
        }
        if (color == null || color.isBlank()) {
            throw new IllegalArgumentException("O jogador precisa de uma cor");
        }
        if (avatar == null) {
            throw new IllegalArgumentException("O jogador precisa de um avatar");
        }
        this.name = name.trim();
        this.color = color;
        this.avatar = avatar;
        this.position = 0;
    }

    public String getName() { return name; }

    public String getColor() { return color; }

    public Avatar getAvatar() { return avatar; }

    public int getPosition() { return position; }

    public void moveTo(int newPosition) {
        if (newPosition < 0 || newPosition > Board.SIZE) {
            throw new IllegalArgumentException("Posição inválida: " + newPosition);
        }
        this.position = newPosition;
    }

    public void reset() { this.position = 0; }

    public boolean isAtRoot() { return position == Board.SIZE; }

    @Override
    public String toString() {
        return avatar.getGlyph() + " " + name + " (" + color + ") na casa " + position;
    }
}