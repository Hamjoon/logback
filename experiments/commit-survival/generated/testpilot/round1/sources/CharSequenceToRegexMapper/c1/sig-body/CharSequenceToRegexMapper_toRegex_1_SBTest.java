package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import ch.qos.logback.core.util.CharSequenceToRegexMapper.CharSequenceState;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CharSequenceToRegexMapper_toRegex_1_SBTest {

    @Test
    public void testToRegex() {
        // 1. Simple literal character with a single occurrence (default branch)
        CharSequenceState literalSingle = new CharSequenceState('x', 1);
        String regexLiteralSingle = CharSequenceToRegexMapper.toRegex(literalSingle);
        assertThat(regexLiteralSingle, is("x"));

        // 2. Simple literal character with multiple occurrences (default branch)
        CharSequenceState literalMultiple = new CharSequenceState('x', 3);
        String regexLiteralMultiple = CharSequenceToRegexMapper.toRegex(literalMultiple);
        assertThat(regexLiteralMultiple, is("x{3}"));

        // 3. The 'G' pattern should map to ".*"
        CharSequenceState gPattern = new CharSequenceState('G', 2);
        String regexG = CharSequenceToRegexMapper.toRegex(gPattern);
        assertThat(regexG, is(".*"));

        // 4. The month pattern 'M' with 2 occurrences should use number(2) => "\\d{2}"
        CharSequenceState monthTwo = new CharSequenceState('M', 2);
        String regexMonthTwo = CharSequenceToRegexMapper.toRegex(monthTwo);
        assertThat(regexMonthTwo, is("\\d{2}"));

        // 5. The single quote with a single occurrence should return an empty string
        CharSequenceState singleQuote = new CharSequenceState('\'', 1);
        String regexSingleQuote = CharSequenceToRegexMapper.toRegex(singleQuote);
        assertThat(regexSingleQuote, is(""));

        // 6. The back‑slash should throw IllegalStateException with the expected message
        CharSequenceState backSlash = new CharSequenceState('\\', 1);
        try {
            CharSequenceToRegexMapper.toRegex(backSlash);
            fail("Expected IllegalStateException for back‑slash");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Forward slashes are not allowed"));
        }

        // 7. The dot character should be escaped
        CharSequenceState dot = new CharSequenceState('.', 1);
        String regexDot = CharSequenceToRegexMapper.toRegex(dot);
        assertThat(regexDot, is("\\."));

        // 8. The timezone offset 'Z' should produce the specific pattern
        CharSequenceState tz = new CharSequenceState('Z', 1);
        String regexTz = CharSequenceToRegexMapper.toRegex(tz);
        assertThat(regexTz, is("(\\+|-)\\d{4}"));
    }
}
