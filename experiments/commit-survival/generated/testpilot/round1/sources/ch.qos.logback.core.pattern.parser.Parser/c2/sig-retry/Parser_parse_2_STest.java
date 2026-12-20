package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class Parser_parse_2_STest {

    /**
     * Tests that {@link Parser#parse()} correctly builds a token list for a valid pattern
     * and that it throws a {@link ScanException} for an invalid pattern.
     */
    @Test
    public void testParse() throws Exception {
        // ---------- valid pattern ----------
        Parser parser = new Parser("%msg%n");
        List<Parser.Token> tokens = parser.parse();

        // We expect exactly two tokens: a CONVERTER for "msg" and a LITERAL for the line separator.
        assertNotNull("Token list must not be null", tokens);
        assertEquals("There should be exactly two tokens", 2, tokens.size());

        // First token – the %msg converter.
        Parser.Token first = tokens.get(0);
        assertEquals("First token must be a CONVERTER", Parser.CONVERTER, first.type);
        assertEquals("Converter name must be 'msg'", "msg", first.value);

        // Second token – the line separator literal.
        Parser.Token second = tokens.get(1);
        assertEquals("Second token must be a LITERAL", Parser.LITERAL, second.type);
        assertEquals("Literal value must be the line separator",
                CoreConstants.LINE_SEPARATOR, second.value);

        // ---------- invalid pattern ----------
        try {
            new Parser("%").parse();
            fail("Expected ScanException for malformed pattern");
        } catch (ScanException e) {
            // Expected path – the parser should reject a stray '%' with no conversion word.
            assertThat(e.getMessage(),
                    org.hamcrest.Matchers.containsString("Unexpected end of pattern"));
        }
    }
}
