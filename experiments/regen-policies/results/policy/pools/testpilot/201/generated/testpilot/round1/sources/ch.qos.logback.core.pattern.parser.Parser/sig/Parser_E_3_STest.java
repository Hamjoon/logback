package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for the {@code Parser#E()} method.
 *
 * <p>The test verifies that a well‑formed pattern is parsed without error and
 * that a malformed pattern triggers a {@link ScanException}.  The method
 * {@code E()} is package‑private, therefore the test resides in the same
 * package as the class under test.</p>
 */
public class Parser_E_3_STest {

    @Test
    public void testE() throws Exception {
        // -----------------------------------------------------------------
        // 1. A valid pattern – the parser should return a non‑null Node.
        // -----------------------------------------------------------------
        Parser validParser = new Parser("%msg");
        Parser.Node validNode = validParser.E();   // package‑private call
        assertNotNull("E() should return a non‑null node for a valid pattern", validNode);
        // The concrete Node implementation is an inner class of Parser; we only
        // need to be sure we got an instance of that type.
        assertTrue("Returned object must be an instance of Parser.Node",
                validNode instanceof Parser.Node);

        // -----------------------------------------------------------------
        // 2. An invalid pattern – the parser must throw ScanException.
        // -----------------------------------------------------------------
        Parser invalidParser = new Parser("%"); // incomplete conversion specifier
        try {
            invalidParser.E();
            fail("E() should have thrown ScanException for an incomplete pattern");
        } catch (ScanException e) {
            // Expected path – verify that the message mentions the problem.
            assertThat(e.getMessage(),
                    Matchers.containsString("Unexpected end of pattern"));
        }
    }
}
