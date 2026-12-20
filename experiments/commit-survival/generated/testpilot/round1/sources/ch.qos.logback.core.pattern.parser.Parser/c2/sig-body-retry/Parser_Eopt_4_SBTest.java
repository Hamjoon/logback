package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import ch.qos.logback.core.spi.ScanException;

/**
 * Tests for the package‑private {@code Parser#Eopt()} method.
 *
 * The method returns {@code null} when there is no current token and otherwise
 * delegates to {@code E()} which returns a {@link Parser.Node}.
 *
 * The original test tried to use {@code instanceof Parser.Node}, but the
 * {@code Node} class is private to {@code Parser} and therefore not visible to
 * the test code.  Instead we verify the returned object's runtime type by
 * inspecting its enclosing class, which is safe and does not require direct
 * access to the {@code Node} type.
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

        // Verify that the returned object's class is the private inner class
        // defined inside Parser (named Node).  We cannot refer to the type
        // directly, so we check the enclosing class instead.
        Class<?> nodeClass = node.getClass();
        assertEquals("Returned object should be the inner class defined in Parser",
                Parser.class, nodeClass.getEnclosingClass());
    }
}
