package de.familienplaner.family;

/**
 * Fixed color palette for family members. Every color reaches a contrast of at least 3:1 against white,
 * as required for symbols and controls in the children's view (NFA-54). Each color can be used by only
 * one family member.
 */
public enum MemberColor {
    RED("Rot", "#C62828"),
    ORANGE("Orange", "#D84315"),
    BROWN("Braun", "#6D4C41"),
    OLIVE("Olivgrün", "#5F6B00"),
    GREEN("Grün", "#2E7D32"),
    TEAL("Türkis", "#00796B"),
    BLUE("Blau", "#1565C0"),
    INDIGO("Indigo", "#3949AB"),
    PURPLE("Lila", "#7B1FA2"),
    PINK("Pink", "#AD1457"),
    GREY("Grau", "#546E7A"),
    BLACK("Schwarz", "#212121");

    private final String label;
    private final String hex;

    MemberColor(String label, String hex) {
        this.label = label;
        this.hex = hex;
    }

    /** German name shown in the app. */
    public String label() {
        return label;
    }

    public String hex() {
        return hex;
    }
}
