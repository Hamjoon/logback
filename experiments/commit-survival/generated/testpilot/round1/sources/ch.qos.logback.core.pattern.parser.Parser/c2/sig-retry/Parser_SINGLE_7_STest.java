package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code SINGLE()} method of {@link Parser}.
 * The test verifies that a valid conversion pattern yields a non‑null
 * {@code FormattingNode} and that an unknown conversion word triggers a
 * {@link ScanException}.
 */
public class Parser_SINGLE_7_STest {

    @Test
    public void testSINGLE() throws ScanException {
        // ------------------------------------------------------------
        // 1. Valid pattern – should return a FormattingNode instance
        // ------------------------------------------------------------
        Parser validParser = new Parser("%msg");
        try {
            Object node = validParser.SINGLE();          // returns Parser.FormattingNode
            assertNotNull("SINGLE() should not return null for a valid pattern", node);
            // The concrete class is an inner class named FormattingNode
            assertEquals("FormattingNode", node.getClass().getSimpleName());
        } catch (ScanException e) {
            fail("Unexpected ScanException for a valid pattern: " + e.getMessage());
        }

        // ------------------------------------------------------------
        // 2. Invalid pattern – should throw ScanException
        // ------------------------------------------------------------
        Parser invalidParser = new Parser("%nonexistent");
        try {
            invalidParser.SINGLE();
            fail("Expected ScanException for an unknown conversion word");
        } catch (ScanException e) {
            // Verify that the exception message mentions the unknown word
            assertThat(e.getMessage(), Matchers.containsString("nonexistent"));
        }
    }
}
