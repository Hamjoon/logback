package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_toRegex_1_SBTest {

    @Test
    public void testToRegex() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();
        CharSequenceToRegexMapper.CharSequenceState css = new CharSequenceToRegexMapper.CharSequenceState();

        // case 'G' or 'z' -> ".*"
        css.c = 'G';
        css.occurrences = 5;
        assertEquals(".*", mapper.toRegex(css));

        // default case, single occurrence -> literal character
        css.c = 'x';
        css.occurrences = 1;
        assertEquals("x", mapper.toRegex(css));

        // default case, multiple occurrences -> quantifier
        css.c = 'x';
        css.occurrences = 3;
        assertEquals("x{3}", mapper.toRegex(css));

        // literal dot must be escaped
        css.c = '.';
        css.occurrences = 1;
        assertEquals("\\.", mapper.toRegex(css));

        // backslash should throw IllegalStateException
        css.c = '\\';
        css.occurrences = 1;
        try {
            mapper.toRegex(css);
            fail("Expected IllegalStateException for backslash");
        } catch (IllegalStateException e) {
            assertEquals("Forward slashes are not allowed", e.getMessage());
        }

        // single quote with one occurrence returns empty string
        css.c = '\'';
        css.occurrences = 1;
        assertEquals("", mapper.toRegex(css));

        // single quote with more than one occurrence throws IllegalStateException
        css.c = '\'';
        css.occurrences = 2;
        try {
            mapper.toRegex(css);
            fail("Expected IllegalStateException for too many single quotes");
        } catch (IllegalStateException e) {
            assertEquals("Too many single quotes", e.getMessage());
        }

        // timezone offset pattern
        css.c = 'Z';
        css.occurrences = 1;
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(css));

        // numeric year with two occurrences -> \\d{2}
        css.c = 'y';
        css.occurrences = 2;
        assertEquals("\\d{2}", mapper.toRegex(css));

        // numeric year with one occurrence -> \\d
        css.c = 'y';
        css.occurrences = 1;
        assertEquals("\\d", mapper.toRegex(css));
    }
}
