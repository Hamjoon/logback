package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link TokenStream#optionEscape(String, StringBuffer)}.
 *
 * The method is expected to read characters from the underlying pattern
 * until it encounters one of the characters supplied in {@code escapeChars}.
 * A back‑slash (\\) escapes the following character, causing it to be added
 * to the buffer literally and preventing it from terminating the scan.
 */
public class TokenStream_optionEscape_3_STest {

    @Test
    public void testOptionEscape() throws ScanException {
        // -----------------------------------------------------------------
        // 1. An escaped terminator (\"}\") must be treated as a literal and
        //    must NOT stop the scan.
        // -----------------------------------------------------------------
        TokenStream tsEscaped = new TokenStream("abc\\}def}");
        StringBuffer bufEscaped = new StringBuffer();
        tsEscaped.optionEscape("}", bufEscaped);
        // The back‑slash removes its special meaning and the '}' is added
        // to the result. The method stops at the *second* unescaped '}'.
        assertEquals("abc}def", bufEscaped.toString());

        // -----------------------------------------------------------------
        // 2. An unescaped terminator must stop the scan and must NOT be
        //    included in the buffer.
        // -----------------------------------------------------------------
        TokenStream tsUnescaped = new TokenStream("xyz}more");
        StringBuffer bufUnescaped = new StringBuffer();
        tsUnescaped.optionEscape("}", bufUnescaped);
        // Scanning stops before the first '}'.
        assertEquals("xyz", bufUnescaped.toString());

        // -----------------------------------------------------------------
        // 3. A back‑slash before any character (not only the terminator)
        //    should cause that character to be taken literally.  The method
        //    does **not** interpret escape sequences such as \t or \n – it
        //    simply removes the back‑slash and appends the following character.
        // -----------------------------------------------------------------
        TokenStream tsGeneralEscape = new TokenStream("a\\tb\\nc");
        StringBuffer bufGeneral = new StringBuffer();
        // No terminator characters – pass an empty string so the whole pattern
        // is consumed.
        tsGeneralEscape.optionEscape("", bufGeneral);
        // The escaped 't' and 'n' become literal 't' and 'n' characters.
        assertEquals("atbnc", bufGeneral.toString());
    }
}
