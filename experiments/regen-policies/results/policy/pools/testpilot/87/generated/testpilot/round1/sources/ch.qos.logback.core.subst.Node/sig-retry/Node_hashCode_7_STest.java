package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_hashCode_7_STest {

    @Test
    public void testHashCode() {
        // First node hierarchy
        Node n1 = new Node(Node.Type.LITERAL, "root");
        Node child1 = new Node(Node.Type.LITERAL, "child");
        n1.addChild(child1);

        // Second node hierarchy – identical to the first
        Node n2 = new Node(Node.Type.LITERAL, "root");
        Node child2 = new Node(Node.Type.LITERAL, "child");
        n2.addChild(child2);

        // The two identical structures must produce the same hash code
        assertEquals("Hash codes of equal node structures should match",
                     n1.hashCode(), n2.hashCode());

        // Mutate the second hierarchy by adding a different child – hash code should now differ
        Node differentChild = new Node(Node.Type.LITERAL, "differentChild");
        n2.addChild(differentChild);
        assertNotEquals("Hash codes should differ after mutation",
                        n1.hashCode(), n2.hashCode());
    }
}
