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
 *
 * <p>Because the concrete {@code Node} implementation is a private inner class
 * of {@link Parser}, the test does not refer to {@code Parser.Node} directly.
 * Instead it works with the returned {@code Object} and uses reflection to
 * ensure the object is an instance of the expected inner class.</p>
 */
public class Parser_E_3_STest {

    @Test
    public void testE() throws Exception {
        // -----------------------------------------------------------------
        // 1. A valid pattern – the parser should return a non‑null Node.
        // -----------------------------------------------------------------
        Parser validParser = new Parser("%msg");
        // E() is package‑private; we can call it because the test is in the same package.
        Object validNode = validParser.E();   // returns the private inner class instance
        assertNotNull("E() should return a non‑null node for a valid pattern", validNode);

        // Verify that the returned object's class is the private inner class
        // named "Node" inside Parser.
        Class<?> nodeClass = validNode.getClass();
        assertTrue("Returned object must be an instance of Parser's private inner class Node",
                nodeClass.getEnclosingClass() == Parser.class &&
                nodeClass.getSimpleName().equals("Node"));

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
