package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_hashCode_7_STest {

    @Test
    public void testHashCode() {
        // First node hierarchy
        Node n1 = new Node();
        n1.setType(1);
        n1.setValue("root");

        Node child1 = new Node();
        child1.setType(2);
        child1.setValue("child");
        n1.addChild(child1);

        // Second node hierarchy – identical to the first
        Node n2 = new Node();
        n2.setType(1);
        n2.setValue("root");

        Node child2 = new Node();
        child2.setType(2);
        child2.setValue("child");
        n2.addChild(child2);

        // The two identical structures must produce the same hash code
        assertEquals("Hash codes of equal node structures should match", n1.hashCode(), n2.hashCode());

        // Mutate the child of the second hierarchy – hash code should now differ
        child2.setValue("differentChild");
        assertNotEquals("Hash codes should differ after mutation", n1.hashCode(), n2.hashCode());
    }
}
