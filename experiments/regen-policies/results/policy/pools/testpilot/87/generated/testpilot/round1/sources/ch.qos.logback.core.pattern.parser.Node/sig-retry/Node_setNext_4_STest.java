package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link Node#setNext(Node)}.
 *
 * The original test failed because {@link Node} does not have a no‑arg constructor.
 * It provides constructors {@code Node(int)} and {@code Node(int, Object)}.
 * The concrete test implementation now supplies the required arguments via a
 * simple subclass that forwards to {@code super(0, null)}.
 */
public class Node_setNext_4_STest {

    @Test
    public void testSetNext() throws Exception {
        // Concrete implementation of the abstract Node class for testing purposes
        class ConcreteNode extends Node {
            public ConcreteNode() {
                // Use the (int, Object) constructor – type 0 and a null value are sufficient for the test
                super(0, null);
            }

            @Override
            public int getType() {
                return 0; // dummy type
            }

            @Override
            public String getValue() {
                return ""; // dummy value
            }
        }

        Node node1 = new ConcreteNode();
        Node node2 = new ConcreteNode();

        // Access the private/protected 'next' field via reflection
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);

        // Initially, the next reference should be null
        assertNull("Initial next should be null", nextField.get(node1));

        // Set the next node and verify the assignment
        node1.setNext(node2);
        assertSame("After setNext, next should reference node2", node2, nextField.get(node1));

        // Reset the next reference to null and verify again
        node1.setNext(null);
        assertNull("After resetting, next should be null again", nextField.get(node1));
    }
}
