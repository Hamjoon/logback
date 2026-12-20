package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class Node_getValue_2_SDTest {

    @Test
    public void testGetValue() throws Exception {
        // Node has a protected constructor that takes an int id.
        Constructor<Node> ctor = Node.class.getDeclaredConstructor(int.class);
        ctor.setAccessible(true);
        Node node = ctor.newInstance(0);

        // 1. Verify that the default value is null.
        assertNull("Default value should be null", node.getValue());

        // 2. Set a non‑null value via reflection on the private field and verify.
        String expected = "sampleValue";
        Field valueField = Node.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(node, expected);

        assertEquals("getValue should return the value set via reflection", expected, node.getValue());
    }
}
