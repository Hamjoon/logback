// Use this package and copy the imports your test needs.
package ch.qos.logback.core.pattern.parser;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.pattern.parser.Node
// public int hashCode()
// @Override
//     public int hashCode() {
//         int result = type;
//         result = 31 * result + (value != null ? value.hashCode() : 0);
//         return result;
//     }
public class Node_hashCode_6_SBTest {

    @Test
    public void testHashCode() {
        // Node with non‑null value
        Node node1 = new Node(5, "test");
        int expected1 = 5;
        expected1 = 31 * expected1 + "test".hashCode();
        assertEquals("Hash code should match calculation for non‑null value", expected1, node1.hashCode());

        // Node with null value
        Node node2 = new Node(7, null);
        int expected2 = 7;
        expected2 = 31 * expected2 + 0;
        assertEquals("Hash code should match calculation for null value", expected2, node2.hashCode());

        // Two nodes with identical state must have identical hash codes
        Node node3 = new Node(5, "test");
        assertEquals("Identical nodes must have identical hash codes", node1.hashCode(), node3.hashCode());

        // Nodes with different state should (very likely) have different hash codes
        Node node4 = new Node(5, "different");
        assertNotEquals("Different nodes should have different hash codes", node1.hashCode(), node4.hashCode());
    }
}
