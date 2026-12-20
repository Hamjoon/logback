package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Parser_T_5_SBTest {

    @Test
    public void testT() throws Exception {
        // Pattern consisting of a single literal token.
        Parser parser = new Parser("simpleLiteral");

        // First call to T() should return a LITERAL node with the whole pattern as its value.
        Object node = parser.T();

        // Verify that a node was produced.
        assertNotNull("Node should not be null", node);

        // Retrieve the LITERAL constant from Parser (it may be package‑private).
        Field literalField = Parser.class.getDeclaredField("LITERAL");
        literalField.setAccessible(true);
        int LITERAL = literalField.getInt(null);

        // Access the 'type' field of the returned node.
        Field typeField = node.getClass().getDeclaredField("type");
        typeField.setAccessible(true);
        int type = typeField.getInt(node);
        assertEquals("Node type should be LITERAL", LITERAL, type);

        // Access the 'value' field of the returned node.
        Field valueField = node.getClass().getDeclaredField("value");
        valueField.setAccessible(true);
        String value = (String) valueField.get(node);
        assertEquals("Node value should match the literal text", "simpleLiteral", value);

        // Subsequent call to T() should return null because there are no more tokens.
        Object secondNode = parser.T();
        assertNull("No more tokens should result in a null node", secondNode);
    }
}
