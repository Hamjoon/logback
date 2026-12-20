package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_SDTest {

    @Test
    public void testGetValue() {
        // ----- simple immutable value -----
        Integer intValue = 123;
        Node intNode = new Node(0, intValue); // type value (0) is arbitrary for the test
        assertEquals("The returned value should be equal to the one supplied to the constructor",
                intValue, intNode.getValue());

        // ----- null value handling -----
        Node nullNode = new Node(0, null);
        assertNull("getValue() should return null when the node was created with a null value",
                nullNode.getValue());

        // ----- mutable object reference preservation -----
        StringBuilder sb = new StringBuilder("abc");
        Node sbNode = new Node(0, sb);
        assertSame("The node should keep the exact reference supplied to the constructor",
                sb, sbNode.getValue());

        // Mutate the original object and verify the node reflects the change
        sb.append("def");
        assertEquals("The node should reflect mutations performed on the stored mutable object",
                "abcdef", ((StringBuilder) sbNode.getValue()).toString());
    }
}
