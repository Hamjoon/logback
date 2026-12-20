package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_hashCode_6_SBTest {

    @Test
    public void testHashCode() {
        // same type and same non‑null value → identical hash codes
        Node n1 = new Node(1, "test");
        Node n2 = new Node(1, "test");
        assertEquals("Hash codes must be equal for identical type/value", n1.hashCode(), n2.hashCode());

        // compute the expected hash code manually according to the implementation
        int expected = 1;
        expected = 31 * expected + "test".hashCode();
        assertEquals("Manual calculation must match hashCode()", expected, n1.hashCode());

        // different type → different hash code
        Node n3 = new Node(2, "test");
        assertNotEquals("Different type should yield different hash code", n1.hashCode(), n3.hashCode());

        // different non‑null value → different hash code
        Node n4 = new Node(1, "different");
        assertNotEquals("Different value should yield different hash code", n1.hashCode(), n4.hashCode());

        // both values null → hash codes equal and based only on type
        Node n5 = new Node(5, null);
        Node n6 = new Node(5, null);
        assertEquals("Both values null, same type → equal hash codes", n5.hashCode(), n6.hashCode());

        int expectedNull = 5;               // result = type
        expectedNull = 31 * expectedNull + 0; // value == null contributes 0
        assertEquals("Manual calculation for null value must match hashCode()", expectedNull, n5.hashCode());

        // same type, one null value, one non‑null value → hash codes differ
        Node n7 = new Node(5, "notNull");
        assertNotEquals("Null vs non‑null value should yield different hash codes", n5.hashCode(), n7.hashCode());
    }
}
