package de.familienplaner.family;

import java.util.Arrays;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The fixed choices of colors and symbols. Open without sign-in, because the first-time setup needs them and they
 * contain no family data.
 */
@RestController
public class OptionsController {

    public record ColorOption(MemberColor key, String label, String hex) {
    }

    public record SymbolOption(MemberSymbol key, String label, String emoji) {
    }

    public record Options(List<ColorOption> colors, List<SymbolOption> symbols) {
    }

    @GetMapping("/api/options")
    public Options options() {
        return new Options(
                Arrays.stream(MemberColor.values()).map(c -> new ColorOption(c, c.label(), c.hex())).toList(),
                Arrays.stream(MemberSymbol.values()).map(s -> new SymbolOption(s, s.label(), s.emoji())).toList());
    }
}
