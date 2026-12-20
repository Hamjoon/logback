package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNodeTest {

    @Test
    public void testConstructorWithoutValue() {
        int expectedType = 42;
        FormattingNode node = new FormattingNode(expectedType);
        assertEquals("Node type should be set by constructor", expectedType, node.getType());
        assertNull("Value should be null when not supplied", node.getValue());
        assertNull("FormatInfo should be null initially", node.getFormatInfo());
    }

    @Test
    public void testConstructorWithValue() {
        int expectedType = 7;
        String expectedValue = "sample";
        FormattingNode node = new FormattingNode(expectedType, expectedValue);
        assertEquals("Node type should be set by constructor", expectedType, node.getType());
        assertEquals("Node value should be set by constructor", expectedValue, node.getValue());
        assertNull("FormatInfo should be null initially", node.getFormatInfo());
    }

    @Test
    public void testFormatInfoGetterSetter() {
        FormattingNode node = new FormattingNode(1);
        assertNull("Initially formatInfo must be null", node.getFormatInfo());

        FormatInfo fi = new FormatInfo(3, 10);
        node.setFormatInfo(fi);
        assertSame("Getter should return the same instance that was set", fi, node.getFormatInfo());

        // Change the FormatInfo instance after setting to ensure node holds the reference
        fi.setMin(5);
        assertEquals("Node should reflect the updated FormatInfo", 5, node.getFormatInfo().getMin());
    }

    @Test
    public void testEqualsSelf() {
        FormattingNode node = new FormattingNode(5, "value");
        node.setFormatInfo(new FormatInfo(1, 2));
        assertTrue("Object must be equal to itself", node.equals(node));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        FormattingNode node = new FormattingNode(1);
        assertFalse("Node must not be equal to null", node.equals(null));
        assertFalse("Node must not be equal to an object of another class", node.equals("some string"));
    }

    @Test
    public void testEqualsWhenSuperPropertiesDiffer() {
        FormattingNode node1 = new FormattingNode(1, "A");
        FormattingNode node2 = new FormattingNode(2, "A"); // different type
        assertFalse("Nodes with different type must not be equal", node1.equals(node2));

        FormattingNode node3 = new FormattingNode(1, "B"); // same type, different value
        assertFalse("Nodes with different value must not be equal", node1.equals(node3));
    }

    @Test
    public void testEqualsWhenFormatInfoBothNull() {
        FormattingNode n1 = new FormattingNode(3, "X");
        FormattingNode n2 = new FormattingNode(3, "X");
        // both have null formatInfo
        assertTrue("Nodes with equal super state and null formatInfo must be equal", n1.equals(n2));
        assertEquals("Hash codes must match for equal objects", n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testEqualsWhenFormatInfoEqual() {
        FormatInfo fi1 = new FormatInfo(2, 5);
        FormatInfo fi2 = new FormatInfo(2, 5); // equal but distinct instance

        FormattingNode n1 = new FormattingNode(4, "Y");
        n1.setFormatInfo(fi1);

        FormattingNode n2 = new FormattingNode(4, "Y");
        n2.setFormatInfo(fi2);

        assertTrue("Nodes with equal FormatInfo objects must be equal", n1.equals(n2));
        assertEquals("Hash codes must be equal when objects are equal", n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testEqualsWhenFormatInfoDifferent() {
        FormattingNode n1 = new FormattingNode(6, "Z");
        n1.setFormatInfo(new FormatInfo(1, 3));

        FormattingNode n2 = new FormattingNode(6, "Z");
        n2.setFormatInfo(new FormatInfo(2, 4)); // different min/max

        assertFalse("Nodes with different FormatInfo must not be equal", n1.equals(n2));
    }

    @Test
    public void testHashCodeChangesWithFormatInfo() {
        FormattingNode node = new FormattingNode(9, "hash");
        int hashWithoutFI = node.hashCode();

        FormatInfo fi = new FormatInfo(0, 0);
        node.setFormatInfo(fi);
        int hashWithFI = node.hashCode();

        assertNotEquals("Hash code must change after setting a non‑null FormatInfo", hashWithoutFI, hashWithFI);
    }

    @Test
    public void testHashCodeConsistencyWithSuperEquals() {
        // Two nodes with identical super state and null formatInfo
        FormattingNode a = new FormattingNode(11, "same");
        FormattingNode b = new FormattingNode(11, "same");

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Now give both the same FormatInfo
        FormatInfo fi = new FormatInfo(3, 7);
        a.setFormatInfo(fi);
        b.setFormatInfo(new FormatInfo(3, 7));

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }
}
