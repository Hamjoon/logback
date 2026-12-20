package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import ch.qos.logback.core.subst.Node.Type;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

public class Node_append_1_SBTest {

    @Test
    public void testAppend() {
        try {
            // obtain the (possibly private) "next" field of Node
            Field nextField = Node.class.getDeclaredField("next");
            nextField.setAccessible(true);

            // create a head node and verify its next is initially null
            // Node requires a Type and a value; we use a harmless LITERAL type with a null value.
            Node head = new Node(Type.LITERAL, null);
            assertNull("head.next should be null before any append", (Node) nextField.get(head));

            // appending a null node must leave the list unchanged
            head.append(null);
            assertNull("head.next should remain null after appending null", (Node) nextField.get(head));

            // append first real node and verify linkage
            Node first = new Node(Type.LITERAL, null);
            head.append(first);
            assertSame("head.next should point to the first appended node", first, (Node) nextField.get(head));

            // append a second node and verify it becomes the tail of the list
            Node second = new Node(Type.LITERAL, null);
            head.append(second);

            // walk to the tail of the list
            Node cursor = head;
            while (true) {
                Node next = (Node) nextField.get(cursor);
                if (next == null) {
                    break;
                }
                cursor = next;
            }
            assertSame("The tail of the list should be the second appended node", second, cursor);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If reflection fails, the test should fail
            throw new RuntimeException("Reflection error while accessing Node.next field", e);
        }
    }
}
