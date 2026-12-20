package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Parser#T()}.
 *
 * The {@code T()} method parses a single conversion specifier (a “terminal” node)
 * and returns the corresponding {@link Parser.Node}.  The test verifies that
 * the method returns a non‑null node for a simple pattern and that the node
 * contains a {@link ch.qos.logback.core.pattern.Converter} instance.
 *
 * NOTE: {@code Parser.Node} is a private inner class, therefore the test
 * accesses it via reflection.
 */
public class Parser_T_5_STest {

    @Test
    public void testT() throws Exception {
        // a minimal pattern that contains a single conversion word
        Parser parser = new Parser("%msg");

        // invoke the method under test (the method is package‑private, but we are
        // in the same package, so we can call it directly)
        Object node = parser.T();

        // basic sanity checks
        assertNotNull("Parser.T() should never return null", node);

        // verify that the node reports zero children
        Method getChildCount = node.getClass().getMethod("getChildCount");
        int childCount = (Integer) getChildCount.invoke(node);
        assertEquals("The node should be a leaf (no children)", 0, childCount);

        // The concrete implementation stores the converter in a private field
        // named "converter". Use reflection to verify that the field exists and
        // holds a non‑null Converter instance.
        try {
            Field converterField = node.getClass().getDeclaredField("converter");
            converterField.setAccessible(true);
            Object converter = converterField.get(node);
            assertNotNull("Converter field should be non‑null", converter);
            assertTrue("Converter should be an instance of ch.qos.logback.core.pattern.Converter",
                    converter instanceof ch.qos.logback.core.pattern.Converter);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal representation changes, fail the test – the
            // contract of Parser.T() is that it returns a node containing a
            // converter.
            fail("Unable to inspect the converter field of the node: " + e.getMessage());
        }
    }
}
