package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_SINGLE_7_STest {

    @Test
    public void testSINGLE() throws ScanException {
        // A simple literal pattern – no conversion specifiers.
        Parser parser = new Parser("abc");

        // Invoke the method under test.
        Parser.FormattingNode node = parser.SINGLE();

        // The node must be non‑null.
        assertNotNull("SINGLE() should return a non‑null FormattingNode", node);

        // The converter used for a plain literal must be a LiteralConverter.
        assertTrue("Converter should be an instance of LiteralConverter",
                node.converter instanceof LiteralConverter);

        // The literal converter should return the original text when asked to convert.
        // The convert method accepts an ILoggingEvent; passing null is acceptable for literals.
        assertEquals("Converter should emit the original literal text",
                "abc", node.converter.convert(null));

        // Verify that the default formatting information is untouched (no padding, no truncation).
        assertNotNull("FormatInfo should be present", node.formatInfo);
        assertEquals("Default minimum width should be 0", 0, node.formatInfo.getMin());
        assertEquals("Default maximum width should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, node.formatInfo.getMax());
        assertFalse("Default left‑pad flag should be false", node.formatInfo.isLeftPad());
    }
}
