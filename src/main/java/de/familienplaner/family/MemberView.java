package de.familienplaner.family;

/**
 * What everyone in the family may see of a member: name, role, color, symbol and whether a photo exists.
 * Used for the children's view and as part of other responses.
 */
public record MemberView(
        Long id,
        String displayName,
        MemberRole role,
        MemberColor color,
        String colorLabel,
        String colorHex,
        MemberSymbol symbol,
        String symbolLabel,
        String symbolEmoji,
        boolean hasPhoto) {

    public static MemberView of(FamilyMember member, boolean hasPhoto) {
        return new MemberView(
                member.getId(),
                member.getDisplayName(),
                member.getRole(),
                member.getColor(),
                member.getColor().label(),
                member.getColor().hex(),
                member.getSymbol(),
                member.getSymbol().label(),
                member.getSymbol().emoji(),
                hasPhoto);
    }
}
