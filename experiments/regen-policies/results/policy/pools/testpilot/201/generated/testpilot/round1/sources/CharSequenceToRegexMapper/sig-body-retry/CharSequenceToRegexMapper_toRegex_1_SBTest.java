package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CharSequenceToRegexMapper_toRegex_1_SBTest {

    @Test
    public void testToRegex() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // 1. Simple wildcard for 'G' and 'z'
        assertEquals(".*", mapper.toRegex('G', 1));
        assertEquals(".*", mapper.toRegex('z', 5));

        // 2. Literal dot must be escaped
        assertEquals("\\.", mapper.toRegex('.', 1));

        // 3. Single quote handling – one occurrence yields empty string
        assertEquals("", mapper.toRegex('\'', 1));

        // 4. Single quote with too many occurrences throws IllegalStateException
        try {
            mapper.toRegex('\'', 2);
            fail("Expected IllegalStateException for too many single quotes");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Too many single quotes"));
        }

        // 5. Backslash character throws IllegalStateException
        try {
            mapper.toRegex('\\', 1);
            fail("Expected IllegalStateException for backslash");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Forward slashes are not allowed"));
        }

        // 6. Default handling – single occurrence returns the character itself
        assertEquals("x", mapper.toRegex('x', 1));

        // 7. Default handling – multiple occurrences returns quantifier form
        assertEquals("x{3}", mapper.toRegex('x', 3));

        // 8. Time‑zone pattern for 'Z'
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex('Z', 1));
    }
}
