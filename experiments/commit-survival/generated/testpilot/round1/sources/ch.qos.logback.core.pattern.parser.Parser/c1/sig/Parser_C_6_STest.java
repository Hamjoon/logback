package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_C_6_STest {

    @Test
    public void testC() throws ScanException {
        // Create a parser with a pattern that contains the %C conversion word.
        Parser parser = new Parser("%C");

        // Invoke the method under test.
        Parser.FormattingNode node = parser.C();

        // Verify that a node is returned.
        assertNotNull("C() should return a non‑null FormattingNode", node);

        // Verify that the node is configured with the expected converter class.
        // In Logback the %C conversion word is mapped to ClassOfCallerConverter.
        String expectedConverter = "ch.qos.logback.classic.pattern.ClassOfCallerConverter";
        assertEquals("Converter class name for %C is incorrect",
                expectedConverter, node.getConverterClassName());

        // The formatInfo should be the default (no explicit min/max width).
        assertNotNull("FormatInfo should not be null", node.getFormatInfo());
        assertEquals("Default min width should be 0", 0, node.getFormatInfo().getMin());
        assertEquals("Default max width should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, node.getFormatInfo().getMax());

        // The node should not have a next sibling at this point.
        assertNull("Next node should be null for a single conversion", node.getNext());
    }
}
