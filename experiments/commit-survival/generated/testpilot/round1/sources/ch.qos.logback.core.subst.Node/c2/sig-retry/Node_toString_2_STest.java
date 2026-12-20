package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test for {@link Node#toString()}.
 * <p>
 * The original test failed with a {@code NullPointerException} because the
 * {@code type} field inside the mocked {@code Node} instance was {@code null}.
 * The fix sets this internal field to a valid enum constant before invoking
 * {@code toString()}.
 */
public class Node_toString_2_STest {

    @Test
    public void testToString() throws Exception {
        // Create a mock that calls real methods.
        Node node = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);

        // Initialise the internal 'type' field to avoid NPE.
        Field typeField = Node.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(node, Node.Type.LITERAL);   // any non‑null enum value works

        // Execute the method under test.
        String result = node.toString();

        // Verify the contract of toString().
        assertNotNull("Node.toString() returned null", result);
        assertThat("Node.toString() returned an empty string", result,
                Matchers.not(Matchers.isEmptyOrNullString()));
    }
}
