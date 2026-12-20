package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_STest {

    @Test
    public void testGetValue() {
        // value is a non‑null String
        Node stringNode = new Node(0) {{
            this.value = "hello";
        }};
        assertEquals("hello", stringNode.getValue());

        // value is null
        Node nullNode = new Node(0) {{
            this.value = null;
        }};
        assertNull(nullNode.getValue());

        // value is an Integer (any Object type should be returned unchanged)
        Node intNode = new Node(0) {{
            this.value = 42;
        }};
        assertEquals(42, intNode.getValue());
    }
}
