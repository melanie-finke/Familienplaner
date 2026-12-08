package de.familienplaner.family;

/**
 * Fixed set of large, simple symbols (animals) so that children can recognize family members without reading
 * (NFA-14, NFA-54). The emoji is the current way of drawing the symbol; it can later be replaced by own images
 * without changing stored data, because only the key is stored.
 */
public enum MemberSymbol {
    FOX("Fuchs", "🦊"),
    HEDGEHOG("Igel", "🦔"),
    CAT("Katze", "🐱"),
    DOG("Hund", "🐶"),
    RABBIT("Hase", "🐰"),
    BEAR("Bär", "🐻"),
    LION("Löwe", "🦁"),
    TIGER("Tiger", "🐯"),
    MONKEY("Affe", "🐵"),
    PANDA("Panda", "🐼"),
    KOALA("Koala", "🐨"),
    FROG("Frosch", "🐸"),
    OWL("Eule", "🦉"),
    PENGUIN("Pinguin", "🐧"),
    TURTLE("Schildkröte", "🐢"),
    FISH("Fisch", "🐟"),
    BUTTERFLY("Schmetterling", "🦋"),
    LADYBUG("Marienkäfer", "🐞"),
    ELEPHANT("Elefant", "🐘"),
    UNICORN("Einhorn", "🦄");

    private final String label;
    private final String emoji;

    MemberSymbol(String label, String emoji) {
        this.label = label;
        this.emoji = emoji;
    }

    /** German name shown in the app (also used as text alternative for screen readers). */
    public String label() {
        return label;
    }

    public String emoji() {
        return emoji;
    }
}
