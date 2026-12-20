package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_SDTest {

    @Test
    public void testGetValue() throws Exception {
        // Node has a protected constructor that takes an int id.
        // Use reflection to instantiate it because the class is not publicly instantiable.
        java.lang.reflect.Constructor<Node> ctor = Node.class.getDeclaredConstructor(int.class);
        ctor.setAccessible(true);
        Node node = ctor.newInstance(0);

        // 1. Verify that the default value is null.
        assertNull("Default value should be null", node.getValue());

        // 2. Set a non‑null value and verify that getValue returns it.
        String expected = "sampleValue";
        // The setValue method is package‑private, so we also obtain it via reflection.
        java.lang.reflect.Method setValueMethod = Node.class.getDeclaredMethod("setValue", Object.class);
        setValueMethod.setAccessible(true);
        setValueMethod.invoke(node, expected);

        assertEquals("getValue should return the value set via setValue", expected, node.getValue());
    }
}
