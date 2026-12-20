package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Node_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // Verify that a node constructed with a non‑null value returns that value.
        Node nodeWithValue = new Node(1, "nodeWithValue", "expectedValue");
        assertEquals("expectedValue", nodeWithValue.getValue());
        assertThat(nodeWithValue.getValue(), Matchers.equalTo("expectedValue"));

        // Verify that a node constructed without an explicit value returns null.
        Node nodeWithoutValue = new Node(2, "nodeWithoutValue");
        assertNull(nodeWithoutValue.getValue());
    }
}
