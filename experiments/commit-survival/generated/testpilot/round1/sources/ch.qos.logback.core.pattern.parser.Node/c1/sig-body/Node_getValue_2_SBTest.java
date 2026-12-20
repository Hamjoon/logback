package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // create a Node instance (type value is arbitrary for this test)
        Node node = new Node(0);

        // initially the value should be null
        assertNull("Value should be null before it is set", node.getValue());

        // set a String value and verify it is returned correctly
        String stringValue = "testString";
        node.setValue(stringValue);
        assertEquals("Returned value should match the String that was set", stringValue, node.getValue());

        // set an Integer value and verify it is returned correctly
        Integer intValue = 123;
        node.setValue(intValue);
        assertEquals("Returned value should match the Integer that was set", intValue, node.getValue());
    }
}
