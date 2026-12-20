// Use this package and copy the imports your test needs.
package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.subst.Node
// public String toString()
public class Node_toString_2_STest {

    @Test
    public void testToString() {
        // Create a mock of the abstract Node that delegates to real (non‑abstract) methods.
        Node node = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);

        // Invoke the method under test.
        String result = node.toString();

        // Verify that the implementation never returns null.
        assertNotNull("Node.toString() returned null", result);
        // Verify that the returned string is not empty.
        assertThat("Node.toString() returned an empty string", result,
                Matchers.not(Matchers.isEmptyOrNullString()));
    }
}
