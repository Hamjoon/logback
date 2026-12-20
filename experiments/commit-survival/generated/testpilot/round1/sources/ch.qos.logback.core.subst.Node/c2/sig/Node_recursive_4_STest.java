package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Node_recursive_4_STest {

    @Test
    public void testRecursive() {
        // Create a mock Node that calls real methods (so the actual recursive implementation is used)
        Node node = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);

        // Prepare a StringBuilder with known content
        StringBuilder sb = new StringBuilder("initial");

        // Invoke the method under test with a null node argument
        node.recursive(null, sb);

        // Verify that the StringBuilder is unchanged – the method should safely handle a null node
        assertEquals("initial", sb.toString());
    }
}
