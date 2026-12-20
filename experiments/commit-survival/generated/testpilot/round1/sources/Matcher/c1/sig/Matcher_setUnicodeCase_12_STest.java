package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Matcher#setUnicodeCase(boolean)}.
 *
 * The test verifies that the Unicode case flag influences pattern matching
 * for non‑ASCII characters. With {@code unicodeCase} set to {@code false},
 * case‑insensitive matching should *not* match the uppercase version of a
 * non‑ASCII character. When {@code unicodeCase} is {@code true}, the match
 * should succeed.
 */
public class Matcher_setUnicodeCase_12_STest {

    @Test
    public void testSetUnicodeCase() {
        // Non‑ASCII character: Latin small letter e with acute (é)
        // Its uppercase counterpart is É (U+00C9)
        final String regex = "é";

        // -------------------------------------------------
        // 1. Unicode case disabled (default ASCII‑only case‑insensitivity)
        // -------------------------------------------------
        Matcher matcherAsciiOnly = new Matcher() {
            // No additional behaviour required
        };
        matcherAsciiOnly.setRegex(regex);
        matcherAsciiOnly.setCaseSensitive(false); // enable case‑insensitive matching
        matcherAsciiOnly.setUnicodeCase(false);    // explicit for clarity
        matcherAsciiOnly.start();

        // With UNICODE_CASE off, "É" should NOT match "é"
        assertThat("Unicode case OFF should not match upper‑case É",
                matcherAsciiOnly.evaluate("É"), Matchers.is(false));

        // -------------------------------------------------
        // 2. Unicode case enabled
        // -------------------------------------------------
        Matcher matcherUnicode = new Matcher() {
            // No additional behaviour required
        };
        matcherUnicode.setRegex(regex);
        matcherUnicode.setCaseSensitive(false); // enable case‑insensitive matching
        matcherUnicode.setUnicodeCase(true);     // enable Unicode‑aware case folding
        matcherUnicode.start();

        // With UNICODE_CASE on, "É" SHOULD match "é"
        assertThat("Unicode case ON should match upper‑case É",
                matcherUnicode.evaluate("É"), Matchers.is(true));
    }
}
