package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import ch.qos.logback.core.spi.ScanException;

/**
 * Tests for the package‑private {@code Parser#Eopt()} method.
 *
 * The method returns {@code null} when there is no current token and otherwise
 * delegates to {@code E()} which returns a {@link Parser.Node}.
 */
public class Parser_Eopt_4_SBTest {

    @Test
    public void testEopt() throws ScanException {
        // --------------------------------------------------------------------
        // 1. When the parser is created with an empty pattern there are no tokens.
        //    Eopt() should therefore return null.
        // --------------------------------------------------------------------
        Parser emptyParser = new Parser("");
        assertNull("Eopt() must return null when the token stream is empty",
                emptyParser.Eopt());

        // --------------------------------------------------------------------
        // 2. When the parser has at least one token (e.g. the %msg conversion
        //    word) Eopt() should return a non‑null Node instance.
        // --------------------------------------------------------------------
        Parser parser = new Parser("%msg");
        Object node = parser.Eopt();

        assertNotNull("Eopt() must return a Node when a token is present", node);
        assertTrue("Returned object should be an instance of Parser.Node",
                node instanceof Parser.Node);
    }
}
