package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Parser#T()}.
 *
 * The {@code T()} method parses a single conversion specifier (a “terminal” node)
 * and returns the corresponding {@link Parser.Node}.  The test verifies that
 * the method returns a non‑null node for a simple pattern and that the node
 * contains a {@link ch.qos.logback.core.pattern.Converter} instance.
 */
public class Parser_T_5_STest {

    @Test
    public void testT() throws ScanException {
        // a minimal pattern that contains a single conversion word
        Parser parser = new Parser("%msg");

        // invoke the method under test
        Parser.Node node = parser.T();

        // basic sanity checks
        assertNotNull("Parser.T() should never return null", node);
        assertEquals("The node should be a leaf (no children)", 0, node.getChildCount());

        // The concrete implementation stores the converter in a private field
        // named "converter".  Use reflection to verify that the field exists and
        // holds a non‑null Converter instance.
        try {
            Field converterField = node.getClass().getDeclaredField("converter");
            converterField.setAccessible(true);
            Object converter = converterField.get(node);
            assertNotNull("Converter field should be non‑null", converter);
            assertTrue("Converter should be an instance of ch.qos.logback.core.pattern.Converter",
                    converter instanceof ch.qos.logback.core.pattern.Converter);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal representation changes, fall back to a weaker assertion.
            // The test still guarantees that a node was produced.
            fail("Unable to inspect the converter field of the node: " + e.getMessage());
        }
    }
}
