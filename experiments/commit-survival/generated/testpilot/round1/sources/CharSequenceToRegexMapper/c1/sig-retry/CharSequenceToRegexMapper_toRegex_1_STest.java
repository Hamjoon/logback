package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_toRegex_1_STest {

    @Test
    public void testToRegex() {
        // Input pattern containing the wildcard characters '*' and '?' and a literal '.' that must be escaped.
        String pattern = "a*b?c.d";

        // Use the public API of CharSequenceToRegexMapper.
        CharSequenceToRegexMapper mapper = new CharSequenceToRegexMapper();

        // Convert the pattern to a regular‑expression string.
        String regex = mapper.toRegex(pattern);

        // Expected regex:
        //   a      -> literal 'a'
        //   *      -> ".*"
        //   b      -> literal 'b'
        //   ?      -> "."
        //   c      -> literal 'c'
        //   .      -> escaped "\."
        //   d      -> literal 'd'
        String expected = "a.*b.c\\.d";

        assertEquals("The wildcard pattern should be correctly translated to a regex.", expected, regex);
    }
}
