package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getType_1_STest {

    @Test
    public void testGetType() {
        // Use a range of representative integer type values.
        // These values correspond to the typical constants used by Node
        // (e.g., LITERAL = 0, CONVERTER = 1, OPTION = 2, COMPOSITE = 3, EOF = -1),
        // but we avoid referencing the constants directly to stay compatible
        // with any version of the Node class.
        int[] typeValues = {0, 1, 2, 3, -1};

        for (int expectedType : typeValues) {
            Node node = new Node(expectedType);
            assertEquals(
                "Node type should be " + expectedType,
                expectedType,
                node.getType()
            );
        }
    }
}
