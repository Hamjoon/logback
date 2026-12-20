package ch.qos.logback.core.util;

import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CharSequenceToRegexMapper_toRegex_1_SBTest {

    private final CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

    @Test
    public void testToRegex() {
        // 1. Simple literal character with a single occurrence (default branch)
        CharSequenceState literalSingle = new CharSequenceState('x');
        literalSingle.setCount(1);
        String regexLiteralSingle = mapper.toRegex(literalSingle);
        assertThat(regexLiteralSingle, is("x"));

        // 2. Simple literal character with multiple occurrences (default branch)
        CharSequenceState literalMultiple = new CharSequenceState('x');
        literalMultiple.setCount(3);
        String regexLiteralMultiple = mapper.toRegex(literalMultiple);
        assertThat(regexLiteralMultiple, is("x{3}"));

        // 3. The 'G' pattern should map to ".*"
        CharSequenceState gPattern = new CharSequenceState('G');
        gPattern.setCount(2);
        String regexG = mapper.toRegex(gPattern);
        assertThat(regexG, is(".*"));

        // 4. The month pattern 'M' with 2 occurrences should use number(2) => "\\d{2}"
        CharSequenceState monthTwo = new CharSequenceState('M');
        monthTwo.setCount(2);
        String regexMonthTwo = mapper.toRegex(monthTwo);
        assertThat(regexMonthTwo, is("\\d{2}"));

        // 5. The single quote with a single occurrence should return an empty string
        CharSequenceState singleQuote = new CharSequenceState('\'');
        singleQuote.setCount(1);
        String regexSingleQuote = mapper.toRegex(singleQuote);
        assertThat(regexSingleQuote, is(""));

        // 6. The back‑slash should throw IllegalStateException with the expected message
        CharSequenceState backSlash = new CharSequenceState('\\');
        backSlash.setCount(1);
        try {
            mapper.toRegex(backSlash);
            fail("Expected IllegalStateException for back‑slash");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Forward slashes are not allowed"));
        }

        // 7. The dot character should be escaped
        CharSequenceState dot = new CharSequenceState('.');
        dot.setCount(1);
        String regexDot = mapper.toRegex(dot);
        assertThat(regexDot, is("\\."));

        // 8. The timezone offset 'Z' should produce the specific pattern
        CharSequenceState tz = new CharSequenceState('Z');
        tz.setCount(1);
        String regexTz = mapper.toRegex(tz);
        assertThat(regexTz, is("(\\+|-)\\d{4}"));
    }
}
