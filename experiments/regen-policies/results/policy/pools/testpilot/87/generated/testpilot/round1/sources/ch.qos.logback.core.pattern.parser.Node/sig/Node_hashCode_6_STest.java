package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Create two nodes with identical state
        Node n1 = new Node();
        n1.setType(10);
        n1.setValue("alpha");

        Node n2 = new Node();
        n2.setType(10);
        n2.setValue("alpha");

        // hashCode must be equal for equal state
        assertEquals("Hash codes should match for nodes with same type and value", n1.hashCode(), n2.hashCode());

        // hashCode must be stable (same value on repeated calls)
        int first = n1.hashCode();
        int second = n1.hashCode();
        assertEquals("Hash code should be consistent across invocations", first, second);

        // Different type should lead to a different hash code (high probability)
        Node n3 = new Node();
        n3.setType(20);
        n3.setValue("alpha");
        assertNotEquals("Different type should change hash code", n1.hashCode(), n3.hashCode());

        // Adding a child changes the hash code
        Node child = new Node();
        child.setType(5);
        child.setValue("child");
        n1.addChild(child);
        int hashWithChild = n1.hashCode();

        // n2 still has no children, so its hash code must differ from n1 now
        assertNotEquals("Adding a child must affect hash code", hashWithChild, n2.hashCode());
    }
}
