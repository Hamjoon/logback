package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class Node_setNext_5_STest {

    @Test
    public void testSetNext() throws Exception {
        // Create two concrete Node instances via anonymous subclasses
        Node first = new Node() {
            @Override
            public void appendTo(StringBuilder sb) {
                // no‑op for test
            }
        };
        Node second = new Node() {
            @Override
            public void appendTo(StringBuilder sb) {
                // no‑op for test
            }
        };

        // Set the next node and verify via reflection that the internal field is updated
        first.setNext(second);
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object nextValue = nextField.get(first);
        assertSame("The next field should reference the node passed to setNext", second, nextValue);

        // Setting the next node to null should clear the reference
        first.setNext(null);
        Object clearedValue = nextField.get(first);
        assertNull("The next field should be null after setting null", clearedValue);
    }
}
