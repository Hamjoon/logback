package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNodeTest {

    @Test
    public void constructorWithoutValue_setsTypeAndLeavesValueNull() {
        int expectedType = 42;
        FormattingNode node = new FormattingNode(expectedType);
        assertEquals("Type should be set by constructor", expectedType, node.getType());
        assertNull("Value should be null when not supplied", node.getValue());
    }

    @Test
    public void constructorWithValue_setsBothTypeAndValue() {
        int expectedType = 7;
        String expectedValue = "sample";
        FormattingNode node = new FormattingNode(expectedType, expectedValue);
        assertEquals("Type should be set by constructor", expectedType, node.getType());
        assertEquals("Value should be set by constructor", expectedValue, node.getValue());
    }

    @Test
    public void setAndGetFormatInfo_roundTrip() {
        FormattingNode node = new FormattingNode(1);
        FormatInfo fi = new FormatInfo(2, 5);
        node.setFormatInfo(fi);
        assertSame("Getter should return the same FormatInfo instance that was set", fi, node.getFormatInfo());
    }

    @Test
    public void equals_selfEquality() {
        FormattingNode node = new FormattingNode(3);
        assertTrue("Object must be equal to itself", node.equals(node));
    }

    @Test
    public void equals_nullIsNotEqual() {
        FormattingNode node = new FormattingNode(3);
        assertFalse("Object must not be equal to null", node.equals(null));
    }

    @Test
    public void equals_differentClassIsNotEqual() {
        FormattingNode node = new FormattingNode(3);
        assertFalse("Different class should not be equal", node.equals("some string"));
    }

    @Test
    public void equals_differentSuperProperties_notEqual() {
        FormattingNode nodeA = new FormattingNode(1, "value");
        FormattingNode nodeB = new FormattingNode(2, "value"); // different type
        FormattingNode nodeC = new FormattingNode(1, "other"); // different value

        assertFalse("Nodes with different type must not be equal", nodeA.equals(nodeB));
        assertFalse("Nodes with different value must not be equal", nodeA.equals(nodeC));
    }

    @Test
    public void equals_sameSuperAndSameFormatInfo_areEqual() {
        FormattingNode node1 = new FormattingNode(10, "payload");
        FormattingNode node2 = new FormattingNode(10, "payload");

        FormatInfo fi1 = new FormatInfo(1, 3);
        FormatInfo fi2 = new FormatInfo(1, 3); // equal but distinct instance

        node1.setFormatInfo(fi1);
        node2.setFormatInfo(fi2);

        assertTrue("Nodes with same type, value and equal FormatInfo must be equal", node1.equals(node2));
        assertEquals("Hash codes must match for equal objects", node1.hashCode(), node2.hashCode());
    }

    @Test
    public void equals_oneWithNullFormatInfo_otherWithNonNull_notEqual() {
        FormattingNode nodeWithNull = new FormattingNode(5, "x");
        FormattingNode nodeWithFi = new FormattingNode(5, "x");
        nodeWithFi.setFormatInfo(new FormatInfo(0, 0));

        assertFalse("Node with null FormatInfo must not equal node with a non‑null FormatInfo", nodeWithNull.equals(nodeWithFi));
        assertFalse("Symmetric check", nodeWithFi.equals(nodeWithNull));
    }

    @Test
    public void equals_differentFormatInfo_notEqual() {
        FormattingNode node1 = new FormattingNode(8, "data");
        FormattingNode node2 = new FormattingNode(8, "data");

        node1.setFormatInfo(new FormatInfo(1, 2));
        node2.setFormatInfo(new FormatInfo(2, 2)); // different min value

        assertFalse("Nodes with different FormatInfo must not be equal", node1.equals(node2));
    }

    @Test
    public void hashCode_consistencyAcrossCalls() {
        FormattingNode node = new FormattingNode(4, "consistency");
        node.setFormatInfo(new FormatInfo(3, 6));
        int first = node.hashCode();
        int second = node.hashCode();
        assertEquals("hashCode must be consistent across multiple invocations", first, second);
    }

    @Test
    public void hashCode_differentObjectsYieldDifferentHashCodes() {
        FormattingNode nodeA = new FormattingNode(1, "a");
        FormattingNode nodeB = new FormattingNode(2, "b"); // different type/value
        // Not a strict requirement, but a reasonable sanity check
        assertNotEquals("Different nodes should ideally have different hash codes", nodeA.hashCode(), nodeB.hashCode());
    }
}
