package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TokenStream#optionEscape(String, StringBuffer)}.
 */
public class TokenStream_optionEscape_3_STest {

    @Test
    public void testOptionEscape() throws Exception {
        // Normal escaping: known escape sequences are translated,
        // unknown ones are left as the literal character (backslash is stripped).
        TokenStream ts = new TokenStream(""); // pattern not used for this test
        StringBuffer buf = new StringBuffer();
        ts.optionEscape("a\\nb\\tc\\r\\x", buf);
        // Expected: a<newline>b<tab>c<carriage-return>x
        String expected = "a\nb\tc\rx";
        assertEquals("Escaped option string does not match expected value", expected, buf.toString());

        // Edge case: a trailing backslash should cause an IllegalArgumentException
        // (the current Logback implementation throws this unchecked exception).
        try {
            ts.optionEscape("abc\\", new StringBuffer());
            fail("Expected IllegalArgumentException due to trailing escape character");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the problem with the escape character.
            assertThat(e.getMessage(), Matchers.containsString("Escape"));
        }
    }
}
