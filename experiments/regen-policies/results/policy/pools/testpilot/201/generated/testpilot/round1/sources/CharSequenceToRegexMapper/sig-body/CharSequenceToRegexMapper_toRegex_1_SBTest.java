package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CharSequenceToRegexMapper_toRegex_1_SBTest {

    @Test
    public void testToRegex() {
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Helper to create a state instance and set its fields (package‑private access)
        java.util.function.BiConsumer<Character, Integer> setState = (c, occ) -> {
            // no‑op placeholder – actual state objects are created per case below
        };

        // 1. Simple wildcard for 'G' and 'z'
        CharSequenceToRegexMapper.CharSequenceState stateG = new CharSequenceToRegexMapper.CharSequenceState();
        stateG.c = 'G';
        stateG.occurrences = 1;
        assertEquals(".*", mapper.toRegex(stateG));

        CharSequenceToRegexMapper.CharSequenceState stateZ = new CharSequenceToRegexMapper.CharSequenceState();
        stateZ.c = 'z';
        stateZ.occurrences = 5;
        assertEquals(".*", mapper.toRegex(stateZ));

        // 2. Literal dot must be escaped
        CharSequenceToRegexMapper.CharSequenceState stateDot = new CharSequenceToRegexMapper.CharSequenceState();
        stateDot.c = '.';
        stateDot.occurrences = 1;
        assertEquals("\\.", mapper.toRegex(stateDot));

        // 3. Single quote handling – one occurrence yields empty string
        CharSequenceToRegexMapper.CharSequenceState stateQuoteSingle = new CharSequenceToRegexMapper.CharSequenceState();
        stateQuoteSingle.c = '\'';
        stateQuoteSingle.occurrences = 1;
        assertEquals("", mapper.toRegex(stateQuoteSingle));

        // 4. Single quote with too many occurrences throws IllegalStateException
        CharSequenceToRegexMapper.CharSequenceState stateQuoteMany = new CharSequenceToRegexMapper.CharSequenceState();
        stateQuoteMany.c = '\'';
        stateQuoteMany.occurrences = 2;
        try {
            mapper.toRegex(stateQuoteMany);
            fail("Expected IllegalStateException for too many single quotes");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Too many single quotes"));
        }

        // 5. Backslash character throws IllegalStateException
        CharSequenceToRegexMapper.CharSequenceState stateBackslash = new CharSequenceToRegexMapper.CharSequenceState();
        stateBackslash.c = '\\';
        stateBackslash.occurrences = 1;
        try {
            mapper.toRegex(stateBackslash);
            fail("Expected IllegalStateException for backslash");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Forward slashes are not allowed"));
        }

        // 6. Default handling – single occurrence returns the character itself
        CharSequenceToRegexMapper.CharSequenceState stateXSingle = new CharSequenceToRegexMapper.CharSequenceState();
        stateXSingle.c = 'x';
        stateXSingle.occurrences = 1;
        assertEquals("x", mapper.toRegex(stateXSingle));

        // 7. Default handling – multiple occurrences returns quantifier form
        CharSequenceToRegexMapper.CharSequenceState stateXMultiple = new CharSequenceToRegexMapper.CharSequenceState();
        stateXMultiple.c = 'x';
        stateXMultiple.occurrences = 3;
        assertEquals("x{3}", mapper.toRegex(stateXMultiple));

        // 8. Time‑zone pattern for 'Z'
        CharSequenceToRegexMapper.CharSequenceState stateZChar = new CharSequenceToRegexMapper.CharSequenceState();
        stateZChar.c = 'Z';
        stateZChar.occurrences = 1;
        assertEquals("(\\+|-)\\d{4}", mapper.toRegex(stateZChar));
    }
}
