package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_STest {

    @Test
    public void testGetValue() {
        // Create a Node instance (the constructor with an int token type is the one used by the parser)
        Node node = new Node(0);

        // Verify that the default value is null
        assertNull("Default value should be null", node.getValue());

        // Set a non‑null value and verify it is returned correctly
        String expected = "testValue";
        node.setValue(expected);
        assertEquals("getValue should return the value set via setValue", expected, node.getValue());

        // Set a null value explicitly and verify the getter reflects it
        node.setValue(null);
        assertNull("getValue should return null after setting null", node.getValue());
    }
}
