package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_T_5_SBTest {

    @Test
    public void testT() throws ScanException {
        // ----------- 1. Literal token -----------
        Parser literalParser = new Parser("Hello");
        Node literalNode = literalParser.T();

        // The node should be a LITERAL node with the exact text.
        assertEquals("Node type should be LITERAL", Node.LITERAL, literalNode.getType());
        assertEquals("Node value should match the literal text", "Hello", literalNode.getValue());

        // ----------- 2. Percent token (simple keyword) -----------
        Parser percentParser = new Parser("%msg");
        Node percentNode = percentParser.T();

        // The node should not be null and must contain a Converter as its value.
        assertNotNull("Node returned for %msg must not be null", percentNode);
        assertTrue("Node value for %msg must be a Converter",
                percentNode.getValue() instanceof Converter);

        // The converter class name should contain 'MessageConverter' (the standard converter for %msg).
        String converterClassName = percentNode.getValue().getClass().getSimpleName();
        assertTrue("Converter for %msg should be a MessageConverter",
                converterClassName.contains("MessageConverter"));

        // No explicit format info was supplied, so the node's formatInfo should be null.
        assertNull("FormatInfo should be null when no format modifier is present",
                percentNode.getFormatInfo());
    }
}
