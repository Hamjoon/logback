// Use this package and copy the imports your test needs.
package ch.qos.logback.core.pattern.parser;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Node_getNext_3_STest {

    @Test
    public void testGetNext() {
        // Create two concrete Node instances via anonymous subclasses.
        // Node does not have a no‑arg constructor; use the available constructor that takes an int.
        Node first = new Node(0) {};
        Node second = new Node(0) {};

        // By default the next reference should be null
        assertNull("Initially, getNext() should return null", first.getNext());

        // Set the next reference and verify it is returned correctly
        first.setNext(second);
        assertThat("After setting, getNext() should return the same instance that was set",
                first.getNext(), Matchers.sameInstance(second));
    }
}
