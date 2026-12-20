package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_SBDTest {

    @Test
    public void testGetValue() {
        // Arrange: create a Node with a known value
        String expectedValue = "sampleValue";
        Node node = new Node(0, expectedValue);

        // Act: retrieve the value via getValue()
        Object actualValue = node.getValue();

        // Assert: the returned value should be exactly the one supplied at construction
        assertEquals("Node#getValue() should return the value passed to the constructor",
                     expectedValue, actualValue);

        // Additional sanity check: the returned object should be the same instance
        assertSame("Node#getValue() should return the same object reference",
                   expectedValue, actualValue);
    }
}
