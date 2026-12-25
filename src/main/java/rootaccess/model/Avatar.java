// Módulo: rootaccess.model.Avatar
// Propósito: Define os avatares disponíveis.
// Aluno: A - Igor Santos (30016495)
// Revisor: equipa

package rootaccess.model;

public enum Avatar {

    GHOST("Fantasma", "👻"),
    BOT("Bot de intrusão", "🤖"),
    BUG("Bug explorado", "🐞"),
    SKULL("Caveira", "💀"),
    BRAIN("Cérebro", "🧠"),
    KEY("Chave de acesso", "🔑"),
    SATELLITE("Satélite", "📡"),
    SHADES("Óculos de sombra", "🕶");

    private final String displayName;
    private final String glyph;

    Avatar(String displayName, String glyph) {
        this.displayName = displayName;
        this.glyph = glyph;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getGlyph() {
        return glyph;
    }

    /** Seleciona um avatar por índice, repetindo a sequência quando necessário. */
    public static Avatar at(int index) {
        return values()[Math.floorMod(index, values().length)];
    }

    @Override
    public String toString() {
        return glyph + " " + displayName;
    }
}