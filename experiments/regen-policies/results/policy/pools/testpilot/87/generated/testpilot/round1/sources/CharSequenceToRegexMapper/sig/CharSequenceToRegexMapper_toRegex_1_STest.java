package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper.CharSequenceState;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_toRegex_1_STest {

    @Test
    public void testToRegex() {
        // Pattern containing both wildcards and a literal dot that must be escaped.
        String pattern = "foo*bar?.txt";

        // Initialise the CharSequenceState with the pattern.
        CharSequenceState state = new CharSequenceState(pattern);

        // Convert the pattern to a regular expression.
        String regex = CharSequenceToRegexMapper.toRegex(state);

        // Expected conversion:
        //   "foo"   -> "foo"
        //   "*"     -> ".*"
        //   "bar"   -> "bar"
        //   "?"     -> "."
        //   "."     -> "\."
        //   "txt"   -> "txt"
        // Resulting regex: "foo.*bar.\.txt"
        assertEquals("foo.*bar.\\.txt", regex);
    }
}
