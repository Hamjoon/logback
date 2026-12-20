package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link Node#getValue()}.
 *
 * The original test tried to call a non‑existent {@code setValue(...)} method.
 * In the actual Logback {@code Node} implementation the value is stored in a
 * private field and can only be set via reflection (or by using a subclass).
 * This test uses reflection to set the field and then verifies that
 * {@code getValue()} returns the expected object.
 */
public class Node_getValue_2_SBTest {

    /**
     * Helper that sets the private {@code value} field of a {@link Node}
     * instance using reflection.
     *
     * @param node  the node whose value should be changed
     * @param value the new value to assign
     */
    private void setNodeValue(Node node, Object value) throws Exception {
        Field valueField = Node.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(node, value);
    }

    @Test
    public void testGetValue() throws Exception {
        // create a Node instance (type value is arbitrary for this test)
        Node node = new Node(0);

        // initially the value should be null
        assertNull("Value should be null before it is set", node.getValue());

        // set a String value via reflection and verify it is returned correctly
        String stringValue = "testString";
        setNodeValue(node, stringValue);
        assertEquals("Returned value should match the String that was set",
                     stringValue, node.getValue());

        // set an Integer value via reflection and verify it is returned correctly
        Integer intValue = 123;
        setNodeValue(node, intValue);
        assertEquals("Returned value should match the Integer that was set",
                     intValue, node.getValue());
    }
}
